#include <jni.h>
#include <android/bitmap.h>
#include <android/log.h>

#include <cmath>
#include <climits>
#include <cstddef>
#include <cstdint>
#include <cstdlib>
#include <cstring>
#include <exception>
#include <limits>
#include <memory>
#include <new>
#include <type_traits>
#include <utility>
#include <vector>

#include "libimagequant.h"
#include "png.h"
#include "PngMemoryEncoder.h"
#include "PngQuantOptions.h"

#define PNGQ_TAG "PNGQ"
#define PNGQ_RUNTIME_ABI_VERSION 1

namespace {

void throwJava(JNIEnv *env, const char *class_name, const char *message) {
    if (env->ExceptionCheck()) {
        return;
    }
    jclass exception_class = env->FindClass(class_name);
    if (exception_class != nullptr) {
        env->ThrowNew(exception_class, message);
        env->DeleteLocalRef(exception_class);
    }
}

void throwQualityTooLow(JNIEnv *env) {
    throwJava(
            env,
            "org/autojs/autojs/runtime/api/PngQuantBridge$QualityTooLowException",
            "Image quantization could not meet the requested minimum quality");
}

jlong toJavaLong(uint64_t value) {
    return value > static_cast<uint64_t>(LLONG_MAX)
            ? static_cast<jlong>(LLONG_MAX)
            : static_cast<jlong>(value);
}

void throwQuantizationCancelled(JNIEnv *env) {
    throwJava(
            env,
            "org/autojs/autojs/runtime/api/PngQuantBridge$QuantizationCancelledException",
            "Image quantization was cancelled");
}

void throwResourceLimit(
        JNIEnv *env,
        const char *reason,
        uint64_t actual_pixels,
        uint64_t max_pixels,
        uint64_t required_memory_bytes,
        uint64_t max_memory_bytes) {
    if (env->ExceptionCheck()) return;
    jclass exception_class = env->FindClass(
            "org/autojs/autojs/runtime/api/PngQuantBridge$ResourceLimitException");
    if (exception_class == nullptr || env->ExceptionCheck()) return;
    jmethodID constructor = env->GetMethodID(
            exception_class,
            "<init>",
            "(Ljava/lang/String;JJJJ)V");
    if (constructor == nullptr || env->ExceptionCheck()) {
        env->DeleteLocalRef(exception_class);
        return;
    }
    jstring java_reason = env->NewStringUTF(reason);
    if (java_reason == nullptr || env->ExceptionCheck()) {
        env->DeleteLocalRef(exception_class);
        return;
    }
    jthrowable error = static_cast<jthrowable>(env->NewObject(
            exception_class,
            constructor,
            java_reason,
            toJavaLong(actual_pixels),
            toJavaLong(max_pixels),
            toJavaLong(required_memory_bytes),
            toJavaLong(max_memory_bytes)));
    env->DeleteLocalRef(java_reason);
    env->DeleteLocalRef(exception_class);
    if (error != nullptr && !env->ExceptionCheck()) {
        env->Throw(error);
    }
    if (error != nullptr) env->DeleteLocalRef(error);
}

class ResourceBudget {
public:
    explicit ResourceBudget(uint64_t maximum) : maximum_(maximum) {}

    bool reserve(uint64_t bytes) {
        if (bytes > maximum_ - used_) {
            denied_required_ = maximum_ == std::numeric_limits<uint64_t>::max()
                    ? maximum_
                    : maximum_ + 1U;
            if (bytes <= std::numeric_limits<uint64_t>::max() - used_) {
                denied_required_ = used_ + bytes;
            }
            return false;
        }
        used_ += bytes;
        if (used_ > peak_) peak_ = used_;
        return true;
    }

    void release(uint64_t bytes) {
        used_ = bytes > used_ ? 0 : used_ - bytes;
    }

    void *allocate(size_t requested) {
        const size_t nice_requested = requested == 0 ? 1 : requested;
        constexpr size_t alignment = 16;
        if (nice_requested > std::numeric_limits<size_t>::max() -
                sizeof(AllocationHeader) - (alignment - 1U)) {
            denied_required_ = std::numeric_limits<uint64_t>::max();
            return nullptr;
        }
        const size_t charged = nice_requested + sizeof(AllocationHeader) + (alignment - 1U);
        if (!reserve(static_cast<uint64_t>(charged))) return nullptr;
        void *raw = std::malloc(charged);
        if (raw == nullptr) {
            release(charged);
            allocation_failed_ = true;
            denied_required_ = used_ > std::numeric_limits<uint64_t>::max() - charged
                    ? std::numeric_limits<uint64_t>::max()
                    : used_ + charged;
            return nullptr;
        }
        const uintptr_t start = reinterpret_cast<uintptr_t>(raw) + sizeof(AllocationHeader);
        const uintptr_t aligned = (start + alignment - 1U) & ~(alignment - 1U);
        auto *header = reinterpret_cast<AllocationHeader *>(aligned - sizeof(AllocationHeader));
        *header = {this, raw, charged, nice_requested};
        return reinterpret_cast<void *>(aligned);
    }

    void *reallocate(void *pointer, size_t requested) {
        if (pointer == nullptr) return allocate(requested);
        if (requested == 0) {
            deallocate(pointer);
            return nullptr;
        }
        const AllocationHeader *old_header = header(pointer);
        void *replacement = allocate(requested);
        if (replacement == nullptr) return nullptr;
        std::memcpy(
                replacement,
                pointer,
                old_header->requested < requested ? old_header->requested : requested);
        deallocate(pointer);
        return replacement;
    }

    static void deallocate(void *pointer) {
        if (pointer == nullptr) return;
        AllocationHeader *allocation = header(pointer);
        allocation->budget->release(allocation->charged);
        std::free(allocation->raw);
    }

    uint64_t maximum() const { return maximum_; }
    uint64_t peak() const { return peak_; }
    uint64_t deniedRequired() const {
        return denied_required_ == 0 ? peak_ : denied_required_;
    }
    bool failureRecorded() const { return denied_required_ != 0 || allocation_failed_; }
    bool allocationFailed() const { return allocation_failed_; }

private:
    struct AllocationHeader {
        ResourceBudget *budget;
        void *raw;
        size_t charged;
        size_t requested;
    };

    static AllocationHeader *header(void *pointer) {
        return reinterpret_cast<AllocationHeader *>(pointer) - 1;
    }

    uint64_t maximum_;
    uint64_t used_ = 0;
    uint64_t peak_ = 0;
    uint64_t denied_required_ = 0;
    bool allocation_failed_ = false;
};

class MemoryReservation {
public:
    MemoryReservation() = default;

    MemoryReservation(ResourceBudget *budget, uint64_t bytes) {
        acquire(budget, bytes);
    }

