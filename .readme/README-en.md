<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <h1>AutoJs6 Image Quantization</h1>

  <p>Native PNG quantization runtime for AutoJs6 that shrinks PNG files with libimagequant 2.17.0, the engine behind pngquant</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-Image-Quantization?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-Image-Quantization?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/commit/2d76a219b8021e73e32e1d3b692a0fc152922aba"><img alt="Created" src="https://img.shields.io/date/1784742315?color=2e7d32&label=Created"/></a>
    <br>
    <a href="https://developer.android.com/studio/archive"><img alt="Android Studio" src="https://img.shields.io/badge/Android%20Studio-2023.3+-B64FC8"/></a>
    <a href="https://www.jetbrains.com/idea/download/other.html"><img alt="IntelliJ IDEA" src="https://img.shields.io/badge/IntelliJ%20IDEA-2023.3+-EE4677"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-Image-Quantization?color=534BAE&label=License"/></a>
  </p>
</div>

### Languages

The current README.md supports the following languages:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-zh-Hant-TW.md)
- English [en] # current
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/.readme/README-ar.md)

### What is this

Image Quantization is a native runtime plugin for AutoJs6. It bundles libimagequant 2.17.0 (the quantization engine behind pngquant) and libpng 1.6.49 into AutoJs6 so scripts can quantize PNG images: reduce the number of colors and the file size dramatically while keeping the result visually near-lossless. The plugin has no user interface of its own. Once installed and enabled in the plugin center, AutoJs6 calls it automatically when needed.

### Runnable example and complete guide

Put `input.png` beside the example to create `output.quantized.png`. The script prints the before and after sizes, achieved quality, quantization error, and peak additional working memory. The complete guide covers ABI selection, every option, result fields, and error codes.

- [Runnable AutoJs6 script](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/examples/png-quantization.js)
- [Complete PNG quantization guide](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/PNG_QUANTIZATION_GUIDE.en.md)

### Output comparison

This 1536x1024 sample was processed through the plugin's real x86_64 JNI path with 256 colors, speed 4, best-effort quality bounds, and 1.0 dithering. x86_64 locks the displayed file byte for byte; the four-ABI gate also verifies indexed structure, compression ratio, and decoded RGB error.

| Original truecolor PNG | Plugin-quantized PNG |
| --- | --- |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-source.png?raw=true" alt="Original truecolor PNG" width="480" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/assets/market-quantized.png?raw=true" alt="Plugin-quantized PNG" width="480" /> |
| 2,416,557 bytes, truecolor | 724,168 bytes, 256-color palette |

The file is `1,692,389` bytes smaller, a `70.03%` reduction. The plugin reports achieved quality `69` and quantization error `9.832701580618945`; decoded-pixel SSIM is `0.860355` and PSNR is `33.5517 dB`.

At 100%, slight dither grain is visible in the smooth sky and defocused foliage, and a few low-contrast textures merge. Subject edges, citrus peel, ceramic glaze, linen, and wood grain remain clear. This is one real fixture, not a promised ratio for every image.

### Highlights

- PNG quantization: uses the same libimagequant 2.17.0 engine as pngquant to turn truecolor PNGs into smaller palette PNGs, usually cutting file size significantly.
- Native performance: the core runs as native C/C++ code through the NDK, so it is fast and keeps memory usage in check.
- Every architecture: single-ABI builds for arm64-v8a, armeabi-v7a, x86, and x86_64, plus one universal build that contains all four.
- No UI, no upkeep: the plugin adds no launcher entry; just install and enable it, and AutoJs6 discovers and invokes it on demand.
- Open and compliant: ships with GPLv3, the upstream licenses, the corresponding source offer, and reproducible build materials.
- Hardened: the JNI bridge strictly validates input sizes, stride, return values, and native errors, so malformed input cannot take down the host process.

### How it works

AutoJs6 (the host) finds this plugin through its discovery mechanism and reads the PluginInfo it reports (contract version, engine, supported architectures, and so on). Before every quantization request the host rechecks that the plugin is installed, enabled, and version-compatible, and only then loads the native library into the host process to perform the compression. The host always keeps the Java bridge, and only a payload that passes the compatibility and trust checks is loaded. Note: if the native library was already loaded into memory and is later updated, restart AutoJs6 for the change to take effect.

### Install and use

1. Download an APK from the Releases page. If you are unsure of your device architecture, pick the universal build; for a smaller download, choose the single-ABI build for your device (arm64-v8a fits the vast majority of modern phones).
2. Install the APK on your device. The system may ask you to allow installing apps from unknown sources.
3. Open AutoJs6, go to the plugin center, find Image Quantization, and enable it.
4. Call PNG quantization from your script the way the AutoJs6 documentation describes. The plugin has no standalone UI; the host schedules everything.
5. If you upgrade the plugin while AutoJs6 is already running, restart AutoJs6 so the new native library takes effect.

### FAQ

**What does this plugin actually do?**

It gives AutoJs6 PNG quantization (lossy compression): it converts truecolor PNGs into palette PNGs and shrinks them noticeably while staying visually near-lossless, similar to the command-line tool pngquant.

**Why is there no interface after installing?**

That is by design. This plugin is a pure runtime component with no standalone UI; once installed and enabled in the plugin center, AutoJs6 calls it automatically when a script needs it.

**Which APK should I download?**

When in doubt, pick universal (it contains all four architectures). For a smaller download, choose the single-ABI build for your device; most modern phones are arm64-v8a.

**The update did not take effect. What do I do?**

If the native library was already loaded into memory by AutoJs6 before the update, restart AutoJs6 and try again.

**Which AutoJs6 version do I need?**

You need an AutoJs6 whose host version code is at least 5239. The host will not load this plugin on older versions.

