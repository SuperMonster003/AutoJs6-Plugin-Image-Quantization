package io.github.supermonster003.autojs6.plugin.imagequant.tool

/**
 * The catalog this plugin returns from `IPluginToolProvider.getCatalog` (AutoJs6 plugin tool contract v1, MCP Server
 * roadmap P12): the short name `imagequant` and one tool, `quantize`, which AutoJs6 lists as `imagequant_quantize`. The
 * options and their defaults are those of `images.quantize` in AutoJs6 scripts (roadmap D52); out-of-range values are
 * refused by the host's schema check instead of being clamped. The risk is `write`, since AutoJs6 writes the PNG into the
 * working directory.
 */
internal object ImageQuantToolCatalog {

    const val SHORT_NAME = "imagequant"
    const val TOOL_QUANTIZE = "quantize"
    const val OUTPUT_PNG = "png"
    const val TIMEOUT_MS = 60_000L

    /** `images.quantize` uses the quality of `images.save`. */
    const val DEFAULT_QUALITY = 100
    const val DEFAULT_MAX_COLORS = 256
    const val DEFAULT_SPEED = 8
    const val DEFAULT_DITHERING_LEVEL = 0.0
    const val DEFAULT_POSTERIZE_BITS = 0
    const val DEFAULT_PRESERVE_ALPHA = true

    /** The fixed resource limits (roadmap D52), the defaults of the script API. */
    const val MAX_PIXELS = 16_000_000L
    const val MAX_MEMORY_BYTES = 256L * 1024L * 1024L

    val JSON: String = """{
  "shortName": "$SHORT_NAME",
  "tools": [
    {
      "name": "$TOOL_QUANTIZE",
      "title": "Quantize to a small PNG (libimagequant)",
      "description": "Turns an image or the screen into a palette PNG of at most 256 colors with libimagequant, the engine of pngquant, offline on the phone; the PNG is usually much smaller than a full-color one. AutoJs6 writes it into the working directory as the output png. Quality works like pngquant: maxQuality (0-100) is the target, and the call fails with QUALITY_TOO_LOW when the result cannot reach minQuality within maxColors. As in images.quantize of AutoJs6 scripts, quality (default 100) sets maxQuality and, when given, minQuality too; minQuality is 0 otherwise. Images above 16 megapixels or needing more than 256 MiB of working memory are refused. Returns the PNG size, the quality reached and the quantization error.",
      "inputSchema": {
        "type": "object",
        "properties": {
          "image": {"type": "string", "x-autojs6-type": "image", "description": "The image to quantize."},
          "quality": {"type": "integer", "minimum": 0, "maximum": 100, "description": "Sets maxQuality and, unless minQuality is given, minQuality. Default 100."},
          "minQuality": {"type": "integer", "minimum": 0, "maximum": 100, "description": "The lowest acceptable quality; below it the call fails with QUALITY_TOO_LOW."},
          "maxQuality": {"type": "integer", "minimum": 0, "maximum": 100, "description": "The target quality; lower values give smaller files."},
          "maxColors": {"type": "integer", "minimum": 2, "maximum": 256, "default": $DEFAULT_MAX_COLORS, "description": "The most palette colors."},
          "speed": {"type": "integer", "minimum": 1, "maximum": 10, "default": $DEFAULT_SPEED, "description": "1 is the slowest and best, 10 the fastest."},
          "ditheringLevel": {"type": "number", "minimum": 0, "maximum": 1, "default": $DEFAULT_DITHERING_LEVEL, "description": "Floyd-Steinberg dithering, 0 for none."},
          "posterizeBits": {"type": "integer", "minimum": 0, "maximum": 4, "default": $DEFAULT_POSTERIZE_BITS, "description": "Bits of precision dropped per channel, for displays with fewer colors."},
          "preserveAlpha": {"type": "boolean", "default": $DEFAULT_PRESERVE_ALPHA, "description": "Keeps transparency; false makes every pixel opaque."}
        },
        "required": ["image"],
        "additionalProperties": false
      },
      "outputSchema": {
        "type": "object",
        "properties": {
          "width": {"type": "integer"},
          "height": {"type": "integer"},
          "bytes": {"type": "integer"},
          "quality": {"type": "integer"},
          "quantizationError": {"type": "number"},
          "peakWorkingMemoryBytes": {"type": "integer"}
        },
        "required": ["width", "height", "bytes", "quality", "quantizationError", "peakWorkingMemoryBytes"],
        "additionalProperties": false
      },
      "risk": "write",
      "timeoutMs": $TIMEOUT_MS,
      "maxConcurrency": 1,
      "outputs": [{"name": "$OUTPUT_PNG", "mimeType": "image/png", "description": "The quantized PNG."}]
    }
  ]
}"""

    /** The short text of a result. */
    fun summary(width: Int, height: Int, bytes: Long, quality: Int): String =
        "${width}x$height quantized to a PNG of $bytes bytes, quality $quality"
}