    ~MemoryReservation() {
        if (acquired_) budget_->release(bytes_);
    }

    bool acquire(ResourceBudget *budget, uint64_t bytes) {
        if (acquired_ || budget == nullptr) return budget == nullptr;
        budget_ = budget;
        bytes_ = bytes;
        acquired_ = budget_->reserve(bytes_);
        return acquired_;
    }

    bool acquired() const { return acquired_; }

    MemoryReservation(const MemoryReservation &) = delete;
    MemoryReservation &operator=(const MemoryReservation &) = delete;

private:
    ResourceBudget *budget_ = nullptr;
    uint64_t bytes_ = 0;
    bool acquired_ = false;
};

template<typename T>
class BudgetAllocator {
public:
    using value_type = T;

    explicit BudgetAllocator(ResourceBudget *budget = nullptr) noexcept : budget_(budget) {}

    template<typename U>
    BudgetAllocator(const BudgetAllocator<U> &other) noexcept : budget_(other.budget()) {}

    T *allocate(std::size_t count) {
        if (count > std::numeric_limits<std::size_t>::max() / sizeof(T)) {
            throw std::bad_alloc();
        }
        if (budget_ == nullptr) {
            return static_cast<T *>(::operator new(count * sizeof(T)));
        }
        void *memory = budget_->allocate(count * sizeof(T));
        if (memory == nullptr) throw std::bad_alloc();
        return static_cast<T *>(memory);
    }

    void deallocate(T *pointer, std::size_t) noexcept {
        if (budget_ == nullptr) {
            ::operator delete(pointer);
        } else {
            ResourceBudget::deallocate(pointer);
        }
    }

    ResourceBudget *budget() const noexcept { return budget_; }

    template<typename U>
    bool operator==(const BudgetAllocator<U> &other) const noexcept {
        return budget_ == other.budget();
    }

    template<typename U>
    bool operator!=(const BudgetAllocator<U> &other) const noexcept {
        return !(*this == other);
    }

private:
    ResourceBudget *budget_;
};

template<typename T>
using BudgetVector = std::vector<T, BudgetAllocator<T>>;

class CancellationContext {
public:
    CancellationContext(JNIEnv *env, jobject token) : env_(env), token_(token) {
        if (token_ == nullptr) return;
        jclass token_class = env_->GetObjectClass(token_);
        if (token_class == nullptr || env_->ExceptionCheck()) return;
        is_cancellation_requested_ = env_->GetMethodID(
                token_class,
                "isCancellationRequested",
                "()Z");
        env_->DeleteLocalRef(token_class);
    }

    bool valid() const {
        return token_ == nullptr ||
                (is_cancellation_requested_ != nullptr && !env_->ExceptionCheck());
    }

    bool isCancelled() const {
        if (token_ == nullptr || is_cancellation_requested_ == nullptr) return false;
        const jboolean cancelled = env_->CallBooleanMethod(token_, is_cancellation_requested_);
        return env_->ExceptionCheck() || cancelled == JNI_TRUE;
    }

private:
    JNIEnv *env_;
    jobject token_;
    jmethodID is_cancellation_requested_ = nullptr;
};

struct ExecutionContext {
    ResourceBudget *budget = nullptr;
    CancellationContext *cancellation = nullptr;
    uint64_t actual_pixels = 0;
    uint64_t max_pixels = static_cast<uint64_t>(LLONG_MAX);

