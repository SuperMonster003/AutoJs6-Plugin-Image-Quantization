#ifndef AUTOJS6_PNG_MEMORY_ENCODER_H
#define AUTOJS6_PNG_MEMORY_ENCODER_H

#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

typedef struct PngQuantPaletteEntry {
    uint8_t red;
    uint8_t green;
    uint8_t blue;
    uint8_t alpha;
} PngQuantPaletteEntry;

typedef int (*PngQuantShouldCancel)(void *user_data);
typedef void *(*PngQuantAllocate)(void *user_data, size_t size);
typedef void *(*PngQuantReallocate)(void *user_data, void *pointer, size_t size);
typedef void (*PngQuantFree)(void *user_data, void *pointer);

/** Optional execution hooks used by the v4 resource-control JNI surface. */
typedef struct PngQuantExecutionControl {
    void *user_data;
    PngQuantShouldCancel should_cancel;
    PngQuantAllocate allocate;
    PngQuantReallocate reallocate;
    PngQuantFree free;
} PngQuantExecutionControl;

int pngquant_encode_indexed_png(
        const uint8_t *indexed_pixels,
        uint32_t width,
        uint32_t height,
        const PngQuantPaletteEntry *palette,
        uint32_t palette_size,
        uint8_t **output_data,
        size_t *output_size);

int pngquant_encode_indexed_png_controlled(
        const uint8_t *indexed_pixels,
        uint32_t width,
        uint32_t height,
        const PngQuantPaletteEntry *palette,
        uint32_t palette_size,
        uint8_t **output_data,
        size_t *output_size,
        const PngQuantExecutionControl *control);

int pngquant_encode_indexed_png_to_fd(
        const uint8_t *indexed_pixels,
        uint32_t width,
        uint32_t height,
        const PngQuantPaletteEntry *palette,
        uint32_t palette_size,
        int output_fd,
        uint64_t *output_size);

int pngquant_encode_indexed_png_to_fd_controlled(
        const uint8_t *indexed_pixels,
        uint32_t width,
        uint32_t height,
        const PngQuantPaletteEntry *palette,
        uint32_t palette_size,
        int output_fd,
        uint64_t *output_size,
        const PngQuantExecutionControl *control);

#ifdef __cplusplus
}
#endif

#endif
