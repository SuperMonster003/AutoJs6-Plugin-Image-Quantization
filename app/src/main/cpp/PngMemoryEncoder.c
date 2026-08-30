#include "PngMemoryEncoder.h"

#include <android/log.h>
#include <errno.h>
#include <limits.h>
#include <png.h>
#include <setjmp.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

#define PNGQ_TAG "PNGQ"
#define PNGQ_MAX_OUTPUT_BYTES ((size_t) INT32_MAX)

typedef struct MemoryWriter {
    uint8_t *data;
    size_t size;
    size_t capacity;
    const PngQuantExecutionControl *control;
} MemoryWriter;

typedef struct FileDescriptorWriter {
    int fd;
    uint64_t size;
    const PngQuantExecutionControl *control;
} FileDescriptorWriter;

static int pngquant_is_cancelled(const PngQuantExecutionControl *control) {
    return control != NULL && control->should_cancel != NULL &&
            control->should_cancel(control->user_data);
}

static void *pngquant_allocate_controlled(
        const PngQuantExecutionControl *control,
        size_t size) {
    if (control != NULL && control->allocate != NULL) {
        return control->allocate(control->user_data, size);
    }
    return malloc(size);
}

static void *pngquant_reallocate_controlled(
        const PngQuantExecutionControl *control,
        void *pointer,
        size_t size) {
    if (control != NULL && control->reallocate != NULL) {
        return control->reallocate(control->user_data, pointer, size);
    }
    return realloc(pointer, size);
}

static void pngquant_free_controlled(
        const PngQuantExecutionControl *control,
        void *pointer) {
    if (pointer == NULL) return;
    if (control != NULL && control->free != NULL) {
        control->free(control->user_data, pointer);
        return;
    }
    free(pointer);
}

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
    if (writer == NULL || pngquant_is_cancelled(writer->control)) {
        png_error(png_ptr, "PNG encoding cancelled");
        return;
    }
    if (length > PNGQ_MAX_OUTPUT_BYTES - writer->size) {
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
        uint8_t *resized = (uint8_t *) pngquant_reallocate_controlled(
                writer->control,
                writer->data,
                capacity);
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

static void pngquant_write_to_fd(png_structp png_ptr, png_bytep data, png_size_t length) {
    FileDescriptorWriter *writer = (FileDescriptorWriter *) png_get_io_ptr(png_ptr);
    if (writer == NULL || pngquant_is_cancelled(writer->control)) {
        png_error(png_ptr, "PNG encoding cancelled");
        return;
    }
    if (writer->fd < 0 || length > UINT64_MAX - writer->size) {
        png_error(png_ptr, "PNG file descriptor output is invalid or too large");
        return;
    }

    size_t offset = 0;
    while (offset < length) {
        if (pngquant_is_cancelled(writer->control)) {
            png_error(png_ptr, "PNG encoding cancelled");
            return;
        }
        const ssize_t written = write(writer->fd, data + offset, length - offset);
        if (written < 0 && errno == EINTR) {
            continue;
        }
        if (written <= 0) {
            png_error(png_ptr, "Unable to write PNG data to the file descriptor");
            return;
        }
        offset += (size_t) written;
        writer->size += (uint64_t) written;
    }
}

static void pngquant_flush_fd(png_structp png_ptr) {
    (void) png_ptr;
}

static png_voidp pngquant_png_allocate(png_structp png_ptr, png_alloc_size_t size) {
    const PngQuantExecutionControl *control =
            (const PngQuantExecutionControl *) png_get_mem_ptr(png_ptr);
    return pngquant_allocate_controlled(control, (size_t) size);
}

static void pngquant_png_free(png_structp png_ptr, png_voidp pointer) {
    const PngQuantExecutionControl *control =
            (const PngQuantExecutionControl *) png_get_mem_ptr(png_ptr);
    pngquant_free_controlled(control, pointer);
}

static int pngquant_encode_indexed_png_with_writer(
        const uint8_t *indexed_pixels,
        uint32_t width,
        uint32_t height,
        const PngQuantPaletteEntry *palette,
        uint32_t palette_size,
        void *writer,
        png_rw_ptr write_callback,
        png_flush_ptr flush_callback,
        const PngQuantExecutionControl *control) {
    if (indexed_pixels == NULL || width == 0 || height == 0 || palette == NULL ||
        palette_size == 0 || palette_size > 256 || writer == NULL || write_callback == NULL) {
        return 0;
    }

    if (pngquant_is_cancelled(control)) return 0;

    png_structp png_ptr = control == NULL
            ? png_create_write_struct(
                    PNG_LIBPNG_VER_STRING,
                    NULL,
                    pngquant_error,
                    pngquant_warning)
            : png_create_write_struct_2(
                    PNG_LIBPNG_VER_STRING,
                    NULL,
                    pngquant_error,
                    pngquant_warning,
                    (png_voidp) control,
                    pngquant_png_allocate,
                    pngquant_png_free);
    if (png_ptr == NULL) {
        return 0;
    }
    png_infop info_ptr = png_create_info_struct(png_ptr);
    if (info_ptr == NULL) {
        png_destroy_write_struct(&png_ptr, NULL);
        return 0;
    }

    /* This setjmp frame lives in a C translation unit and never crosses C++ objects. */
    if (setjmp(png_jmpbuf(png_ptr)) != 0) {
        png_destroy_write_struct(&png_ptr, &info_ptr);
        return 0;
    }

    png_set_write_fn(png_ptr, writer, write_callback, flush_callback);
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
    /* Bitmap.getPixels() supplies non-premultiplied sRGB values; declare that contract in PNG. */
    png_set_sRGB(png_ptr, info_ptr, PNG_sRGB_INTENT_PERCEPTUAL);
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
        if (pngquant_is_cancelled(control)) {
            png_error(png_ptr, "PNG encoding cancelled");
        }
        png_write_row(png_ptr, (png_const_bytep) (indexed_pixels + (size_t) row * width));
    }
    png_write_end(png_ptr, info_ptr);
    png_destroy_write_struct(&png_ptr, &info_ptr);
    return 1;
}