    bool controlled() const { return budget != nullptr || cancellation != nullptr; }
    bool isCancelled() const {
        return cancellation != nullptr && cancellation->isCancelled();
    }
};

void throwBudgetFailure(JNIEnv *env, const ExecutionContext &execution) {
    if (env->ExceptionCheck() || execution.budget == nullptr) return;
    throwResourceLimit(
            env,
            execution.budget->allocationFailed() ? "ALLOCATION_FAILED" : "MEMORY_LIMIT",
            execution.actual_pixels,
            execution.max_pixels,
            execution.budget->deniedRequired(),
            execution.budget->maximum());
}

bool translatePendingOutOfMemory(JNIEnv *env, const ExecutionContext &execution) {
    if (!env->ExceptionCheck() || execution.budget == nullptr) return false;
    jthrowable original = env->ExceptionOccurred();
    env->ExceptionClear();
    jclass out_of_memory = env->FindClass("java/lang/OutOfMemoryError");
    if (out_of_memory == nullptr || env->ExceptionCheck()) {
        env->ExceptionClear();
        env->Throw(original);
        env->DeleteLocalRef(original);
        return false;
    }
    const bool is_out_of_memory = env->IsInstanceOf(original, out_of_memory);
    env->DeleteLocalRef(out_of_memory);
    if (!is_out_of_memory) {
        env->Throw(original);
        env->DeleteLocalRef(original);
        return false;
    }
    env->DeleteLocalRef(original);
    throwResourceLimit(
            env,
            "ALLOCATION_FAILED",
            execution.actual_pixels,
            execution.max_pixels,
            execution.budget->maximum(),
            execution.budget->maximum());
    return true;
}

uint64_t minimumWorkingMemory(uint64_t pixel_count, uint64_t height) {
    /* Java pixels, a possible JNI full-array copy, RGBA, and indexed output. */
    constexpr uint64_t bytes_per_pixel = sizeof(jint) * 2U + 4U + 1U;
    constexpr uint64_t fixed_overhead = 64U * 1024U;
    if (pixel_count > (std::numeric_limits<uint64_t>::max() - fixed_overhead) /
            bytes_per_pixel) {
        return std::numeric_limits<uint64_t>::max();
    }
    uint64_t required = fixed_overhead + pixel_count * bytes_per_pixel;
    if (height > (std::numeric_limits<uint64_t>::max() - required) / sizeof(void *)) {
        return std::numeric_limits<uint64_t>::max();
    }
    return required + height * sizeof(void *);
}

enum class BitmapLayoutError {
    kNone,
    kDimensions,
    kFormat,
    kStride,
    kAddressSpace,
    kPixelCount,
};

uint64_t bitmapBytesPerPixel(int32_t format) {
    switch (format) {
        case ANDROID_BITMAP_FORMAT_RGBA_8888:
        case ANDROID_BITMAP_FORMAT_RGBA_1010102:
            return 4U;
        case ANDROID_BITMAP_FORMAT_RGB_565:
        case ANDROID_BITMAP_FORMAT_RGBA_4444:
            return 2U;
        case ANDROID_BITMAP_FORMAT_A_8:
            return 1U;
        case ANDROID_BITMAP_FORMAT_RGBA_F16:
            return 8U;
        default:
            return 0U;
    }
}

BitmapLayoutError validateBitmapDimensions(uint64_t width, uint64_t height) {
    if (width == 0 || height == 0 || width > static_cast<uint64_t>(INT_MAX) ||
        height > static_cast<uint64_t>(INT_MAX)) {
        return BitmapLayoutError::kDimensions;
    }
    if (width > static_cast<uint64_t>(INT_MAX) / height) {
        return BitmapLayoutError::kPixelCount;
    }
    return BitmapLayoutError::kNone;
}

BitmapLayoutError validateBitmapLayout(
        uint64_t width,
        uint64_t height,
        uint64_t stride,
        int32_t format) {
    const BitmapLayoutError dimensions = validateBitmapDimensions(width, height);
    if (dimensions != BitmapLayoutError::kNone) return dimensions;
    const uint64_t bytes_per_pixel = bitmapBytesPerPixel(format);
    if (bytes_per_pixel == 0) return BitmapLayoutError::kFormat;
    if (width > std::numeric_limits<uint64_t>::max() / bytes_per_pixel) {
        return BitmapLayoutError::kAddressSpace;
    }
    const uint64_t minimum_stride = width * bytes_per_pixel;
    if (stride < minimum_stride) return BitmapLayoutError::kStride;
    if (stride > static_cast<uint64_t>(std::numeric_limits<size_t>::max()) ||
        height > static_cast<uint64_t>(std::numeric_limits<size_t>::max()) / stride) {
        return BitmapLayoutError::kAddressSpace;
    }
    return BitmapLayoutError::kNone;
}

const char *bitmapLayoutErrorMessage(BitmapLayoutError error) {
    switch (error) {
        case BitmapLayoutError::kDimensions:
            return "Bitmap dimensions are unsupported";
        case BitmapLayoutError::kFormat:
            return "Bitmap format is unsupported";
        case BitmapLayoutError::kStride:
            return "Bitmap stride is smaller than its pixel row";
        case BitmapLayoutError::kAddressSpace:
            return "Bitmap layout overflows address space";
        case BitmapLayoutError::kPixelCount:
            return "Bitmap is too large to quantize";
        case BitmapLayoutError::kNone:
            return "";
    }
    return "Bitmap layout is invalid";
}

bool validateBitmapLayoutOrThrow(
        JNIEnv *env,
        uint64_t width,
        uint64_t height,
        uint64_t stride,
        int32_t format) {
    const BitmapLayoutError error = validateBitmapLayout(width, height, stride, format);
    if (error == BitmapLayoutError::kNone) return true;
    throwJava(env, "java/lang/IllegalArgumentException", bitmapLayoutErrorMessage(error));
    return false;
}

bool validateBitmapDimensionsOrThrow(JNIEnv *env, uint64_t width, uint64_t height) {
    const BitmapLayoutError error = validateBitmapDimensions(width, height);
    if (error == BitmapLayoutError::kNone) return true;
    throwJava(env, "java/lang/IllegalArgumentException", bitmapLayoutErrorMessage(error));
    return false;
}

bool rejectRecycledBitmap(JNIEnv *env, jobject bitmap) {
    jclass bitmap_class = env->GetObjectClass(bitmap);
    if (bitmap_class == nullptr || env->ExceptionCheck()) return false;
    jmethodID is_recycled = env->GetMethodID(bitmap_class, "isRecycled", "()Z");
    env->DeleteLocalRef(bitmap_class);
    if (is_recycled == nullptr || env->ExceptionCheck()) return false;
    const jboolean recycled = env->CallBooleanMethod(bitmap, is_recycled);
    if (env->ExceptionCheck()) return false;
    if (recycled == JNI_TRUE) {
        throwJava(env, "java/lang/IllegalArgumentException", "Bitmap is recycled");
        return false;
    }
    return true;
}

const char *compiledAndroidAbi() {
#if defined(__aarch64__)
    return "arm64-v8a";
#elif defined(__arm__)
    return "armeabi-v7a";
#elif defined(__x86_64__)
    return "x86_64";
#elif defined(__i386__)
    return "x86";
#else
    return "unknown";
#endif
}

thread_local ResourceBudget *current_liq_budget = nullptr;

class ScopedLiqBudget {
public:
    explicit ScopedLiqBudget(ResourceBudget *budget) : previous_(current_liq_budget) {
        current_liq_budget = budget;
    }
    ~ScopedLiqBudget() { current_liq_budget = previous_; }

private:
    ResourceBudget *previous_;
};

void *liqBudgetAllocate(size_t size) {
    return current_liq_budget == nullptr ? nullptr : current_liq_budget->allocate(size);
}

void liqBudgetFree(void *pointer) {
    ResourceBudget::deallocate(pointer);
}

int liqProgressCallback(float, void *user_info) {
    auto *execution = static_cast<ExecutionContext *>(user_info);
    return execution != nullptr && execution->isCancelled() ? 0 : 1;
}

int encoderShouldCancel(void *user_info) {
    auto *execution = static_cast<ExecutionContext *>(user_info);
    return execution != nullptr && execution->isCancelled() ? 1 : 0;
}

void *encoderAllocate(void *user_info, size_t size) {
    auto *execution = static_cast<ExecutionContext *>(user_info);
    return execution != nullptr && execution->budget != nullptr
            ? execution->budget->allocate(size)
            : std::malloc(size);
}

void *encoderReallocate(void *user_info, void *pointer, size_t size) {
    auto *execution = static_cast<ExecutionContext *>(user_info);
    return execution != nullptr && execution->budget != nullptr
            ? execution->budget->reallocate(pointer, size)
            : std::realloc(pointer, size);
}

void encoderFree(void *user_info, void *pointer) {
    auto *execution = static_cast<ExecutionContext *>(user_info);
    if (execution != nullptr && execution->budget != nullptr) {
        ResourceBudget::deallocate(pointer);
    } else {
        std::free(pointer);
    }
}

PngQuantExecutionControl encoderControl(ExecutionContext &execution) {
    return {
            &execution,
            encoderShouldCancel,
            encoderAllocate,
            encoderReallocate,
            encoderFree,
    };
}

template<typename T>
class LocalRef {
public:
    LocalRef(JNIEnv *env, T value = nullptr) : env_(env), value_(value) {}

    ~LocalRef() {
        if (value_ != nullptr) {
            env_->DeleteLocalRef(value_);
        }
    }

    T get() const { return value_; }

    void reset(T value = nullptr) {
        if (value_ != nullptr) {
            env_->DeleteLocalRef(value_);
        }
        value_ = value;
    }

