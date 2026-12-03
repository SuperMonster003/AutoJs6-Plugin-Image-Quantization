The Image Quantization plugin adds PNG quantization (lossy compression) to AutoJs6: it turns truecolor PNGs into palette PNGs with fewer colors and smaller files while looking almost the same. It uses libimagequant, the engine behind pngquant, has no standalone screen and is called by AutoJs6 automatically when needed.

### Getting started

1. Make sure this plugin is enabled in the AutoJs6 Plugin Center.
2. Call `images.quantizeToFile` or `images.quantize` in a script to compress a PNG. Examples follow below.

### Using it in scripts

Quantize an image straight into a file and check the resulting quality and size:

```js
let result = images.quantizeToFile("./source.png", "./quantized.png", {
    maxColors: 64,
    maxQuality: 90,
});
console.log(result.quality, result.size);
```

To check the quality before deciding whether to save, use `images.quantize`, which returns the encoded bytes:

```js
let result = images.quantize("./source.png", { maxColors: 128 });
if (result.quality >= 70) {
    files.writeBytes("./quantized.png", result.bytes);
}
```

- `maxColors` sets the number of palette colors (2 - 256), and `maxQuality` and `minQuality` set the quality range (0 - 100); a `minQuality` that cannot be reached throws an exception.
- `speed` ranges from 1 to 10, where lower values give higher quality but take longer; `ditheringLevel` ranges from 0 to 1 and sets the dithering strength.
- AutoJs6 also uses this plugin when `images.save`, `images.compress` and similar methods are called with the PNG format and a quality other than 100; `images.compress` defaults to PNG with quality 60.
- MCP Server, Agent and `plugins.tools` can call the `imagequant_quantize` tool of this plugin, which takes the same options as `images.quantize`.

### Requirements

- Android 7.0 or later, AutoJs6 6.8.0 or later.
- The plugin has no interface or launcher icon and needs no extra permissions; AutoJs6 opens the image files that are read and written.

### FAQ

**Why the old version is still in use after updating the plugin**

Once loaded, the quantization engine stays in the AutoJs6 process, so updating the plugin does not replace the version in use. Exit AutoJs6 completely and start it again, and the new version takes effect.

**Why quantization throws an exception**

Common causes are: this plugin is turned off in the Plugin Center or not compatible with AutoJs6; the image has more than 16 million pixels or needs more than 256 MiB of memory; a `minQuality` is set that the color count cannot reach. For the last two, adjust `maxPixels`, `maxMemoryBytes`, `maxColors` or `minQuality`.

See the "Save and compress" section of [AutoJs6 documentation > Images](https://supermonster003.github.io/AutoJs6-Documentation/#/image) for all options and return values, and the [project homepage](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization) for other information.
