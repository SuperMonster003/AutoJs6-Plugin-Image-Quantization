******

### Release history

******

# v1.1.1

###### 2026/12/03

* `Improvement` Rewrote the instructions shown in Plugin Center in four parts: getting started, using it in scripts, requirements and FAQ
* `Improvement` Updated the links to autojs6.com to their GitHub addresses (the domain expires in March 2027)

# v1.1.0

###### 2026/10/16

* `Feature` Plugin tool imagequant_quantize, letting MCP, Agent and the script API plugins.tools quantize an image or the screen into a palette PNG: the options are those of images.quantize (quality / minQuality / maxQuality, maxColors, speed, ditheringLevel, posterizeBits, preserveAlpha), AutoJs6 writes the PNG into the working directory, and the result reports its size, the quality reached and the quantization error; quantization runs in the plugin's own process and refuses images above 16 megapixels or 256 MiB of working memory (requires AutoJs6 6.8.0 or later)
* `Dependency` Add the AutoJs6 plugin tool contract AAR (contract version 1, built from a pinned AutoJs6 source revision, with its length and SHA-256 verified)

# v1.0.4

###### 2026/10/05

* `Improvement` Plugin Center icons use the sizes, positions, light and dark artwork, and circular backgrounds adjusted in Icon Studio, retaining reproducible sources and parameters
* `Improvement` Android App info icons share Icon Studio artwork and light/dark backgrounds while preserving transparent Plugin Center artwork and existing launcher choices

# v1.0.3

###### 2026/09/19

* `Fix` SDK XML v4 parsing warnings with AGP 9.1 and APK native alignment checks incorrectly triggered by JVM unit-test assembly tasks, using shared build plugins 1.8.3
* `Improvement` Raise compileSdk and targetSdk to 37 (Android 17); the plugin's behavior does not depend on the new target

# v1.0.2

###### 2026/09/13

* `Fix` Version dates use a consistent English format
* `Improvement` Validate release APK versions, signing and the complete variant set before creating download artifacts

# v1.0.1

###### 2026/09/13

* `Improvement` Organize feature highlights, installation steps, and common questions, and align localized in-app usage instructions
* `Improvement` Build verification of 16 KB page alignment for 64-bit native libraries, including manifest contract checks and JSON reports

# v1.0.0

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