    LocalRef(const LocalRef &) = delete;
    LocalRef &operator=(const LocalRef &) = delete;

private:
    JNIEnv *env_;
    T value_;
};

struct LiqAttrDeleter {
    void operator()(liq_attr *value) const { if (value != nullptr) liq_attr_destroy(value); }
};

struct LiqImageDeleter {
    void operator()(liq_image *value) const { if (value != nullptr) liq_image_destroy(value); }
};

struct LiqResultDeleter {
    void operator()(liq_result *value) const { if (value != nullptr) liq_result_destroy(value); }
};

using LiqAttr = std::unique_ptr<liq_attr, LiqAttrDeleter>;
using LiqImage = std::unique_ptr<liq_image, LiqImageDeleter>;
using LiqResult = std::unique_ptr<liq_result, LiqResultDeleter>;

struct QuantizedImage {
    explicit QuantizedImage(ResourceBudget *budget)
            : indexed(BudgetAllocator<uint8_t>(budget)) {}

    uint32_t width = 0;
    uint32_t height = 0;
    BudgetVector<uint8_t> indexed;
    PngQuantPaletteEntry palette[256]{};
    uint32_t palette_size = 0;
    jint quality = -1;
    jdouble quantization_error = -1.0;
};

bool invokeBitmapGetPixels(
        JNIEnv *env,
        jobject bitmap,
        jmethodID get_pixels,
        jintArray pixels,
        jint width,
        jint height) {
    env->CallVoidMethod(bitmap, get_pixels, pixels, 0, width, 0, 0, width, height);
    return !env->ExceptionCheck();
}

jobject copyHardwareBitmapToArgb8888(JNIEnv *env, jobject bitmap, jclass bitmap_class) {
    LocalRef<jclass> config_class(env, env->FindClass("android/graphics/Bitmap$Config"));
    if (config_class.get() == nullptr || env->ExceptionCheck()) {
        return nullptr;
    }
    jfieldID argb_8888_field = env->GetStaticFieldID(
            config_class.get(),
            "ARGB_8888",
            "Landroid/graphics/Bitmap$Config;");
    if (argb_8888_field == nullptr || env->ExceptionCheck()) {
        return nullptr;
    }
    LocalRef<jobject> argb_8888(
            env,
            env->GetStaticObjectField(config_class.get(), argb_8888_field));
    if (argb_8888.get() == nullptr || env->ExceptionCheck()) {
        return nullptr;
    }
    jmethodID copy = env->GetMethodID(
            bitmap_class,
            "copy",
            "(Landroid/graphics/Bitmap$Config;Z)Landroid/graphics/Bitmap;");
    if (copy == nullptr || env->ExceptionCheck()) {
        return nullptr;
    }
    jobject readable = env->CallObjectMethod(bitmap, copy, argb_8888.get(), JNI_FALSE);
    if (env->ExceptionCheck()) {
        return nullptr;
    }
    if (readable == nullptr) {
        throwJava(env, "java/io/IOException", "Unable to copy the hardware Bitmap for pixel access");
    }
    return readable;
}

bool readBitmapAsSrgbRgba(
        JNIEnv *env,
        jobject bitmap,
        jint width,
        jint height,
        size_t pixel_count,
        bool preserve_alpha,
        BudgetVector<uint8_t> &rgba,
        ExecutionContext &execution) {
    LocalRef<jclass> bitmap_class(env, env->GetObjectClass(bitmap));
    if (bitmap_class.get() == nullptr || env->ExceptionCheck()) {
        return false;
    }
    jmethodID get_pixels = env->GetMethodID(
            bitmap_class.get(),
            "getPixels",
            "([IIIIIII)V");
    if (get_pixels == nullptr || env->ExceptionCheck()) {
        return false;
    }
    MemoryReservation java_pixels;
    if (execution.budget != nullptr &&
        !java_pixels.acquire(execution.budget, pixel_count * sizeof(jint))) {
        throwBudgetFailure(env, execution);
        return false;
    }
    LocalRef<jintArray> pixels(
            env,
            env->NewIntArray(static_cast<jsize>(pixel_count)));
    if (pixels.get() == nullptr || env->ExceptionCheck()) {
        translatePendingOutOfMemory(env, execution);
        return false;
    }

    MemoryReservation hardware_copy;
    LocalRef<jobject> readable_copy(env);
    if (!invokeBitmapGetPixels(env, bitmap, get_pixels, pixels.get(), width, height)) {
        LocalRef<jthrowable> original_error(env, env->ExceptionOccurred());
        env->ExceptionClear();
        LocalRef<jclass> illegal_state(env, env->FindClass("java/lang/IllegalStateException"));
        if (illegal_state.get() == nullptr || env->ExceptionCheck()) {
            return false;
        }
        if (original_error.get() == nullptr ||
            !env->IsInstanceOf(original_error.get(), illegal_state.get())) {
            if (original_error.get() != nullptr) {
                env->Throw(original_error.get());
            }
            return false;
        }

        /* Bitmap.getPixels rejects Config.HARDWARE; copy it without caller preprocessing. */
        if (execution.budget != nullptr &&
            !hardware_copy.acquire(execution.budget, pixel_count * 4U)) {
            throwBudgetFailure(env, execution);
            return false;
        }
        readable_copy.reset(copyHardwareBitmapToArgb8888(env, bitmap, bitmap_class.get()));
        if (readable_copy.get() == nullptr || env->ExceptionCheck()) {
            translatePendingOutOfMemory(env, execution);
            return false;
        }
        if (!invokeBitmapGetPixels(
                env,
                readable_copy.get(),
                get_pixels,
                pixels.get(),
                width,
                height)) {
            return false;
        }
    }

    if (pixel_count > std::numeric_limits<size_t>::max() / 4U) {
        throwJava(env, "java/lang/IllegalArgumentException", "Bitmap RGBA size overflows address space");
        return false;
    }
    rgba.resize(pixel_count * 4U);
    /*
     * GetIntArrayElements may create an opaque full-array copy outside the
     * resource allocator. Reserve the worst-case copy before entering ART so
     * v4 accounts for either its direct or copying implementation while keeping
     * the single-call fast path for large images.
     */
    MemoryReservation native_pixel_copy;
    if (execution.budget != nullptr &&
        !native_pixel_copy.acquire(execution.budget, pixel_count * sizeof(jint))) {
        throwBudgetFailure(env, execution);
        return false;
    }
    jint *argb = env->GetIntArrayElements(pixels.get(), nullptr);
    if (argb == nullptr || env->ExceptionCheck()) {
        translatePendingOutOfMemory(env, execution);
        return false;
    }
    /* Android guarantees non-premultiplied sRGB ARGB values from Bitmap.getPixels(). */
    for (size_t index = 0; index < pixel_count; ++index) {
        if ((index & 0x3fffU) == 0 && execution.isCancelled()) {
            env->ReleaseIntArrayElements(pixels.get(), argb, JNI_ABORT);
            if (!env->ExceptionCheck()) throwQuantizationCancelled(env);
            return false;
        }
        const uint32_t color = static_cast<uint32_t>(argb[index]);
        rgba[index * 4U] = static_cast<uint8_t>((color >> 16U) & 0xffU);
        rgba[index * 4U + 1U] = static_cast<uint8_t>((color >> 8U) & 0xffU);
        rgba[index * 4U + 2U] = static_cast<uint8_t>(color & 0xffU);
        rgba[index * 4U + 3U] = preserve_alpha
                ? static_cast<uint8_t>((color >> 24U) & 0xffU)
                : static_cast<uint8_t>(0xffU);
    }
    env->ReleaseIntArrayElements(pixels.get(), argb, JNI_ABORT);
    if (execution.isCancelled()) {
        if (!env->ExceptionCheck()) throwQuantizationCancelled(env);
        return false;
    }
    return !env->ExceptionCheck();
}

bool quantizeBitmap(
        JNIEnv *env,
        jobject bitmap,
        const pngquant::Options &options,
        bool measure_quality,
        QuantizedImage &output,
        ExecutionContext &execution) {
    ScopedLiqBudget scoped_liq_budget(execution.budget);
    if (bitmap == nullptr) {
        throwJava(env, "java/lang/IllegalArgumentException", "Bitmap is null");
        return false;
    }
    if (!rejectRecycledBitmap(env, bitmap)) return false;

    AndroidBitmapInfo info{};
    if (AndroidBitmap_getInfo(env, bitmap, &info) != ANDROID_BITMAP_RESULT_SUCCESS) {
        throwJava(env, "java/lang/IllegalArgumentException", "Unable to inspect Bitmap");
        return false;
    }
    /* Bitmap.getPixels() normalizes storage format and stride. Some older
     * Android releases report NONE for readable RGBA_F16 Bitmaps, so only the
     * dimensions that this path actually consumes belong to its preflight. */
    if (!validateBitmapDimensionsOrThrow(env, info.width, info.height)) return false;
    const size_t pixel_count = static_cast<size_t>(info.width) * info.height;
    execution.actual_pixels = pixel_count;
    if (execution.actual_pixels > execution.max_pixels) {
        throwResourceLimit(
                env,
                "PIXEL_LIMIT",
                execution.actual_pixels,
                execution.max_pixels,
                minimumWorkingMemory(execution.actual_pixels, info.height),
                execution.budget == nullptr ? 0 : execution.budget->maximum());
        return false;
    }
    if (execution.budget != nullptr) {
        const uint64_t minimum_memory = minimumWorkingMemory(pixel_count, info.height);
        if (minimum_memory > execution.budget->maximum()) {
            throwResourceLimit(
                    env,
                    "MEMORY_LIMIT",
                    execution.actual_pixels,
                    execution.max_pixels,
                    minimum_memory,
                    execution.budget->maximum());
            return false;
        }
    }
    if (execution.isCancelled()) {
        if (!env->ExceptionCheck()) throwQuantizationCancelled(env);
        return false;
    }

    BudgetVector<uint8_t> rgba{BudgetAllocator<uint8_t>(execution.budget)};
    if (!readBitmapAsSrgbRgba(
            env,
            bitmap,
            static_cast<jint>(info.width),
            static_cast<jint>(info.height),
            pixel_count,
            options.preserve_alpha,
            rgba,
            execution)) {
        return false;
    }

    LiqAttr attr(execution.budget == nullptr
            ? liq_attr_create()
            : liq_attr_create_with_allocator(liqBudgetAllocate, liqBudgetFree));
    if (!attr) {
        if (execution.budget != nullptr && execution.budget->failureRecorded()) {
            throwBudgetFailure(env, execution);
            return false;
        }
        throwJava(env, "java/io/IOException", "Unable to initialize libimagequant");
        return false;
    }
    if (liq_set_speed(attr.get(), options.speed) != LIQ_OK ||
        liq_set_quality(attr.get(), options.min_quality, options.max_quality) != LIQ_OK ||
        liq_set_max_colors(attr.get(), options.max_colors) != LIQ_OK ||
        liq_set_min_posterization(attr.get(), options.posterize_bits) != LIQ_OK) {
        throwJava(env, "java/io/IOException", "Unable to configure libimagequant");
        return false;
    }
    if (execution.cancellation != nullptr) {
        liq_attr_set_progress_callback(attr.get(), liqProgressCallback, &execution);
    }

    BudgetVector<void *> rows(
            static_cast<size_t>(info.height),
            nullptr,
            BudgetAllocator<void *>(execution.budget));
    const size_t row_bytes = static_cast<size_t>(info.width) * 4U;
    for (uint32_t row = 0; row < info.height; ++row) {
        rows[row] = rgba.data() + static_cast<size_t>(row) * row_bytes;
    }
    /* gamma=0 selects libimagequant's documented sRGB transfer value (0.45455). */
    LiqImage image(liq_image_create_rgba_rows(
            attr.get(),
            rows.data(),
            static_cast<int>(info.width),
            static_cast<int>(info.height),
            0.0));
    if (!image) {
        if (execution.budget != nullptr && execution.budget->failureRecorded()) {
            throwBudgetFailure(env, execution);
            return false;
        }
        throwJava(env, "java/io/IOException", "Unable to create the quantization image");
        return false;
    }

    liq_result *raw_result = nullptr;
    const liq_error quantization_status = liq_image_quantize(image.get(), attr.get(), &raw_result);
    LiqResult result(raw_result);
    if (quantization_status == LIQ_QUALITY_TOO_LOW) {
        throwQualityTooLow(env);
        return false;
    }
    if (quantization_status == LIQ_ABORTED || execution.isCancelled()) {
        if (!env->ExceptionCheck()) throwQuantizationCancelled(env);
        return false;
    }
    if (quantization_status == LIQ_OUT_OF_MEMORY && execution.budget != nullptr) {
        throwBudgetFailure(env, execution);
        return false;
    }
    if (quantization_status != LIQ_OK || !result) {
        throwJava(env, "java/io/IOException", "Image quantization failed");
        return false;
    }

    if (liq_set_dithering_level(result.get(), options.dithering_level) != LIQ_OK) {
        throwJava(env, "java/io/IOException", "Unable to configure quantization dithering");
        return false;
    }
    if (execution.cancellation != nullptr) {
        liq_result_set_progress_callback(result.get(), liqProgressCallback, &execution);
    }

    output.indexed.resize(pixel_count);
    const liq_error remap_status = liq_write_remapped_image(
            result.get(),
            image.get(),
            output.indexed.data(),
            output.indexed.size());
    if (remap_status == LIQ_ABORTED || execution.isCancelled()) {
        if (!env->ExceptionCheck()) throwQuantizationCancelled(env);
        return false;
    }
    if (remap_status == LIQ_OUT_OF_MEMORY && execution.budget != nullptr) {
        throwBudgetFailure(env, execution);
        return false;
    }
    if (remap_status != LIQ_OK) {
        throwJava(env, "java/io/IOException", "Unable to remap quantized pixels");
        return false;
    }

    if (measure_quality) {
        int measured_quality = liq_get_quantization_quality(result.get());
        double measured_error = liq_get_quantization_error(result.get());
        if (measured_quality < 0 || measured_error < 0.0) {
            measured_quality = liq_get_remapping_quality(result.get());
            measured_error = liq_get_remapping_error(result.get());
        }
        if (measured_quality < 0 || measured_quality > 100 ||
            measured_error < 0.0 || !std::isfinite(measured_error)) {
            throwJava(env, "java/io/IOException", "Image quantization produced invalid quality metrics");
            return false;
        }
        output.quality = static_cast<jint>(measured_quality);
        output.quantization_error = static_cast<jdouble>(measured_error);
    }

    const liq_palette *source_palette = liq_get_palette(result.get());
    if (source_palette == nullptr || source_palette->count <= 0 || source_palette->count > 256) {
        throwJava(env, "java/io/IOException", "Image quantization produced an invalid palette");
        return false;
    }
    output.width = info.width;
    output.height = info.height;
    output.palette_size = static_cast<uint32_t>(source_palette->count);
    for (uint32_t index = 0; index < output.palette_size; ++index) {
        output.palette[index] = {
                source_palette->entries[index].r,
                source_palette->entries[index].g,
                source_palette->entries[index].b,
                options.preserve_alpha
                        ? source_palette->entries[index].a
                        : static_cast<uint8_t>(0xffU),
        };
    }
    return true;
}

struct EncodedBufferDeleter {
    ExecutionContext *execution;

