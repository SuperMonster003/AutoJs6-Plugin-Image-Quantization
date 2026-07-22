#include "PngMemoryEncoder.h"

#include <android/log.h>
#include <limits.h>
#include <png.h>
#include <setjmp.h>
#include <stdlib.h>
#include <string.h>

#define PNGQ_TAG "PNGQ"
#define PNGQ_MAX_OUTPUT_BYTES ((size_t) INT32_MAX)

typedef struct MemoryWriter {
    uint8_t *data;
    size_t size;
    size_t capacity;
} MemoryWriter;

static void pngquant_error(png_structp png_ptr, png_const_charp message) {
    __android_log_print(ANDROID_LOG_ERROR, PNGQ_TAG, "libpng error: %s", message);
    png_longjmp(png_ptr, 1);
}

static void pngquant_warning(png_structp png_ptr, png_const_charp message) {
    (void) png_ptr;
    __android_log_print(ANDROID_LOG_WARN, PNGQ_TAG, "libpng warning: %s", message);
}

static void pngquant_write(png_structp png_ptr, png_bytep data, png_size_t length) {
    MemoryWriter *writer = (MemoryWriter *) png_get_io_ptr(png_ptr);
    if (writer == NULL || length > PNGQ_MAX_OUTPUT_BYTES - writer->size) {
        png_error(png_ptr, "PNG output exceeds the supported size");
        return;
    }

    const size_t required = writer->size + length;
    if (required > writer->capacity) {
        size_t capacity = writer->capacity == 0 ? 64U * 1024U : writer->capacity;
        while (capacity < required) {
            if (capacity > PNGQ_MAX_OUTPUT_BYTES / 2U) {
                capacity = PNGQ_MAX_OUTPUT_BYTES;
                break;
            }
            capacity *= 2U;
        }
        uint8_t *resized = (uint8_t *) realloc(writer->data, capacity);
        if (resized == NULL) {
            png_error(png_ptr, "Unable to allocate PNG output buffer");
            return;
        }
        writer->data = resized;
        writer->capacity = capacity;
    }

    memcpy(writer->data + writer->size, data, length);
    writer->size = required;
}

static void pngquant_flush(png_structp png_ptr) {
    (void) png_ptr;
}

int pngquant_encode_indexed_png(
        const uint8_t *indexed_pixels,
        uint32_t width,
        uint32_t height,
        const PngQuantPaletteEntry *palette,
        uint32_t palette_size,
        uint8_t **output_data,
        size_t *output_size) {
    if (indexed_pixels == NULL || width == 0 || height == 0 || palette == NULL ||
        palette_size == 0 || palette_size > 256 || output_data == NULL || output_size == NULL) {
        return 0;
    }

    *output_data = NULL;
    *output_size = 0;
    /*
     * libpng reports failures with longjmp. State modified after setjmp must not
     * live in an automatic object whose value is read after that jump, so keep
     * the writer itself on the heap and only retain an unchanged pointer here.
     */
    MemoryWriter *writer = (MemoryWriter *) calloc(1, sizeof(*writer));
    if (writer == NULL) {
        return 0;
    }
    png_structp png_ptr = png_create_write_struct(
            PNG_LIBPNG_VER_STRING,
            NULL,
            pngquant_error,
            pngquant_warning);
    if (png_ptr == NULL) {
        free(writer);
        return 0;
    }
    png_infop info_ptr = png_create_info_struct(png_ptr);
    if (info_ptr == NULL) {
        png_destroy_write_struct(&png_ptr, NULL);
        free(writer);
        return 0;
    }

    /* This setjmp frame lives in a C translation unit and never crosses C++ objects. */
    if (setjmp(png_jmpbuf(png_ptr)) != 0) {
        png_destroy_write_struct(&png_ptr, &info_ptr);
        free(writer->data);
        free(writer);
        return 0;
    }

    png_set_write_fn(png_ptr, writer, pngquant_write, pngquant_flush);
    png_set_IHDR(
            png_ptr,
            info_ptr,
            width,
            height,
            8,
            PNG_COLOR_TYPE_PALETTE,
            PNG_INTERLACE_NONE,
            PNG_COMPRESSION_TYPE_DEFAULT,
            PNG_FILTER_TYPE_DEFAULT);
    png_set_compression_level(png_ptr, 3);
    png_set_filter(png_ptr, PNG_FILTER_TYPE_BASE, PNG_FILTER_NONE);

    png_color png_palette[256];
    png_byte transparency[256];
    int transparency_size = 0;
    for (uint32_t index = 0; index < palette_size; ++index) {
        png_palette[index].red = palette[index].red;
        png_palette[index].green = palette[index].green;
        png_palette[index].blue = palette[index].blue;
        transparency[index] = palette[index].alpha;
        if (transparency[index] < 255) {
            transparency_size = (int) index + 1;
        }
    }
    png_set_PLTE(png_ptr, info_ptr, png_palette, (int) palette_size);
    if (transparency_size > 0) {
        png_set_tRNS(png_ptr, info_ptr, transparency, transparency_size, NULL);
    }

    png_write_info(png_ptr, info_ptr);
    for (uint32_t row = 0; row < height; ++row) {
        png_write_row(png_ptr, (png_const_bytep) (indexed_pixels + (size_t) row * width));
    }
    png_write_end(png_ptr, info_ptr);
    png_destroy_write_struct(&png_ptr, &info_ptr);

    if (writer->size == 0) {
        free(writer->data);
        free(writer);
        return 0;
    }
    *output_data = writer->data;
    *output_size = writer->size;
    free(writer);
    return 1;
}
