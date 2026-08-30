#ifndef AUTOJS6_PNG_QUANT_OPTIONS_H
#define AUTOJS6_PNG_QUANT_OPTIONS_H

#include <cmath>

namespace pngquant {

constexpr int kMinColors = 2;
constexpr int kMaxColors = 256;
constexpr int kMinSpeed = 1;
constexpr int kMaxSpeed = 10;
constexpr int kMinQuality = 0;
constexpr int kMaxQuality = 100;
constexpr int kMinPosterizeBits = 0;
constexpr int kMaxPosterizeBits = 4;

constexpr int kLegacyMaxColors = kMaxColors;
constexpr int kLegacySpeed = 8;
constexpr float kLegacyDitheringLevel = 0.0F;
constexpr int kLegacyPosterizeBits = 0;
constexpr bool kLegacyPreserveAlpha = true;

struct Options {
    int max_colors;
    int speed;
    int min_quality;
    int max_quality;
    float dithering_level;
    int posterize_bits;
    bool preserve_alpha;
};

enum class OptionsError {
    kNone,
    kQualityRange,
    kDitheringNotFinite,
};

constexpr int clamp(int value, int minimum, int maximum) {
    return value < minimum ? minimum : value > maximum ? maximum : value;
}

constexpr Options legacyOptions(int quality) {
    const int normalized_quality = clamp(quality, kMinQuality, kMaxQuality);
    return {
            kLegacyMaxColors,
            kLegacySpeed,
            normalized_quality,
            normalized_quality,
            kLegacyDitheringLevel,
            kLegacyPosterizeBits,
            kLegacyPreserveAlpha,
    };
}

inline OptionsError normalizeOptions(
        int max_colors,
        int speed,
        int min_quality,
        int max_quality,
        float dithering_level,
        int posterize_bits,
        Options &normalized,
        bool preserve_alpha = true) {
    if (min_quality > max_quality) {
        return OptionsError::kQualityRange;
    }
    if (!std::isfinite(dithering_level)) {
        return OptionsError::kDitheringNotFinite;
    }

    normalized = {
            clamp(max_colors, kMinColors, kMaxColors),
            clamp(speed, kMinSpeed, kMaxSpeed),
            clamp(min_quality, kMinQuality, kMaxQuality),
            clamp(max_quality, kMinQuality, kMaxQuality),
            dithering_level < 0.0F
                    ? 0.0F
                    : dithering_level > 1.0F ? 1.0F : dithering_level,
            clamp(posterize_bits, kMinPosterizeBits, kMaxPosterizeBits),
            preserve_alpha,
    };
    return OptionsError::kNone;
}

inline const char *optionsErrorMessage(OptionsError error) {
    switch (error) {
        case OptionsError::kQualityRange:
            return "minQuality must not exceed maxQuality";
        case OptionsError::kDitheringNotFinite:
            return "ditheringLevel must be finite";
        case OptionsError::kNone:
            return "";
    }
    return "Quantization options are invalid";
}

static_assert(clamp(1, kMinColors, kMaxColors) == 2, "maxColors lower clamp changed");
static_assert(clamp(257, kMinColors, kMaxColors) == 256, "maxColors upper clamp changed");
static_assert(clamp(0, kMinSpeed, kMaxSpeed) == 1, "speed lower clamp changed");
static_assert(clamp(11, kMinSpeed, kMaxSpeed) == 10, "speed upper clamp changed");
static_assert(clamp(-1, kMinQuality, kMaxQuality) == 0, "quality lower clamp changed");
static_assert(clamp(101, kMinQuality, kMaxQuality) == 100, "quality upper clamp changed");
static_assert(clamp(-1, kMinPosterizeBits, kMaxPosterizeBits) == 0,
              "posterize lower clamp changed");
static_assert(clamp(5, kMinPosterizeBits, kMaxPosterizeBits) == 4,
              "posterize upper clamp changed");
static_assert(legacyOptions(80).max_colors == 256, "legacy color budget changed");
static_assert(legacyOptions(80).speed == 8, "legacy speed changed");
static_assert(legacyOptions(80).min_quality == 80, "legacy minimum quality changed");
static_assert(legacyOptions(80).max_quality == 80, "legacy maximum quality changed");
static_assert(legacyOptions(80).dithering_level == 0.0F, "legacy dithering changed");
static_assert(legacyOptions(80).posterize_bits == 0, "legacy posterization changed");
static_assert(legacyOptions(80).preserve_alpha, "legacy alpha handling changed");

}  // namespace pngquant

#endif