    void operator()(uint8_t *pointer) const {
        if (pointer == nullptr) return;
        if (execution != nullptr && execution->budget != nullptr) {
            ResourceBudget::deallocate(pointer);
        } else {
            std::free(pointer);
        }
    }
};

jbyteArray encodeToByteArray(
        JNIEnv *env,
        const QuantizedImage &image,
        ExecutionContext &execution) {
    uint8_t *encoded_data = nullptr;
    size_t encoded_size = 0;
    PngQuantExecutionControl control = encoderControl(execution);
    const int encoded = execution.controlled()
            ? pngquant_encode_indexed_png_controlled(
                    image.indexed.data(),
                    image.width,
                    image.height,
                    image.palette,
                    image.palette_size,
                    &encoded_data,
                    &encoded_size,
                    &control)
            : pngquant_encode_indexed_png(
                    image.indexed.data(),
                    image.width,
                    image.height,
                    image.palette,
                    image.palette_size,
                    &encoded_data,
                    &encoded_size);
    if (!encoded) {
        if (execution.isCancelled()) {
            if (!env->ExceptionCheck()) throwQuantizationCancelled(env);
            return nullptr;
        }
        if (execution.budget != nullptr && execution.budget->failureRecorded()) {
            throwBudgetFailure(env, execution);
            return nullptr;
        }
        throwJava(env, "java/io/IOException", "Unable to encode the quantized PNG");
        return nullptr;
    }
    std::unique_ptr<uint8_t, EncodedBufferDeleter> encoded_buffer(
            encoded_data,
            EncodedBufferDeleter{&execution});
    if (encoded_size == 0 || encoded_size > static_cast<size_t>(INT_MAX)) {
        throwJava(env, "java/io/IOException", "Quantized PNG output size is unsupported");
        return nullptr;
    }

    MemoryReservation java_output;
    if (execution.budget != nullptr &&
        !java_output.acquire(execution.budget, encoded_size)) {
        throwBudgetFailure(env, execution);
        return nullptr;
    }
    jbyteArray output = env->NewByteArray(static_cast<jsize>(encoded_size));
    if (output == nullptr || env->ExceptionCheck()) {
        translatePendingOutOfMemory(env, execution);
        return nullptr;
    }
    env->SetByteArrayRegion(
            output,
            0,
            static_cast<jsize>(encoded_size),
            reinterpret_cast<const jbyte *>(encoded_buffer.get()));
    if (env->ExceptionCheck()) {
        env->DeleteLocalRef(output);
        return nullptr;
    }
    return output;
}

int getFileDescriptor(JNIEnv *env, jobject file_descriptor) {
    if (file_descriptor == nullptr) {
        throwJava(env, "java/lang/IllegalArgumentException", "FileDescriptor is null");
        return -1;
    }
    LocalRef<jclass> descriptor_class(env, env->GetObjectClass(file_descriptor));
    if (descriptor_class.get() == nullptr || env->ExceptionCheck()) {
        return -1;
    }
    jfieldID descriptor_field = env->GetFieldID(descriptor_class.get(), "descriptor", "I");
    if (descriptor_field == nullptr || env->ExceptionCheck()) {
        return -1;
    }
    const jint descriptor = env->GetIntField(file_descriptor, descriptor_field);
    if (env->ExceptionCheck()) {
        return -1;
    }
    if (descriptor < 0) {
        throwJava(env, "java/lang/IllegalArgumentException", "FileDescriptor is invalid");
        return -1;
    }
    return descriptor;
}

bool normalizeOptionsOrThrow(
        JNIEnv *env,
        jint max_colors,
        jint speed,
        jint min_quality,
        jint max_quality,
        jfloat dithering_level,
        jint posterize_bits,
        pngquant::Options &options,
        jboolean preserve_alpha = JNI_TRUE) {
    const pngquant::OptionsError error = pngquant::normalizeOptions(
            max_colors,
            speed,
            min_quality,
            max_quality,
            dithering_level,
            posterize_bits,
            options,
            preserve_alpha == JNI_TRUE);
    if (error == pngquant::OptionsError::kNone) {
        return true;
    }
    throwJava(env, "java/lang/IllegalArgumentException", pngquant::optionsErrorMessage(error));
    return false;
}

bool normalizeResourceLimitsOrThrow(
        JNIEnv *env,
        jlong max_pixels,
        jlong max_memory_bytes,
        pngquant::ResourceLimits &limits) {
    const pngquant::OptionsError error = pngquant::normalizeResourceLimits(
            max_pixels,
            max_memory_bytes,
            limits);
    if (error == pngquant::OptionsError::kNone) return true;
    throwJava(env, "java/lang/IllegalArgumentException", pngquant::optionsErrorMessage(error));
    return false;
}

jobject createJavaQuantizationResult(
        JNIEnv *env,
        jbyteArray bytes,
        jint quality,
        jdouble quantization_error,
        jlong peak_working_memory_bytes = -1) {
    LocalRef<jclass> result_class(
            env,
            env->FindClass("org/autojs/autojs/runtime/api/PngQuantBridge$Result"));
    if (result_class.get() == nullptr || env->ExceptionCheck()) {
        return nullptr;
    }
    const bool has_resource_metrics = peak_working_memory_bytes >= 0;
    jmethodID constructor = env->GetMethodID(
            result_class.get(),
            "<init>",
            has_resource_metrics ? "([BIDJ)V" : "([BID)V");
    if (constructor == nullptr || env->ExceptionCheck()) {
        return nullptr;
    }
    return has_resource_metrics
            ? env->NewObject(
                    result_class.get(),
                    constructor,
                    bytes,
                    quality,
                    quantization_error,
                    peak_working_memory_bytes)
            : env->NewObject(
                    result_class.get(),
                    constructor,
                    bytes,
                    quality,
                    quantization_error);
}

jobject createJavaOutputResult(
        JNIEnv *env,
        jlong size,
        jint quality,
        jdouble quantization_error,
        jlong peak_working_memory_bytes = -1) {
    LocalRef<jclass> result_class(
            env,
            env->FindClass("org/autojs/autojs/runtime/api/PngQuantBridge$OutputResult"));
    if (result_class.get() == nullptr || env->ExceptionCheck()) {
        return nullptr;
    }
    const bool has_resource_metrics = peak_working_memory_bytes >= 0;
    jmethodID constructor = env->GetMethodID(
            result_class.get(),
            "<init>",
            has_resource_metrics ? "(JIDJ)V" : "(JID)V");
    if (constructor == nullptr || env->ExceptionCheck()) {
        return nullptr;
    }
    return has_resource_metrics
            ? env->NewObject(
                    result_class.get(),
                    constructor,
                    size,
                    quality,
                    quantization_error,
                    peak_working_memory_bytes)
            : env->NewObject(
                    result_class.get(),
                    constructor,
                    size,
                    quality,
                    quantization_error);
}

template<typename Return, typename Function>
Return invokeSafely(
        JNIEnv *env,
        Return failure,
        ExecutionContext *execution,
        Function &&function) {
    try {
        return std::forward<Function>(function)();
    } catch (const std::bad_alloc &) {
        if (execution != nullptr && execution->budget != nullptr) {
            throwBudgetFailure(env, *execution);
        } else {
            throwJava(env, "java/lang/OutOfMemoryError", "Image quantization ran out of native memory");
        }
    } catch (const std::exception &error) {
        __android_log_print(ANDROID_LOG_ERROR, PNGQ_TAG, "Native exception: %s", error.what());
        throwJava(env, "java/io/IOException", "Image quantization failed with a native exception");
    } catch (...) {
        __android_log_print(ANDROID_LOG_ERROR, PNGQ_TAG, "Unknown native exception");
        throwJava(env, "java/io/IOException", "Image quantization failed with an unknown native exception");
    }
    return failure;
}

jbyteArray quantizeToBytesSafely(
        JNIEnv *env,
        jobject bitmap,
        const pngquant::Options &options,
        ExecutionContext &execution) {
    return invokeSafely<jbyteArray>(env, nullptr, &execution, [&]() -> jbyteArray {
        QuantizedImage image(execution.budget);
        if (!quantizeBitmap(env, bitmap, options, false, image, execution)) {
            return nullptr;
        }
        return encodeToByteArray(env, image, execution);
    });
}

jobject quantizeToResultSafely(
        JNIEnv *env,
        jobject bitmap,
        const pngquant::Options &options,
        ExecutionContext &execution) {
    return invokeSafely<jobject>(env, nullptr, &execution, [&]() -> jobject {
        QuantizedImage image(execution.budget);
        if (!quantizeBitmap(env, bitmap, options, true, image, execution)) {
            return nullptr;
        }
        LocalRef<jbyteArray> bytes(env, encodeToByteArray(env, image, execution));
        if (bytes.get() == nullptr || env->ExceptionCheck()) {
            return nullptr;
        }
        return createJavaQuantizationResult(
                env,
                bytes.get(),
                image.quality,
                image.quantization_error,
                execution.budget == nullptr
                        ? -1
                        : toJavaLong(execution.budget->peak()));
    });
}

jobject quantizeToFileDescriptorSafely(
        JNIEnv *env,
        jobject bitmap,
        jobject file_descriptor,
        const pngquant::Options &options,
        ExecutionContext &execution) {
    return invokeSafely<jobject>(env, nullptr, &execution, [&]() -> jobject {
        const int descriptor = getFileDescriptor(env, file_descriptor);
        if (descriptor < 0 || env->ExceptionCheck()) {
            return nullptr;
        }
        QuantizedImage image(execution.budget);
        if (!quantizeBitmap(env, bitmap, options, true, image, execution)) {
            return nullptr;
        }
        uint64_t output_size = 0;
        PngQuantExecutionControl control = encoderControl(execution);
        const int encoded = execution.controlled()
                ? pngquant_encode_indexed_png_to_fd_controlled(
                        image.indexed.data(),
                        image.width,
                        image.height,
                        image.palette,
                        image.palette_size,
                        descriptor,
                        &output_size,
                        &control)
                : pngquant_encode_indexed_png_to_fd(
                        image.indexed.data(),
                        image.width,
                        image.height,
                        image.palette,
                        image.palette_size,
                        descriptor,
                        &output_size);
        if (!encoded) {
            if (execution.isCancelled()) {
                if (!env->ExceptionCheck()) throwQuantizationCancelled(env);
                return nullptr;
            }
            if (execution.budget != nullptr && execution.budget->failureRecorded()) {
                throwBudgetFailure(env, execution);
                return nullptr;
            }
            throwJava(env, "java/io/IOException", "Unable to encode the quantized PNG to FileDescriptor");
            return nullptr;
        }
        if (output_size > static_cast<uint64_t>(LLONG_MAX)) {
            throwJava(env, "java/io/IOException", "Quantized PNG output size is unsupported");
            return nullptr;
        }
        return createJavaOutputResult(
                env,
                static_cast<jlong>(output_size),
                image.quality,
                image.quantization_error,
                execution.budget == nullptr
                        ? -1
                        : toJavaLong(execution.budget->peak()));
    });
}

}  // namespace