**What permissions does it request, and is it safe?**

The plugin has no standalone UI and only provides the native quantization capability; the host loads it only after compatibility and trust checks pass. Install it only from a trusted source (the official Releases).

### Technical details

The details below are for advanced users and integrators; regular use does not require them. The plugin publishes PluginInfo through ImageQuantPluginInfoService via IPluginInfoProvider, and the host discovers and loads it according to this contract:

```text
applicationId=io.github.supermonster003.autojs6.plugin.imagequant
pluginId=imagequant
engine=imagequant
variant=2.17.0
contractVersion=1
optionsApiVersion=1
requiredHostVersionCode=5239
nativeLibrary=libpngquant_bridge.so
androidNdk=28.2.13676358
stl=c++_static
runtimeProbe=libimagequant=2.17.0;libpng=1.6.49;nativeAbi=1;stl=c++_static
discovery=org.autojs.plugin.INFO|org.autojs.plugin.IMAGE_QUANT
category=imagequant-runtime
```

The host retains the Java bridge and loads the native payload into its process only after compatibility and trust checks pass.

**Supported ABIs (device architectures)**

```text
arm64-v8a
armeabi-v7a
x86
x86_64
```

Single-ABI APKs report one ABI; the universal APK reports all four. When APK Builder must produce multiple architectures, install the universal build.

**Runtime behavior**

The plugin has no standalone interface. The host discovers it on demand and rechecks installation, enablement, and version state for every quantization request. Restart AutoJs6 after replacing an already loaded native payload.

### Build and verification

Build both variants, run JVM tests, and enforce the APK, ELF, JNI, metadata, and license gates:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

Publishable release verification additionally requires the Git-ignored `sign.properties` file:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

### Roadmap

v1.0.1 already delivers a stable native PNG quantization runtime. The link below lists optional future directions (script API, tunable parameters, performance, testing, and more); the checkbox state reflects real progress, and unchecked items are not implied to be in the current release. See the full list:

- [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/ROADMAP.md)

### Release history

#### v1.0.2

###### 2026/09/13

* `Fix` Version dates use a consistent English format
* `Improvement` Validate release APK versions, signing and the complete variant set before creating download artifacts

#### v1.0.1

###### 2026/09/13

* `Improvement` Organize feature highlights, installation steps, and common questions, and align localized in-app usage instructions
* `Improvement` Build verification of 16 KB page alignment for 64-bit native libraries, including manifest contract checks and JSON reports

#### v1.0.0

###### 2026/08/31

* `Feature` Adds resource-safe `OPTIONS_API_VERSION=4`: configurable 16000000-pixel and 256 MiB default additional-working-memory budgets fail with typed details before OOM, results report accounted peak memory, and explicit or host script-stop cancellation interrupts active native work
* `Feature` Adds color-correct `OPTIONS_API_VERSION=3` input and output: common, hardware, and wide-gamut Bitmaps are normalized to sRGB; `preserveAlpha` controls tRNS or opaque output; and the new FileDescriptor entry streams PNG bytes without building a complete encoded byte array
* `Feature` First release: brings PNG quantization (lossy compression) to AutoJs6, bundling the same engine as pngquant, libimagequant 2.17.0, together with libpng 1.6.49, and discovered automatically by the host through contract version 1
* `Feature` Ships single-ABI builds for arm64-v8a, armeabi-v7a, x86, and x86_64, plus one universal build with all four architectures; when unsure of your device, just install the universal build (each single-ABI build carries the matching libpngquant_bridge.so, and the universal build bundles one self-contained c++_static library per ABI)
* `Feature` Includes localized documentation in every supported language, along with GPLv3 and upstream licenses, the corresponding source offer, and reproducible build materials
* `Fix` Hardened the JNI bridge: handles stride-aware image rows correctly, strictly checks native return values and sizes, confines libpng longjmp to a pure C boundary, and converts low-level errors into Java exceptions so malformed input cannot cause a crash
* `Improvement` Adds four-ABI JNI regression coverage, stable palette and pixel goldens, deterministic malformed-layout fuzzing, and clean-rebuild runtime ELF fingerprint verification against `BUILD-SOURCE.md`
* `Improvement` Adds a runnable PNG-to-PNG AutoJs6 example, bilingual parameter and install/troubleshooting guides, and a fingerprint-gated real output comparison with a 70.03% sample reduction verified across four ABIs
* `Improvement` Added a full set of JVM and APK gates that verify contract metadata, ABI inventory, ELF architecture, NDK provenance, JNI exports, static dependencies, and license assets at packaging time, keeping every release compliant and trustworthy
* `Improvement` Release APK filenames now include the version, ABI variant, and a CRC32 digest for quick verification when distributing

##### For more release history

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/app/src/main/assets/doc/CHANGELOG-en.md)

### License

The bridge and libimagequant distribution are provided under GPLv3 or later. libpng retains its upstream license. The statically linked LLVM C++ runtime is covered by Apache License 2.0 with LLVM Exceptions.

Every APK contains `GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md`, and `BUILD-SOURCE.md` under `assets/licenses/imagequant/`. The complete corresponding native source is under `app/src/main/cpp/`.

### Resource layout

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` contains localized plugin descriptions; `plugin_instruction.md` contains usage instructions displayed by the host. README and CHANGELOG files are generated from JSON sources by `.python/generate_markdown.py`, with complete CHANGELOG output written to `app/src/main/assets/doc/`.

### Links

- [AutoJs6](https://docs.autojs6.com/)
- [libimagequant 2.17.0](https://github.com/ImageOptim/libimagequant/tree/2.17.0)
- [libpng 1.6.49](https://github.com/pnggroup/libpng/tree/v1.6.49)


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