int pngquant_encode_indexed_png(
        const uint8_t *indexed_pixels,
        uint32_t width,
        uint32_t height,
        const PngQuantPaletteEntry *palette,
        uint32_t palette_size,
        uint8_t **output_data,
        size_t *output_size) {
    return pngquant_encode_indexed_png_controlled(
            indexed_pixels,
            width,
            height,
            palette,
            palette_size,
            output_data,
            output_size,
            NULL);
}

int pngquant_encode_indexed_png_controlled(
        const uint8_t *indexed_pixels,
        uint32_t width,
        uint32_t height,
        const PngQuantPaletteEntry *palette,
        uint32_t palette_size,
        uint8_t **output_data,
        size_t *output_size,
        const PngQuantExecutionControl *control) {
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
    MemoryWriter *writer = (MemoryWriter *) pngquant_allocate_controlled(control, sizeof(*writer));
    if (writer == NULL) {
        return 0;
    }
    memset(writer, 0, sizeof(*writer));
    writer->control = control;
    if (!pngquant_encode_indexed_png_with_writer(
            indexed_pixels,
            width,
            height,
            palette,
            palette_size,
            writer,
            pngquant_write,
            pngquant_flush,
            control)) {
        pngquant_free_controlled(control, writer->data);
        pngquant_free_controlled(control, writer);
        return 0;
    }

    if (writer->size == 0) {
        pngquant_free_controlled(control, writer->data);
        pngquant_free_controlled(control, writer);
        return 0;
    }
    *output_data = writer->data;
    *output_size = writer->size;
    pngquant_free_controlled(control, writer);
    return 1;
}

int pngquant_encode_indexed_png_to_fd(
        const uint8_t *indexed_pixels,
        uint32_t width,
        uint32_t height,
        const PngQuantPaletteEntry *palette,
        uint32_t palette_size,
        int output_fd,
        uint64_t *output_size) {
    return pngquant_encode_indexed_png_to_fd_controlled(
            indexed_pixels,
            width,
            height,
            palette,
            palette_size,
            output_fd,
            output_size,
            NULL);
}

int pngquant_encode_indexed_png_to_fd_controlled(
        const uint8_t *indexed_pixels,
        uint32_t width,
        uint32_t height,
        const PngQuantPaletteEntry *palette,
        uint32_t palette_size,
        int output_fd,
        uint64_t *output_size,
        const PngQuantExecutionControl *control) {
    if (output_fd < 0 || output_size == NULL) {
        return 0;
    }
    *output_size = 0;

    FileDescriptorWriter *writer = (FileDescriptorWriter *) pngquant_allocate_controlled(
            control,
            sizeof(*writer));
    if (writer == NULL) {
        return 0;
    }
    memset(writer, 0, sizeof(*writer));
    writer->fd = output_fd;
    writer->control = control;
    if (!pngquant_encode_indexed_png_with_writer(
            indexed_pixels,
            width,
            height,
            palette,
            palette_size,
            writer,
            pngquant_write_to_fd,
            pngquant_flush_fd,
            control)) {
        pngquant_free_controlled(control, writer);
        return 0;
    }
    if (writer->size == 0) {
        pngquant_free_controlled(control, writer);
        return 0;
    }
    *output_size = writer->size;
    pngquant_free_controlled(control, writer);
    return 1;
}
