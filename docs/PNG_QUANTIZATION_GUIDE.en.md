# AutoJs6 PNG quantization guide

This guide is for script authors. It covers installation, a runnable script, parameter tradeoffs, result fields, and troubleshooting. Image Quantization is a headless runtime plugin; scripts call it through the AutoJs6 `images` API.

## Before you start

1. Use AutoJs6 with host version code `5239` or newer.
2. Download the plugin APK from this project's Releases page.
3. Install `universal` when you do not know the process ABI; it contains all four supported ABIs.
4. Enable Image Quantization in the AutoJs6 plugin center. Grant in-process loading only to a plugin installed from a source you trust.
5. Restart AutoJs6 after installing or upgrading the plugin. A native library that is already loaded cannot be replaced safely inside the same process.

### Choosing an ABI

| APK label | Intended environment | Recommendation |
| --- | --- | --- |
| `arm64-v8a` | Most modern Android phones and tablets | Prefer when you know the process is 64-bit ARM |
| `armeabi-v7a` | Older 32-bit ARM devices or environments that require a 32-bit process | Use only when 32-bit ARM is required |
| `x86_64` | 64-bit x86 Android emulators | Match an x86_64 emulator |
| `x86` | 32-bit x86 Android emulators | Match an older x86 emulator |
| `universal` | Unknown ABI, multi-architecture coverage, or APK Builder output for several ABIs | Safest choice, with a larger APK |

A single-ABI APK must match the ABI of the actual process. A 64-bit-capable device may still run a 32-bit process, so use `universal` when that detail is uncertain.

## Five-minute quick start

Put [png-quantization.js](../examples/png-quantization.js) next to a file named `input.png`, then run the script with AutoJs6. It creates `output.quantized.png` and prints the before/after size, percentage saved, achieved quality, quantization error, and peak additional working memory.

The essential call is:

```javascript
const result = images.quantizeToFile("./input.png", "./output.quantized.png", {
    maxColors: 256,
    speed: 4,
    minQuality: 0,
    maxQuality: 100,
    ditheringLevel: 1.0,
    posterizeBits: 0,
    preserveAlpha: true,
    maxPixels: 16000000,
    maxMemoryBytes: 256 * 1024 * 1024,
});

console.log(result.path);
console.log(result.size);
console.log(result.quality);
console.log(result.quantizationError);
console.log(result.peakWorkingMemoryBytes);
```

When given a path, AutoJs6 reads the PNG, invokes the plugin, and streams an indexed PNG to the destination. `quantizeToFile` creates missing parent directories and avoids holding the complete encoded output in a JavaScript byte array.

Use `images.quantize(imageOrPath, options)` when you need a byte array. It returns the same metrics and exposes the PNG as `bytes`. Prefer `quantizeToFile` for large images or file-only workflows.

## Parameters and tradeoffs

| Option | Range and default | Effect and recommendation |
| --- | --- | --- |
| `maxColors` | `2..256`, default `256` | Palette limit. Lower values usually shrink files but merge subtle colors and gradients. Start photographs at 256, then try 128; icons and pixel art can go lower. |
| `speed` | `1..10`, default `8` | Lower values search more thoroughly and run more slowly. Use `3..5` for release quality, `8` for fast batches, and `10` for previews. |
| `quality` | `0..100`, no independent shortcut default | Strict shortcut equivalent to setting `minQuality` and `maxQuality` to the same value. It fails when that exact threshold cannot be met; do not treat it as an ordinary compression level. |
| `minQuality` | `0..100`, default `0` | Acceptable lower bound. `0` means best effort and reports the achieved quality; a positive value enables a strict gate. |
| `maxQuality` | `0..100`, default `100` | libimagequant quality upper bound. It must not be lower than `minQuality`. |
| `ditheringLevel` | `0.0..1.0`, default `0.0` | Dithering reduces gradient banding at the cost of fine-grained noise and a larger file. Try `0.7..1.0` for photos and `0..0.3` for flat UI or pixel art. |
| `posterizeBits` | `0..4`, default `0` | Minimum posterization level; `0` disables it. Enable only for deliberate stepped-color or posterized output. |
| `preserveAlpha` | Boolean, default `true` | Preserves transparency and emits tRNS when needed. Set `false` only when transparent pixels may safely become opaque. |
| `maxPixels` | Positive integer, default `16000000` | Input pixel budget that rejects malformed or oversized images before large allocations. |
| `maxMemoryBytes` | Positive integer, default `268435456` | Additional plugin working-memory budget, 256 MiB by default. Resizing first is usually safer than raising this blindly. |

### Recommended starting points

- Photos and detailed illustrations: `maxColors=256`, `speed=4`, `minQuality=0`, `maxQuality=100`, `ditheringLevel=1.0`.
- Size-first web assets: start with `maxColors=128`, `speed=6`, `ditheringLevel=0.8`, then inspect gradients and skin tones.
- Icons and flat UI: start with `maxColors=64`, `speed=4`, `ditheringLevel=0.0`; increase colors or dithering when edges show banding.
- Rejecting low-quality output: set `minQuality` explicitly and handle `PNG_QUANTIZATION_QUALITY_TOO_LOW`.

Do not compare byte counts alone. Keep representative source images for each content class and inspect smooth gradients, translucent edges, small text, fine lines, and skin tones. `quality` and `quantizationError` are useful regression signals, not substitutes for visual review.

