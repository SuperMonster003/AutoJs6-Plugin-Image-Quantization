#include <jni.h>
#include <android/bitmap.h>
#include <android/log.h>

#include <cmath>
#include <climits>
#include <cstdint>
#include <cstdlib>
#include <exception>
#include <limits>
#include <memory>
#include <new>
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
    uint32_t width = 0;
    uint32_t height = 0;
    std::vector<uint8_t> indexed;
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
        std::vector<uint8_t> &rgba) {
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
    LocalRef<jintArray> pixels(
            env,
            env->NewIntArray(static_cast<jsize>(pixel_count)));
    if (pixels.get() == nullptr || env->ExceptionCheck()) {
        return false;
    }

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
        readable_copy.reset(copyHardwareBitmapToArgb8888(env, bitmap, bitmap_class.get()));
        if (readable_copy.get() == nullptr || env->ExceptionCheck()) {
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
    jint *argb = env->GetIntArrayElements(pixels.get(), nullptr);
    if (argb == nullptr || env->ExceptionCheck()) {
        return false;
    }
    /* Android guarantees non-premultiplied sRGB ARGB values from Bitmap.getPixels(). */
    for (size_t index = 0; index < pixel_count; ++index) {
        const uint32_t color = static_cast<uint32_t>(argb[index]);
        rgba[index * 4U] = static_cast<uint8_t>((color >> 16U) & 0xffU);
        rgba[index * 4U + 1U] = static_cast<uint8_t>((color >> 8U) & 0xffU);
        rgba[index * 4U + 2U] = static_cast<uint8_t>(color & 0xffU);
        rgba[index * 4U + 3U] = preserve_alpha
                ? static_cast<uint8_t>((color >> 24U) & 0xffU)
                : static_cast<uint8_t>(0xffU);
    }
    env->ReleaseIntArrayElements(pixels.get(), argb, JNI_ABORT);
    return !env->ExceptionCheck();
}

bool quantizeBitmap(
        JNIEnv *env,
        jobject bitmap,
        const pngquant::Options &options,
        bool measure_quality,
        QuantizedImage &output) {
    if (bitmap == nullptr) {
        throwJava(env, "java/lang/IllegalArgumentException", "Bitmap is null");
        return false;
    }

    AndroidBitmapInfo info{};
    if (AndroidBitmap_getInfo(env, bitmap, &info) != ANDROID_BITMAP_RESULT_SUCCESS) {
        throwJava(env, "java/lang/IllegalArgumentException", "Unable to inspect Bitmap");
        return false;
    }
    if (info.width == 0 || info.height == 0 || info.width > INT_MAX || info.height > INT_MAX) {
        throwJava(env, "java/lang/IllegalArgumentException", "Bitmap dimensions are unsupported");
        return false;
    }
    if (info.width > std::numeric_limits<size_t>::max() / info.height) {
        throwJava(env, "java/lang/IllegalArgumentException", "Bitmap pixel count overflows address space");
        return false;
    }
    const size_t pixel_count = static_cast<size_t>(info.width) * info.height;
    if (pixel_count > static_cast<size_t>(INT_MAX)) {
        throwJava(env, "java/lang/IllegalArgumentException", "Bitmap is too large to quantize");
        return false;
    }

    std::vector<uint8_t> rgba;
    if (!readBitmapAsSrgbRgba(
            env,
            bitmap,
            static_cast<jint>(info.width),
            static_cast<jint>(info.height),
            pixel_count,
            options.preserve_alpha,
            rgba)) {
        return false;
    }

    LiqAttr attr(liq_attr_create());
    if (!attr) {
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

    std::vector<void *> rows(info.height);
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
    if (quantization_status != LIQ_OK || !result) {
        throwJava(env, "java/io/IOException", "Image quantization failed");
        return false;
    }

    if (liq_set_dithering_level(result.get(), options.dithering_level) != LIQ_OK) {
        throwJava(env, "java/io/IOException", "Unable to configure quantization dithering");
        return false;
    }

    output.indexed.resize(pixel_count);
    if (liq_write_remapped_image(
            result.get(),
            image.get(),
            output.indexed.data(),
            output.indexed.size()) != LIQ_OK) {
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

jbyteArray encodeToByteArray(JNIEnv *env, const QuantizedImage &image) {
    uint8_t *encoded_data = nullptr;
    size_t encoded_size = 0;
    if (!pngquant_encode_indexed_png(
            image.indexed.data(),
            image.width,
            image.height,
            image.palette,
            image.palette_size,
            &encoded_data,
            &encoded_size)) {
        throwJava(env, "java/io/IOException", "Unable to encode the quantized PNG");
        return nullptr;
    }
    std::unique_ptr<uint8_t, decltype(&std::free)> encoded(encoded_data, &std::free);
    if (encoded_size == 0 || encoded_size > static_cast<size_t>(INT_MAX)) {
        throwJava(env, "java/io/IOException", "Quantized PNG output size is unsupported");
        return nullptr;
    }

    jbyteArray output = env->NewByteArray(static_cast<jsize>(encoded_size));
    if (output == nullptr || env->ExceptionCheck()) {
        return nullptr;
    }
    env->SetByteArrayRegion(
            output,
            0,
            static_cast<jsize>(encoded_size),
            reinterpret_cast<const jbyte *>(encoded.get()));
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

jobject createJavaQuantizationResult(
        JNIEnv *env,
        jbyteArray bytes,
        jint quality,
        jdouble quantization_error) {
    LocalRef<jclass> result_class(
            env,
            env->FindClass("org/autojs/autojs/runtime/api/PngQuantBridge$Result"));
    if (result_class.get() == nullptr || env->ExceptionCheck()) {
        return nullptr;
    }
    jmethodID constructor = env->GetMethodID(result_class.get(), "<init>", "([BID)V");
    if (constructor == nullptr || env->ExceptionCheck()) {
        return nullptr;
    }
    return env->NewObject(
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
        jdouble quantization_error) {
    LocalRef<jclass> result_class(
            env,
            env->FindClass("org/autojs/autojs/runtime/api/PngQuantBridge$OutputResult"));
    if (result_class.get() == nullptr || env->ExceptionCheck()) {
        return nullptr;
    }
    jmethodID constructor = env->GetMethodID(result_class.get(), "<init>", "(JID)V");
    if (constructor == nullptr || env->ExceptionCheck()) {
        return nullptr;
    }
    return env->NewObject(
            result_class.get(),
            constructor,
            size,
            quality,
            quantization_error);
}

template<typename Return, typename Function>
Return invokeSafely(JNIEnv *env, Return failure, Function &&function) {
    try {
        return std::forward<Function>(function)();
    } catch (const std::bad_alloc &) {
        throwJava(env, "java/lang/OutOfMemoryError", "Image quantization ran out of native memory");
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
        const pngquant::Options &options) {
    return invokeSafely<jbyteArray>(env, nullptr, [&]() -> jbyteArray {
        QuantizedImage image;
        if (!quantizeBitmap(env, bitmap, options, false, image)) {
            return nullptr;
        }
        return encodeToByteArray(env, image);
    });
}

jobject quantizeToResultSafely(
        JNIEnv *env,
        jobject bitmap,
        const pngquant::Options &options) {
    return invokeSafely<jobject>(env, nullptr, [&]() -> jobject {
        QuantizedImage image;
        if (!quantizeBitmap(env, bitmap, options, true, image)) {
            return nullptr;
        }
        LocalRef<jbyteArray> bytes(env, encodeToByteArray(env, image));
        if (bytes.get() == nullptr || env->ExceptionCheck()) {
            return nullptr;
        }
        return createJavaQuantizationResult(
                env,
                bytes.get(),
                image.quality,
                image.quantization_error);
    });
}

jobject quantizeToFileDescriptorSafely(
        JNIEnv *env,
        jobject bitmap,
        jobject file_descriptor,
        const pngquant::Options &options) {
    return invokeSafely<jobject>(env, nullptr, [&]() -> jobject {
        const int descriptor = getFileDescriptor(env, file_descriptor);
        if (descriptor < 0 || env->ExceptionCheck()) {
            return nullptr;
        }
        QuantizedImage image;
        if (!quantizeBitmap(env, bitmap, options, true, image)) {
            return nullptr;
        }
        uint64_t output_size = 0;
        if (!pngquant_encode_indexed_png_to_fd(
                image.indexed.data(),
                image.width,
                image.height,
                image.palette,
                image.palette_size,
                descriptor,
                &output_size)) {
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
                image.quantization_error);
    });
}

}  // namespace

extern "C" JNIEXPORT jbyteArray JNICALL
Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantize(
        JNIEnv *env,
        jclass,
        jobject bitmap,
        jint quality) {
    return quantizeToBytesSafely(env, bitmap, pngquant::legacyOptions(quality));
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
    return quantizeToBytesSafely(env, bitmap, options);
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
    return quantizeToResultSafely(env, bitmap, options);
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
    return quantizeToResultSafely(env, bitmap, options);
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
    return quantizeToFileDescriptorSafely(env, bitmap, file_descriptor, options);
}

extern "C" JNIEXPORT jstring JNICALL
Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeProbe(JNIEnv *env, jclass) {
    static_assert(PNG_LIBPNG_VER == 10649, "Update the runtime probe when libpng changes");
    static_assert(PNGQ_RUNTIME_ABI_VERSION == 1, "Update the plugin contract when the native ABI changes");
    return env->NewStringUTF(
            "libimagequant=" LIQ_VERSION_STRING ";libpng=1.6.49;nativeAbi=1;stl=c++_static");
}