extern "C" JNIEXPORT jbyteArray JNICALL
Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantize(
        JNIEnv *env,
        jclass,
        jobject bitmap,
        jint quality) {
    ExecutionContext execution;
    return quantizeToBytesSafely(env, bitmap, pngquant::legacyOptions(quality), execution);
}

extern "C" JNIEXPORT jbyteArray JNICALL
Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantizeWithOptions(
        JNIEnv *env,
        jclass,
        jobject bitmap,
        jint max_colors,
        jint speed,
        jint min_quality,
        jint max_quality,
        jfloat dithering_level,
        jint posterize_bits) {
    pngquant::Options options{};
    if (!normalizeOptionsOrThrow(
            env,
            max_colors,
            speed,
            min_quality,
            max_quality,
            dithering_level,
            posterize_bits,
            options)) {
        return nullptr;
    }
    ExecutionContext execution;
    return quantizeToBytesSafely(env, bitmap, options, execution);
}

extern "C" JNIEXPORT jobject JNICALL
Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantizeWithResult(
        JNIEnv *env,
        jclass,
        jobject bitmap,
        jint max_colors,
        jint speed,
        jint min_quality,
        jint max_quality,
        jfloat dithering_level,
        jint posterize_bits) {
    pngquant::Options options{};
    if (!normalizeOptionsOrThrow(
            env,
            max_colors,
            speed,
            min_quality,
            max_quality,
            dithering_level,
            posterize_bits,
            options)) {
        return nullptr;
    }
    ExecutionContext execution;
    return quantizeToResultSafely(env, bitmap, options, execution);
}