## Result fields

`images.quantizeToFile` returns:

- `path`: resolved output path.
- `size`: number of PNG bytes written.
- `quality`: achieved quality reported by libimagequant, from `0` to `100`.
- `quantizationError`: quantization error; lower generally means closer to the input.
- `peakWorkingMemoryBytes`: peak additional working memory for this operation, or `-1` for an older runtime that cannot report it.

`images.quantize` returns the same metrics and also exposes the PNG byte array as `bytes`.

## Real output comparison

The following 1536x1024 PNGs were generated and verified through this plugin's x86_64 JNI path. The input is a truecolor sRGB PNG. The output uses `maxColors=256`, `speed=4`, `minQuality=0`, `maxQuality=100`, `ditheringLevel=1.0`, `posterizeBits=0`, and `preserveAlpha=true`.

| Original PNG | Quantized PNG |
| --- | --- |
| ![Original market still-life sample](assets/market-source.png) | ![256-color quantized market still-life sample](assets/market-quantized.png) |
| 2,416,557 bytes, truecolor | 724,168 bytes, 256-color palette |

The output removes `1,692,389` bytes, or `70.03%`. The plugin reports achieved quality `69` and quantization error `9.832701580618945`; ImageMagick measured decoded-pixel SSIM `0.860355` and PSNR `33.5517 dB`. At 100%, slight dither grain is visible in the smooth sky and defocused foliage, and a few low-contrast textures merge. Subject outlines, citrus peel, ceramic glaze, linen, and wood grain remain clear. [Asset notes](assets/README.md) record the hashes and method. On x86_64, the instrumentation test requires exactly matching decoded ARGB pixels, quality, and quantization error. Android system zlib versions can produce different lossless compression bytes, so the byte counts and hashes describe the checked-in fixtures. All four ABIs must pass the indexed-PNG structure, at least 65% size reduction, quality and error ranges, and decoded per-pixel mean RGB error checks.

## Troubleshooting

### There is no interface after installation

That is expected. The plugin has no launcher screen. Enable it in the AutoJs6 plugin center, then use it through the `images` API.

### `PLUGIN_NOT_FOUND`

The plugin is not installed, is installed under another Android user/work profile, or was removed. Reinstall it from a trusted Release and confirm that it appears in the plugin center.

### `PLUGIN_DISABLED` or `IN_PROCESS_TRUST_REQUIRED`

Enable the plugin and approve trusted in-process loading in the plugin center. Never authorize an APK from an unknown source.

### `HOST_VERSION_TOO_LOW`

The AutoJs6 host version code is below `5239`. Upgrade the host and run the script again.

### `ABI_NOT_SUPPORTED` or `NATIVE_ABIS_MISMATCH`

The APK does not match the actual process ABI. Install the corresponding single-ABI build, or use `universal` when uncertain. APK Builder workflows that need several ABIs should also use `universal`.

### `OPTIONS_API_UNSUPPORTED`, `QUANTIZATION_RESULT_API_UNSUPPORTED`, `COLOR_IO_API_UNSUPPORTED`, or `RESOURCE_CONTROL_API_UNSUPPORTED`

The installed plugin predates a capability required by the script. Install the latest plugin and fully restart AutoJs6. Do not hide missing resource-control support merely by deleting the new limits.

### `PLUGIN_CHANGED_RESTART_REQUIRED`

The plugin was updated after its native runtime had already been loaded. Save the script, exit AutoJs6 completely, and restart it.

### `PNG_QUANTIZATION_QUALITY_TOO_LOW`

The input cannot satisfy an explicit lower quality bound with the selected palette. Lower `minQuality` or set it to `0`, increase `maxColors`, or retain the source file. Remember that `quality: 80` is the strict pair `minQuality=80` and `maxQuality=80`.

### `PNG_QUANTIZATION_RESOURCE_LIMIT`

The input exceeds `maxPixels`, or its estimated additional memory exceeds `maxMemoryBytes`. Prefer reducing dimensions or splitting the job. Raise a budget only after confirming available device memory. The exception reports actual pixels, estimated memory, and configured limits.

### `PNG_QUANTIZATION_CANCELLED`

The script stopped, the runtime exited, or the request was explicitly cancelled. This is a normal bounded interruption, not a native crash.

### `NATIVE_LIBRARY_INVALID`, `NATIVE_LIBRARY_LOAD_FAILED`, or `RUNTIME_PROBE_MISMATCH`

The APK may be damaged, ABI-mismatched, untrusted, or an old payload may still be resident. Verify the Release artifact, reinstall the correct ABI or universal build, and restart. If it persists, report the complete error code, device ABI, AutoJs6 version, and plugin version rather than only the final stack-trace line.

### Output path or I/O errors

Use a location writable by the script, confirm that the input is decodable, and make sure another task is not holding the file. For public locations governed by scoped storage, use a path already authorized to AutoJs6 or access granted through the system picker.

## Compatibility strategy for scripts

- Numeric `quality` remains available for legacy PNG compression calls.
- New scripts should prefer named options, omit `minQuality` or set it to `0`, and decide whether to replace the source after reading the achieved quality.
- Prefer `quantizeToFile` for large images and keep the default pixel and memory budgets.
- In batch jobs, record source size, output size, achieved quality, and error code per file so one problematic image does not make the whole batch opaque.
