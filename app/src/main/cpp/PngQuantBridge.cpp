#include <jni.h>
#include <android/bitmap.h>
#include <android/log.h>

#include <climits>
#include <cstdint>
#include <cstdlib>
#include <exception>
#include <limits>
#include <memory>
#include <new>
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

class BitmapLocker {
public:
    BitmapLocker(JNIEnv *env, jobject bitmap) : env_(env), bitmap_(bitmap) {}

    bool lock() {
        if (AndroidBitmap_lockPixels(env_, bitmap_, &pixels_) != ANDROID_BITMAP_RESULT_SUCCESS ||
            pixels_ == nullptr) {
            return false;
        }
        locked_ = true;
        return true;
    }

    void *pixels() const { return pixels_; }

    ~BitmapLocker() {
        if (locked_) {
            AndroidBitmap_unlockPixels(env_, bitmap_);
        }
    }

    BitmapLocker(const BitmapLocker &) = delete;
    BitmapLocker &operator=(const BitmapLocker &) = delete;

private:
    JNIEnv *env_;
    jobject bitmap_;
    void *pixels_ = nullptr;
    bool locked_ = false;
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

jbyteArray quantize(JNIEnv *env, jobject bitmap, const pngquant::Options &options) {
    if (bitmap == nullptr) {
        throwJava(env, "java/lang/IllegalArgumentException", "Bitmap is null");
        return nullptr;
    }

    AndroidBitmapInfo info{};
    if (AndroidBitmap_getInfo(env, bitmap, &info) != ANDROID_BITMAP_RESULT_SUCCESS) {
        throwJava(env, "java/lang/IllegalArgumentException", "Unable to inspect Bitmap");
        return nullptr;
    }
    if (info.format != ANDROID_BITMAP_FORMAT_RGBA_8888) {
        throwJava(env, "java/lang/IllegalArgumentException", "Bitmap must use RGBA_8888 pixels");
        return nullptr;
    }
    if (info.width == 0 || info.height == 0 || info.width > INT_MAX || info.height > INT_MAX) {
        throwJava(env, "java/lang/IllegalArgumentException", "Bitmap dimensions are unsupported");
        return nullptr;
    }
    if (info.width > std::numeric_limits<size_t>::max() / info.height) {
        throwJava(env, "java/lang/IllegalArgumentException", "Bitmap pixel count overflows address space");
        return nullptr;
    }
    const size_t pixel_count = static_cast<size_t>(info.width) * info.height;
    if (pixel_count > static_cast<size_t>(INT_MAX)) {
        throwJava(env, "java/lang/IllegalArgumentException", "Bitmap is too large to quantize");
        return nullptr;
    }
    if (info.width > std::numeric_limits<uint32_t>::max() / 4U || info.stride < info.width * 4U) {
        throwJava(env, "java/lang/IllegalArgumentException", "Bitmap row stride is invalid");
        return nullptr;
    }

    BitmapLocker locker(env, bitmap);
    if (!locker.lock()) {
        throwJava(env, "java/io/IOException", "Unable to lock Bitmap pixels");
        return nullptr;
    }

    LiqAttr attr(liq_attr_create());
    if (!attr) {
        throwJava(env, "java/io/IOException", "Unable to initialize libimagequant");
        return nullptr;
    }
    if (liq_set_speed(attr.get(), options.speed) != LIQ_OK ||
        liq_set_quality(attr.get(), options.min_quality, options.max_quality) != LIQ_OK ||
        liq_set_max_colors(attr.get(), options.max_colors) != LIQ_OK ||
        liq_set_min_posterization(attr.get(), options.posterize_bits) != LIQ_OK) {
        throwJava(env, "java/io/IOException", "Unable to configure libimagequant");
        return nullptr;
    }

    if (info.height > 1U &&
        static_cast<size_t>(info.height - 1U) >
                std::numeric_limits<size_t>::max() / static_cast<size_t>(info.stride)) {
        throwJava(env, "java/lang/IllegalArgumentException", "Bitmap row offsets overflow address space");
        return nullptr;
    }
    auto *pixel_bytes = static_cast<uint8_t *>(locker.pixels());
    std::vector<void *> rows(info.height);
    for (uint32_t row = 0; row < info.height; ++row) {
        rows[row] = pixel_bytes + static_cast<size_t>(row) * info.stride;
    }
    LiqImage image(liq_image_create_rgba_rows(
            attr.get(),
            rows.data(),
            static_cast<int>(info.width),
            static_cast<int>(info.height),
            0.0));
    if (!image) {
        throwJava(env, "java/io/IOException", "Unable to create the quantization image");
        return nullptr;
    }

    liq_result *raw_result = nullptr;
    if (liq_image_quantize(image.get(), attr.get(), &raw_result) != LIQ_OK || raw_result == nullptr) {
        throwJava(env, "java/io/IOException", "Image quantization failed");
        return nullptr;
    }
    LiqResult result(raw_result);

    if (liq_set_dithering_level(result.get(), options.dithering_level) != LIQ_OK) {
        throwJava(env, "java/io/IOException", "Unable to configure quantization dithering");
        return nullptr;
    }

    std::vector<uint8_t> indexed(pixel_count);
    if (liq_write_remapped_image(
            result.get(), image.get(), indexed.data(), indexed.size()) != LIQ_OK) {
        throwJava(env, "java/io/IOException", "Unable to remap quantized pixels");
        return nullptr;
    }

    const liq_palette *source_palette = liq_get_palette(result.get());
    if (source_palette == nullptr || source_palette->count <= 0 || source_palette->count > 256) {
        throwJava(env, "java/io/IOException", "Image quantization produced an invalid palette");
        return nullptr;
    }
    PngQuantPaletteEntry palette[256]{};
    for (unsigned int index = 0; index < source_palette->count; ++index) {
        palette[index] = {
                source_palette->entries[index].r,
                source_palette->entries[index].g,
                source_palette->entries[index].b,
                source_palette->entries[index].a,
        };
    }

    uint8_t *encoded_data = nullptr;
    size_t encoded_size = 0;
    if (!pngquant_encode_indexed_png(
            indexed.data(),
            info.width,
            info.height,
            palette,
            static_cast<uint32_t>(source_palette->count),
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

jbyteArray quantizeSafely(
        JNIEnv *env,
        jobject bitmap,
        const pngquant::Options &options) {
    try {
        return quantize(env, bitmap, options);
    } catch (const std::bad_alloc &) {
        throwJava(env, "java/lang/OutOfMemoryError", "Image quantization ran out of native memory");
    } catch (const std::exception &error) {
        __android_log_print(ANDROID_LOG_ERROR, PNGQ_TAG, "Native exception: %s", error.what());
        throwJava(env, "java/io/IOException", "Image quantization failed with a native exception");
    } catch (...) {
        __android_log_print(ANDROID_LOG_ERROR, PNGQ_TAG, "Unknown native exception");
        throwJava(env, "java/io/IOException", "Image quantization failed with an unknown native exception");
    }
    return nullptr;
}

}  // namespace

extern "C" JNIEXPORT jbyteArray JNICALL
Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantize(
        JNIEnv *env,
        jclass,
        jobject bitmap,
        jint quality) {
    return quantizeSafely(env, bitmap, pngquant::legacyOptions(quality));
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
    const pngquant::OptionsError error = pngquant::normalizeOptions(
            max_colors,
            speed,
            min_quality,
            max_quality,
            dithering_level,
            posterize_bits,
            options);
    if (error != pngquant::OptionsError::kNone) {
        throwJava(env, "java/lang/IllegalArgumentException", pngquant::optionsErrorMessage(error));
        return nullptr;
    }
    return quantizeSafely(env, bitmap, options);
}

extern "C" JNIEXPORT jstring JNICALL
Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeProbe(JNIEnv *env, jclass) {
    static_assert(PNG_LIBPNG_VER == 10649, "Update the runtime probe when libpng changes");
    static_assert(PNGQ_RUNTIME_ABI_VERSION == 1, "Update the plugin contract when the native ABI changes");
    return env->NewStringUTF(
            "libimagequant=" LIQ_VERSION_STRING ";libpng=1.6.49;nativeAbi=1;stl=c++_static");
}