extern "C" JNIEXPORT jobject JNICALL
Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantizeWithColorOptions(
        JNIEnv *env,
        jclass,
        jobject bitmap,
        jint max_colors,
        jint speed,
        jint min_quality,
        jint max_quality,
        jfloat dithering_level,
        jint posterize_bits,
        jboolean preserve_alpha) {
    pngquant::Options options{};
    if (!normalizeOptionsOrThrow(
            env,
            max_colors,
            speed,
            min_quality,
            max_quality,
            dithering_level,
            posterize_bits,
            options,
            preserve_alpha)) {
        return nullptr;
    }
    ExecutionContext execution;
    return quantizeToResultSafely(env, bitmap, options, execution);
}

extern "C" JNIEXPORT jobject JNICALL
Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantizeToFileDescriptor(
        JNIEnv *env,
        jclass,
        jobject bitmap,
        jobject file_descriptor,
        jint max_colors,
        jint speed,
        jint min_quality,
        jint max_quality,
        jfloat dithering_level,
        jint posterize_bits,
        jboolean preserve_alpha) {
    pngquant::Options options{};
    if (!normalizeOptionsOrThrow(
            env,
            max_colors,
            speed,
            min_quality,
            max_quality,
            dithering_level,
            posterize_bits,
            options,
            preserve_alpha)) {
        return nullptr;
    }
    ExecutionContext execution;
    return quantizeToFileDescriptorSafely(env, bitmap, file_descriptor, options, execution);
}

