# README comparison assets

These files are checked-in documentation fixtures, not benchmark claims for arbitrary images.

## Source image

- File: `market-source.png`
- Dimensions: 1536x1024
- Encoding: 8-bit truecolor sRGB PNG
- Bytes: `2416557`
- SHA-256: `64a51891db0f772184f63a90e04b2775e6f0c379c8c07ba2c0d54b7d7f6ccdb4`
- Origin: original bitmap generated for this repository with the built-in OpenAI ImageGen tool; no external stock image was used.

Final generation prompt:

```text
Use case: photorealistic-natural
Asset type: source image for an open-source PNG quantization README comparison
Primary request: an original, photorealistic still-life photograph at a small outdoor farmers market table, designed to reveal image-compression differences
Scene/backdrop: softly blurred garden and blue-to-warm sky gradient in the distance
Subject: a natural arrangement of oranges, red berries, green leaves, a turquoise glazed ceramic cup, a folded textured linen cloth, and a weathered wooden tabletop
Style/medium: candid high-resolution editorial photography with realistic fine texture and natural color
Composition/framing: 3:2 landscape, medium close-up, all major objects fully visible, balanced composition with detailed foreground and smooth background gradients
Lighting/mood: soft late-afternoon daylight, gentle highlights and natural shadows
Materials/textures: visible citrus peel, berry seeds, leaf veins, ceramic glaze, linen fibers, and wood grain
Constraints: original generic scene; no people; no text; no labels; no logos; no trademarks; no watermark; realistic color balance
Avoid: CGI appearance, excessive sharpening, artificial bokeh shapes, heavy retouching, posterization, pre-existing color banding
```

## Quantized image

- File: `market-quantized.png`
- Dimensions: 1536x1024
- Encoding: 8-bit indexed sRGB PNG, 256 palette entries
- Bytes: `724168`
- SHA-256: `c89c44b41fab5d2110d1f53a31dbc7226dfe2b58df4d1b35b4be9095b0bdf6f1`
- Reduction: `1692389` bytes / `70.03%`
- Plugin quality: `69`
- Plugin quantization error: `9.832701580618945`
- Decoded-pixel SSIM: `0.860355`
- Decoded-pixel PSNR: `33.5517 dB`

The output was produced by the plugin's x86_64 JNI runtime with:

```text
maxColors=256
speed=4
minQuality=0
maxQuality=100
ditheringLevel=1.0
posterizeBits=0
preserveAlpha=true
maxPixels=16000000
maxMemoryBytes=268435456
```

`PngQuantDocumentationInstrumentedTest` decodes the checked-in source and runs these options on every supported ABI. On x86_64, every decoded ARGB pixel must match `market-quantized.png`, and the reported quality and quantization error must exactly match the documented values. The encoder links Android's system zlib, whose lossless deflate output can vary across OS versions. Runtime PNG byte counts and SHA-256 hashes may therefore differ even when pixels and quality are identical; the byte count and hash above identify the checked-in fixture. The test also verifies that lossless PNG reencoding passes the pixel comparison while changes to color, alpha, width, or height fail it.

Because libimagequant's floating-point path can encode a different but visually equivalent palette on other architectures, those runs require an indexed PNG of the same dimensions, at least 65% size reduction, bounded quality and quantization error, and a decoded mean absolute RGB error no greater than 6 levels per channel. These structural, size, and quality bounds also apply on x86_64. The Gradle documentation gate independently verifies the fixture dimensions, PNG color types, byte counts, hashes, example options, and README references.