extern "C" JNIEXPORT jobject JNICALL
Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantizeWithResourceControls(
        JNIEnv *env,
        jclass,
        jobject bitmap,
        jint max_colors,
        jint speed,
        jint min_quality,
        jint max_quality,
        jfloat dithering_level,
        jint posterize_bits,
        jboolean preserve_alpha,
        jlong max_pixels,
        jlong max_memory_bytes,
        jobject cancellation_token) {
    pngquant::Options options{};
    pngquant::ResourceLimits limits{};
    if (!normalizeOptionsOrThrow(
            env,
            max_colors,
            speed,
            min_quality,
            max_quality,
            dithering_level,
            posterize_bits,
            options,
            preserve_alpha) ||
        !normalizeResourceLimitsOrThrow(env, max_pixels, max_memory_bytes, limits)) {
        return nullptr;
    }
    if (cancellation_token == nullptr) {
        throwJava(env, "java/lang/NullPointerException", "cancellationToken is null");
        return nullptr;
    }
    CancellationContext cancellation(env, cancellation_token);
    if (!cancellation.valid()) return nullptr;
    ResourceBudget budget(limits.max_memory_bytes);
    ExecutionContext execution{&budget, &cancellation, 0, limits.max_pixels};
    return quantizeToResultSafely(env, bitmap, options, execution);
}

extern "C" JNIEXPORT jobject JNICALL
Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantizeToFileDescriptorWithResourceControls(
        JNIEnv *env,
        jclass,
        jobject bitmap,
        jobject file_descriptor,
        jint max_colors,
        jint speed,
        jint min_quality,
        jint max_quality,
        jfloat dithering_level,
        jint posterize_bits,
        jboolean preserve_alpha,
        jlong max_pixels,
        jlong max_memory_bytes,
        jobject cancellation_token) {
    pngquant::Options options{};
    pngquant::ResourceLimits limits{};
    if (!normalizeOptionsOrThrow(
            env,
            max_colors,
            speed,
            min_quality,
            max_quality,
            dithering_level,
            posterize_bits,
            options,
            preserve_alpha) ||
        !normalizeResourceLimitsOrThrow(env, max_pixels, max_memory_bytes, limits)) {
        return nullptr;
    }
    if (cancellation_token == nullptr) {
        throwJava(env, "java/lang/NullPointerException", "cancellationToken is null");
        return nullptr;
    }
    CancellationContext cancellation(env, cancellation_token);
    if (!cancellation.valid()) return nullptr;
    ResourceBudget budget(limits.max_memory_bytes);
    ExecutionContext execution{&budget, &cancellation, 0, limits.max_pixels};
    return quantizeToFileDescriptorSafely(
            env,
            bitmap,
            file_descriptor,
            options,
            execution);
}

extern "C" JNIEXPORT jstring JNICALL
Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeRuntimeAbi(JNIEnv *env, jclass) {
    return env->NewStringUTF(compiledAndroidAbi());
}

extern "C" JNIEXPORT void JNICALL
Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeValidateBitmapLayoutForDiagnostics(
        JNIEnv *env,
        jclass,
        jlong width,
        jlong height,
        jlong stride,
        jint format) {
    if (width < 0 || height < 0 || stride < 0) {
        throwJava(env, "java/lang/IllegalArgumentException", "Bitmap layout contains a negative value");
        return;
    }
    validateBitmapLayoutOrThrow(
            env,
            static_cast<uint64_t>(width),
            static_cast<uint64_t>(height),
            static_cast<uint64_t>(stride),
            static_cast<int32_t>(format));
}

extern "C" JNIEXPORT jstring JNICALL
Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeProbe(JNIEnv *env, jclass) {
    static_assert(PNG_LIBPNG_VER == 10649, "Update the runtime probe when libpng changes");
    static_assert(PNGQ_RUNTIME_ABI_VERSION == 1, "Update the plugin contract when the native ABI changes");
    return env->NewStringUTF(
            "libimagequant=" LIQ_VERSION_STRING ";libpng=1.6.49;nativeAbi=1;stl=c++_static");
}
