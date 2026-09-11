import com.android.build.api.variant.FilterConfiguration
import org.gradle.api.GradleException
import org.gradle.api.provider.Property
import java.io.File
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Properties
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory

plugins {
    id("org.autojs.build.utils")
    id("org.autojs.build.versions")
    id("org.autojs.build.signs")
    id("org.autojs.build.jvm-convention")
    id("com.android.application")
    id("io.github.supermonster003.autojs6-native-alignment")
}

val globalApplicationId = "io.github.supermonster003.autojs6.plugin.imagequant"
val imageQuantContractVersion = 1
val libimagequantVersion = "2.17.0"
val libpngVersion = "1.6.49"
val imageQuantNativeLibrary = "pngquant_bridge"
val imageQuantNativeNdkVersion = "28.2.13676358"
val imageQuantNativeNdkReleasePattern = Regex("r28c")
val imageQuantNativeStl = "c++_static"
val imageQuantNativeAbiVersion = 1
val imageQuantOptionsApiVersion = 4
val imageQuantNativeApiLevel = 24
val requiredHostVersionCode = 5239L
val supportedAbis = listOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
val imageQuantApiAarSha256 = "4d3994faa5e04653ccdb6b3ff1c0180aeb772087c408b775e422a80afcde7175"
val imageQuantLicenseAssets = file("$projectDir/src/main/assets/licenses/imagequant")
val requiredImageQuantLicenseAssetNames = setOf(
    "BUILD-SOURCE.md",
    "GPL-3.0.txt",
    "SOURCE-OFFER.md",
    "android-ndk-r28c-llvm-NOTICE",
    "libimagequant-COPYRIGHT",
    "libpng-LICENSE",
)
val immutableLicenseAssetSha256 = mapOf(
    "GPL-3.0.txt" to "e1eb7b5b8c2897a86f87e5a54300d5761ffb2304d1c106cdbf5f73ecd9386735",
    "android-ndk-r28c-llvm-NOTICE" to "f96f763beb66a7ba7a667647fc64c0226ace875e590c831fdd9579ec1c1d91e1",
    "libimagequant-COPYRIGHT" to "e1eb7b5b8c2897a86f87e5a54300d5761ffb2304d1c106cdbf5f73ecd9386735",
    "libpng-LICENSE" to "8d0a6513b85553bf05ed1cd388d514abd7477f22563a9ea593298747786b5555",
)
val expectedNeededLibraries = setOf(
    "libc.so",
    "libdl.so",
    "libjnigraphics.so",
    "liblog.so",
    "libm.so",
    "libz.so",
)
val requiredJniSymbols = setOf(
    "Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeProbe",
    "Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantize",
    "Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantizeWithOptions",
    "Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantizeWithResult",
    "Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantizeWithColorOptions",
    "Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantizeToFileDescriptor",
    "Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantizeWithResourceControls",
    "Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeQuantizeToFileDescriptorWithResourceControls",
    "Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeRuntimeAbi",
    "Java_org_autojs_autojs_runtime_api_PngQuantBridge_nativeValidateBitmapLayoutForDiagnostics",
)

fun ByteArray.sha256Hex(): String = MessageDigest.getInstance("SHA-256")
    .digest(this)
    .joinToString("") { "%02x".format(it.toInt() and 0xff) }

data class PngDocumentationInfo(
    val width: Int,
    val height: Int,
    val bitDepth: Int,
    val colorType: Int,
    val paletteEntries: Int?,
)

fun ByteArray.readPngUnsignedInt(offset: Int): Long {
    if (offset < 0 || offset + 4 > size) {
        throw GradleException("Truncated PNG integer at offset $offset")
    }
    return ((this[offset].toLong() and 0xffL) shl 24) or
        ((this[offset + 1].toLong() and 0xffL) shl 16) or
        ((this[offset + 2].toLong() and 0xffL) shl 8) or
        (this[offset + 3].toLong() and 0xffL)
}

fun ByteArray.readPngDocumentationInfo(label: String): PngDocumentationInfo {
    val signature = byteArrayOf(
        0x89.toByte(), 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a,
    )
    if (size < 33 || !copyOfRange(0, signature.size).contentEquals(signature)) {
        throw GradleException("$label is not a complete PNG")
    }
    var offset = signature.size
    var width: Int? = null
    var height: Int? = null
    var bitDepth: Int? = null
    var colorType: Int? = null
    var paletteEntries: Int? = null
    var sawEnd = false
    while (offset + 12 <= size) {
        val length = readPngUnsignedInt(offset)
        val chunkEnd = offset.toLong() + 12L + length
        if (length > Int.MAX_VALUE || chunkEnd > size.toLong()) {
            throw GradleException("$label contains a truncated PNG chunk at offset $offset")
        }
        val chunkLength = length.toInt()
        val type = String(this, offset + 4, 4, StandardCharsets.US_ASCII)
        val dataOffset = offset + 8
        when (type) {
            "IHDR" -> {
                if (offset != signature.size || chunkLength != 13) {
                    throw GradleException("$label has an invalid IHDR chunk")
                }
                width = readPngUnsignedInt(dataOffset).toInt()
                height = readPngUnsignedInt(dataOffset + 4).toInt()
                bitDepth = this[dataOffset + 8].toInt() and 0xff
                colorType = this[dataOffset + 9].toInt() and 0xff
            }
            "PLTE" -> {
                if (chunkLength == 0 || chunkLength % 3 != 0) {
                    throw GradleException("$label has an invalid PLTE chunk")
                }
                paletteEntries = chunkLength / 3
            }
            "IEND" -> {
                if (chunkLength != 0) throw GradleException("$label has an invalid IEND chunk")
                sawEnd = true
            }
        }
        offset = chunkEnd.toInt()
        if (sawEnd) break
    }
    if (!sawEnd || width == null || height == null || bitDepth == null || colorType == null) {
        throw GradleException("$label is missing required PNG chunks")
    }
    return PngDocumentationInfo(width, height, bitDepth, colorType, paletteEntries)
}

fun verifyElfHeader(payload: ByteArray, abi: String) {
    if (payload.size < 20 || !payload.copyOfRange(0, 4).contentEquals(byteArrayOf(0x7f, 0x45, 0x4c, 0x46))) {
        throw GradleException("Image Quantization payload for $abi is not an ELF file")
    }
    val (expectedMachine, expectedClass) = mapOf(
        "arm64-v8a" to (183 to 2),
        "armeabi-v7a" to (40 to 1),
        "x86" to (3 to 1),
        "x86_64" to (62 to 2),
    ).getValue(abi)
    val actualClass = payload[4].toInt() and 0xff
    val actualMachine = when (payload[5].toInt() and 0xff) {
        1 -> (payload[18].toInt() and 0xff) or ((payload[19].toInt() and 0xff) shl 8)
        2 -> ((payload[18].toInt() and 0xff) shl 8) or (payload[19].toInt() and 0xff)
        else -> throw GradleException("Image Quantization payload for $abi has unsupported byte order")
    }
    if (actualMachine != expectedMachine || actualClass != expectedClass) {
        throw GradleException(
            "Image Quantization ELF architecture mismatch for $abi: " +
                "machine=$actualMachine class=$actualClass",
        )
    }
}

data class AndroidNativeIdent(val apiLevel: Int, val ndkRelease: String)

fun ByteArray.readElfUnsigned(offset: Int, size: Int, littleEndian: Boolean): Long {
    if (offset < 0 || size !in 1..8 || offset + size > this.size) {
        throw GradleException("Invalid ELF field at offset $offset with size $size")
    }
    var value = 0L
    for (index in 0 until size) {
        val sourceIndex = if (littleEndian) offset + index else offset + size - index - 1
        value = value or ((this[sourceIndex].toLong() and 0xffL) shl (index * 8))
    }
    return value
}

fun alignElfNote(value: Int): Int = (value + 3) and -4

fun ByteArray.readAndroidNativeIdent(): AndroidNativeIdent {
    if (size < 64 || !copyOfRange(0, 4).contentEquals(byteArrayOf(0x7f, 0x45, 0x4c, 0x46))) {
        throw GradleException("Image Quantization payload is not a complete ELF file")
    }
    val elfClass = this[4].toInt() and 0xff
    val littleEndian = when (this[5].toInt() and 0xff) {
        1 -> true
        2 -> false
        else -> throw GradleException("Image Quantization ELF has unsupported byte order")
    }
    val sectionOffset = when (elfClass) {
        1 -> readElfUnsigned(32, 4, littleEndian)
        2 -> readElfUnsigned(40, 8, littleEndian)
        else -> throw GradleException("Image Quantization ELF has unsupported class: $elfClass")
    }.toInt()
    val sectionEntrySize = when (elfClass) {
        1 -> readElfUnsigned(46, 2, littleEndian)
        else -> readElfUnsigned(58, 2, littleEndian)
    }.toInt()
    val sectionCount = when (elfClass) {
        1 -> readElfUnsigned(48, 2, littleEndian)
        else -> readElfUnsigned(60, 2, littleEndian)
    }.toInt()
    val stringTableIndex = when (elfClass) {
        1 -> readElfUnsigned(50, 2, littleEndian)
        else -> readElfUnsigned(62, 2, littleEndian)
    }.toInt()
    if (sectionEntrySize <= 0 || sectionCount <= 0 || stringTableIndex !in 0 until sectionCount) {
        throw GradleException("Image Quantization ELF section table is invalid")
    }

    fun sectionField(index: Int, offset32: Int, offset64: Int, size32: Int, size64: Int): Long {
        val header = sectionOffset + index * sectionEntrySize
        return if (elfClass == 1) {
            readElfUnsigned(header + offset32, size32, littleEndian)
        } else {
            readElfUnsigned(header + offset64, size64, littleEndian)
        }
    }

    val stringTableOffset = sectionField(stringTableIndex, 16, 24, 4, 8).toInt()
    val stringTableSize = sectionField(stringTableIndex, 20, 32, 4, 8).toInt()
    if (stringTableOffset < 0 || stringTableSize <= 0 || stringTableOffset + stringTableSize > size) {
        throw GradleException("Image Quantization ELF section name table is invalid")
    }
    fun sectionName(index: Int): String {
        val nameOffset = sectionField(index, 0, 0, 4, 4).toInt()
        if (nameOffset !in 0 until stringTableSize) return ""
        val start = stringTableOffset + nameOffset
        var end = start
        while (end < stringTableOffset + stringTableSize && this[end] != 0.toByte()) end++
        return copyOfRange(start, end).toString(Charsets.US_ASCII)
    }

    val androidIdentIndex = (0 until sectionCount).firstOrNull { sectionName(it) == ".note.android.ident" }
        ?: throw GradleException("Image Quantization ELF has no .note.android.ident section")
    val noteOffset = sectionField(androidIdentIndex, 16, 24, 4, 8).toInt()
    val noteSize = sectionField(androidIdentIndex, 20, 32, 4, 8).toInt()
    if (noteOffset < 0 || noteSize < 12 || noteOffset + noteSize > size) {
        throw GradleException("Image Quantization ELF Android ident section is invalid")
    }
    val nameSize = readElfUnsigned(noteOffset, 4, littleEndian).toInt()
    val descriptionSize = readElfUnsigned(noteOffset + 4, 4, littleEndian).toInt()
    val nameOffset = noteOffset + 12
    val descriptionOffset = alignElfNote(nameOffset + nameSize)
    if (nameSize <= 0 || descriptionSize < 68 || descriptionOffset + descriptionSize > noteOffset + noteSize) {
        throw GradleException("Image Quantization ELF Android ident note is invalid")
    }
    val owner = copyOfRange(nameOffset, nameOffset + nameSize)
        .takeWhile { it != 0.toByte() }
        .toByteArray()
        .toString(Charsets.US_ASCII)
    if (owner != "Android") throw GradleException("Unexpected ELF Android ident owner: $owner")
    val apiLevel = readElfUnsigned(descriptionOffset, 4, littleEndian).toInt()
    val ndkRelease = copyOfRange(descriptionOffset + 4, descriptionOffset + 68)
        .takeWhile { it != 0.toByte() }
        .toByteArray()
        .toString(Charsets.US_ASCII)
    return AndroidNativeIdent(apiLevel, ndkRelease)
}

data class ReproducibleElfSection(
    val name: String,
    val type: Long,
    val flags: Long,
    val address: Long,
    val size: Long,
    val alignment: Long,
    val entrySize: Long,
    val payload: ByteArray,
)

fun MessageDigest.updateCanonicalLong(value: Long) {
    for (shift in 56 downTo 0 step 8) update((value ushr shift).toByte())
}

fun MessageDigest.finishHex(): String = digest()
    .joinToString("") { "%02x".format(it.toInt() and 0xff) }

fun ByteArray.reproducibleRuntimeSha256(): String {
    if (size < 64 || !copyOfRange(0, 4).contentEquals(byteArrayOf(0x7f, 0x45, 0x4c, 0x46))) {
        throw GradleException("Image Quantization payload is not a complete ELF file")
    }
    val elfClass = this[4].toInt() and 0xff
    val littleEndian = when (this[5].toInt() and 0xff) {
        1 -> true
        2 -> false
        else -> throw GradleException("Image Quantization ELF has unsupported byte order")
    }
    val sectionOffset = when (elfClass) {
        1 -> readElfUnsigned(32, 4, littleEndian)
        2 -> readElfUnsigned(40, 8, littleEndian)
        else -> throw GradleException("Image Quantization ELF has unsupported class: $elfClass")
    }.toInt()
    val sectionEntrySize = when (elfClass) {
        1 -> readElfUnsigned(46, 2, littleEndian)
        else -> readElfUnsigned(58, 2, littleEndian)
    }.toInt()
    val sectionCount = when (elfClass) {
        1 -> readElfUnsigned(48, 2, littleEndian)
        else -> readElfUnsigned(60, 2, littleEndian)
    }.toInt()
    val stringTableIndex = when (elfClass) {
        1 -> readElfUnsigned(50, 2, littleEndian)
        else -> readElfUnsigned(62, 2, littleEndian)
    }.toInt()
    if (sectionEntrySize <= 0 || sectionCount <= 0 || stringTableIndex !in 0 until sectionCount) {
        throw GradleException("Image Quantization ELF section table is invalid")
    }

    fun sectionField(index: Int, offset32: Int, offset64: Int, size32: Int, size64: Int): Long {
        val header = sectionOffset + index * sectionEntrySize
        return if (elfClass == 1) {
            readElfUnsigned(header + offset32, size32, littleEndian)
        } else {
            readElfUnsigned(header + offset64, size64, littleEndian)
        }
    }

    val stringTableOffset = sectionField(stringTableIndex, 16, 24, 4, 8).toInt()
    val stringTableSize = sectionField(stringTableIndex, 20, 32, 4, 8).toInt()
    if (stringTableOffset < 0 || stringTableSize <= 0 || stringTableOffset + stringTableSize > size) {
        throw GradleException("Image Quantization ELF section name table is invalid")
    }
    fun sectionName(index: Int): String {
        val nameOffset = sectionField(index, 0, 0, 4, 4).toInt()
        if (nameOffset !in 0 until stringTableSize) return ""
        val start = stringTableOffset + nameOffset
        var end = start
        while (end < stringTableOffset + stringTableSize && this[end] != 0.toByte()) end++
        return copyOfRange(start, end).toString(Charsets.US_ASCII)
    }

    val sections = (0 until sectionCount).mapNotNull { index ->
        val flags = sectionField(index, 8, 8, 4, 8)
        if (flags and 0x2L == 0L) return@mapNotNull null
        val name = sectionName(index)
        /* The linker build-id can include non-runtime debug inputs, so it is deliberately excluded. */
        if (name == ".note.gnu.build-id") return@mapNotNull null
        val type = sectionField(index, 4, 4, 4, 4)
        val offset = sectionField(index, 16, 24, 4, 8)
        val sectionSize = sectionField(index, 20, 32, 4, 8)
        val address = sectionField(index, 12, 16, 4, 8)
        val alignment = sectionField(index, 32, 48, 4, 8)
        val entrySize = sectionField(index, 36, 56, 4, 8)
        val payload = if (type == 8L) {
            byteArrayOf() // SHT_NOBITS (.bss) is represented by its declared size.
        } else {
            if (offset < 0 || sectionSize < 0 || offset > Int.MAX_VALUE ||
                sectionSize > Int.MAX_VALUE || offset + sectionSize > size.toLong()
            ) {
                throw GradleException("Image Quantization ELF section $name is invalid")
            }
            copyOfRange(offset.toInt(), (offset + sectionSize).toInt())
        }
        ReproducibleElfSection(name, type, flags, address, sectionSize, alignment, entrySize, payload)
    }.sortedWith(compareBy<ReproducibleElfSection>({ it.address }, { it.name }))
    if (sections.isEmpty()) throw GradleException("Image Quantization ELF has no loadable sections")

    return MessageDigest.getInstance("SHA-256").apply {
        update("imagequant-runtime-elf-v1\n".toByteArray(StandardCharsets.US_ASCII))
        sections.forEach { section ->
            update(section.name.toByteArray(StandardCharsets.US_ASCII))
            update(0.toByte())
            updateCanonicalLong(section.type)
            updateCanonicalLong(section.flags)
            updateCanonicalLong(section.address)
            updateCanonicalLong(section.size)
            updateCanonicalLong(section.alignment)
            updateCanonicalLong(section.entrySize)
            update(section.payload)
        }
    }.finishHex()
}

fun canonicalNativeSourceSha256(sourceRoot: File): String = MessageDigest.getInstance("SHA-256").apply {
    update("imagequant-native-source-v1\n".toByteArray(StandardCharsets.US_ASCII))
    sourceRoot.walkTopDown()
        .filter(File::isFile)
        .sortedBy { it.relativeTo(sourceRoot).invariantSeparatorsPath }
        .forEach { source ->
            val relativePath = source.relativeTo(sourceRoot).invariantSeparatorsPath
            val normalizedText = source.readText(Charsets.UTF_8)
                .replace("\r\n", "\n")
                .replace('\r', '\n')
            update(relativePath.toByteArray(StandardCharsets.UTF_8))
            update(0.toByte())
            update(normalizedText.toByteArray(StandardCharsets.UTF_8))
            update(0.toByte())
        }
}.finishHex()

data class ReproducibleBuildFingerprints(
    val sourceTreeSha256: String,
    val runtimeSha256: Map<String, String>,
)

fun readReproducibleBuildFingerprints(buildSource: File): ReproducibleBuildFingerprints {
    val text = buildSource.readText(Charsets.UTF_8)
    fun fingerprint(key: String): String = Regex("(?m)^${Regex.escape(key)}=([0-9a-f]{64})$")
        .find(text)
        ?.groupValues
        ?.get(1)
        ?: throw GradleException("BUILD-SOURCE.md has no valid $key fingerprint")
    return ReproducibleBuildFingerprints(
        sourceTreeSha256 = fingerprint("source-tree-sha256"),
        runtimeSha256 = supportedAbis.associateWith { abi ->
            fingerprint("runtime.$abi.sha256")
        },
    )
}

fun verifyNativePayload(payload: ByteArray, abi: String) {
    verifyElfHeader(payload, abi)
    val ident = payload.readAndroidNativeIdent()
    if (ident.apiLevel != imageQuantNativeApiLevel ||
        !imageQuantNativeNdkReleasePattern.matches(ident.ndkRelease)
    ) {
        throw GradleException(
            "Image Quantization Android ident mismatch for $abi: " +
                "api=${ident.apiLevel} ndk=${ident.ndkRelease}",
        )
    }

    val strings = payload.toString(Charsets.ISO_8859_1)
    val soNames = Regex("lib[A-Za-z0-9+_.-]+\\.so")
        .findAll(strings)
        .map { it.value }
        .toSet()
    val needed = soNames - "lib$imageQuantNativeLibrary.so"
    if (needed != expectedNeededLibraries) {
        throw GradleException("Unexpected DT_NEEDED inventory for $abi: $needed")
    }
    if ("libc++_shared.so" in strings ||
        soNames.any { it.startsWith("libpng") && it != "lib$imageQuantNativeLibrary.so" }
    ) {
        throw GradleException("Image Quantization $abi must use static STL and static libpng")
    }
    for (symbol in requiredJniSymbols) {
        if (symbol !in strings) throw GradleException("Image Quantization $abi is missing JNI symbol $symbol")
    }
    if ("Java_org_autojs_autojs_runtime_api_PngQuantBridge_quantize" in strings) {
        throw GradleException("Image Quantization $abi still exports the obsolete quantize JNI entry")
    }
    val expectedProbe = "libimagequant=2.17.0;libpng=1.6.49;nativeAbi=1;stl=c++_static"
    if (expectedProbe !in strings) {
        throw GradleException("Image Quantization $abi is missing the contract runtime probe")
    }
}

fun verifyImageQuantSourceAndLicenses() {
    val files = imageQuantLicenseAssets.listFiles()?.filter(File::isFile).orEmpty()
    val names = files.map(File::getName).toSet()
    if (names != requiredImageQuantLicenseAssetNames) {
        throw GradleException("Unexpected Image Quantization license inventory: $names")
    }
    files.firstOrNull { it.length() <= 0L }?.let {
        throw GradleException("Image Quantization license asset is empty: ${it.name}")
    }
    val filesByName = files.associateBy(File::getName)
    for ((name, expectedHash) in immutableLicenseAssetSha256) {
        val actualHash = filesByName.getValue(name).readBytes().sha256Hex()
        if (actualHash != expectedHash) {
            throw GradleException("Image Quantization license asset fingerprint mismatch for $name: $actualHash")
        }
    }
    val vendoredLicenseSources = mapOf(
        "libimagequant-COPYRIGHT" to file("src/main/cpp/external/libimagequant/COPYRIGHT"),
        "libpng-LICENSE" to file("src/main/cpp/external/libpng/LICENSE"),
    )
    for ((name, source) in vendoredLicenseSources) {
        if (filesByName.getValue(name).readBytes().sha256Hex() != source.readBytes().sha256Hex()) {
            throw GradleException("Packaged $name differs from its vendored upstream source")
        }
    }
    val gpl = file("$imageQuantLicenseAssets/GPL-3.0.txt").readText()
    if ("GNU GENERAL PUBLIC LICENSE" !in gpl || "Version 3, 29 June 2007" !in gpl) {
        throw GradleException("GPL-3.0.txt does not contain the complete GPLv3 notice")
    }
    val llvmNotice = file("$imageQuantLicenseAssets/android-ndk-r28c-llvm-NOTICE").readText()
    if ("The LLVM Project is under the Apache License v2.0 with LLVM Exceptions" !in llvmNotice ||
        "LLVM Exceptions to the Apache 2.0 License" !in llvmNotice
    ) {
        throw GradleException("Android NDK LLVM NOTICE does not contain the expected license and exception")
    }
    val requiredSources = listOf(
        "src/main/cpp/CMakeLists.txt",
        "src/main/cpp/PngMemoryEncoder.c",
        "src/main/cpp/PngMemoryEncoder.h",
        "src/main/cpp/PngQuantBridge.cpp",
        "src/main/cpp/PngQuantOptions.h",
        "src/main/cpp/external/libimagequant/libimagequant.c",
        "src/main/cpp/external/libpng/png.c",
    )
    val missingSources = requiredSources.filterNot { file(it).isFile }
    if (missingSources.isNotEmpty()) {
        throw GradleException("Image Quantization corresponding source is incomplete: $missingSources")
    }
    val bridge = file("src/main/cpp/PngQuantBridge.cpp").readText()
    if ("liq_image_create_rgba_rows" !in bridge ||
        "liq_set_dithering_level" !in bridge ||
        "liq_set_min_posterization" !in bridge ||
        "liq_get_quantization_quality" !in bridge ||
        "liq_get_quantization_error" !in bridge ||
        "liq_get_remapping_quality" !in bridge ||
        "liq_get_remapping_error" !in bridge ||
        "getPixels" !in bridge ||
        "nativeProbe" !in bridge ||
        "nativeQuantize" !in bridge ||
        "nativeQuantizeWithOptions" !in bridge ||
        "nativeQuantizeWithResult" !in bridge ||
        "nativeQuantizeWithColorOptions" !in bridge ||
        "nativeQuantizeToFileDescriptor" !in bridge ||
        "nativeQuantizeWithResourceControls" !in bridge ||
        "nativeQuantizeToFileDescriptorWithResourceControls" !in bridge ||
        "liq_attr_set_progress_callback" !in bridge ||
        "ResourceBudget" !in bridge
    ) {
        throw GradleException("Image Quantization JNI source does not implement the contract safely")
    }
    val encoder = file("src/main/cpp/PngMemoryEncoder.c").readText()
    if ("png_set_sRGB" !in encoder ||
        "pngquant_encode_indexed_png_to_fd" !in encoder ||
        "pngquant_is_cancelled" !in encoder
    ) {
        throw GradleException("Image Quantization PNG encoder does not implement the sRGB/FD/resource contract")
    }
}

fun collectApkFiles(directory: File, destination: MutableList<File>) {
    directory.listFiles()?.forEach { child ->
        when {
            child.isDirectory -> collectApkFiles(child, destination)
            child.isFile && child.extension == "apk" -> destination += child
        }
    }
}

fun findApkAnalyzer(sdkDirectory: File): File {
    val executableName = if (System.getProperty("os.name").startsWith("Windows")) {
        "apkanalyzer.bat"
    } else {
        "apkanalyzer"
    }
    val commandLineTools = File(sdkDirectory, "cmdline-tools")
    val candidates = commandLineTools.listFiles()
        .orEmpty()
        .filter(File::isDirectory)
        .sortedWith(compareByDescending<File> { it.name == "latest" }.thenByDescending { it.name })
        .map { File(it, "bin/$executableName") } + File(sdkDirectory, "tools/bin/$executableName")
    return candidates.firstOrNull(File::isFile)
        ?: throw GradleException("Android SDK apkanalyzer is required to verify Image Quantization metadata")
}

fun dumpApkManifest(apk: File, sdkDirectory: File): String {
    val analyzer = findApkAnalyzer(sdkDirectory)
    val command = if (System.getProperty("os.name").startsWith("Windows")) {
        listOf("cmd.exe", "/d", "/c", analyzer.absolutePath, "manifest", "print", apk.absolutePath)
    } else {
        listOf(analyzer.absolutePath, "manifest", "print", apk.absolutePath)
    }
    val process = ProcessBuilder(command).redirectErrorStream(true).start()
    val output = process.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    if (process.waitFor() != 0) throw GradleException("Unable to inspect ${apk.name} manifest:\n$output")
    val start = output.indexOf("<manifest")
    val end = output.indexOf("</manifest>", start)
    if (start < 0 || end < 0) throw GradleException("apkanalyzer returned no complete manifest for ${apk.name}")
    return output.substring(start, end + "</manifest>".length)
}

fun directMetaData(element: org.w3c.dom.Element): Map<String, String> {
    val androidNamespace = "http://schemas.android.com/apk/res/android"
    val result = linkedMapOf<String, String>()
    val children = element.childNodes
    for (index in 0 until children.length) {
        val child = children.item(index) as? org.w3c.dom.Element ?: continue
        if (child.tagName == "meta-data") {
            result[child.getAttributeNS(androidNamespace, "name")] =
                child.getAttributeNS(androidNamespace, "value")
        }
    }
    return result
}

fun verifyManifestMetadata(apk: File, sdkDirectory: File) {
    val androidNamespace = "http://schemas.android.com/apk/res/android"
    val document = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        .newDocumentBuilder()
        .parse(dumpApkManifest(apk, sdkDirectory).byteInputStream(Charsets.UTF_8))
    val application = document.getElementsByTagName("application").item(0) as? org.w3c.dom.Element
        ?: throw GradleException("${apk.name} has no application manifest element")
    val service = (0 until application.childNodes.length)
        .mapNotNull { application.childNodes.item(it) as? org.w3c.dom.Element }
        .firstOrNull {
            it.tagName == "service" &&
                it.getAttributeNS(androidNamespace, "name").endsWith(".ImageQuantPluginInfoService")
        } ?: throw GradleException("${apk.name} has no Image Quantization info service")
    if (service.getAttributeNS(androidNamespace, "permission") != "org.autojs.permission.PLUGIN" ||
        service.getAttributeNS(androidNamespace, "exported") != "true"
    ) {
        throw GradleException("${apk.name} exposes the plugin service without the expected protection")
    }
    val expected = mapOf(
        "org.autojs.plugin.imagequant.CONTRACT_VERSION" to imageQuantContractVersion.toString(),
        "org.autojs.plugin.imagequant.LIBIMAGEQUANT_VERSION" to libimagequantVersion,
        "org.autojs.plugin.imagequant.LIBPNG_VERSION" to libpngVersion,
        "org.autojs.plugin.imagequant.NATIVE_LIBRARY" to imageQuantNativeLibrary,
        "org.autojs.plugin.imagequant.NATIVE_NDK_VERSION" to imageQuantNativeNdkVersion,
        "org.autojs.plugin.imagequant.NATIVE_STL" to imageQuantNativeStl,
        "org.autojs.plugin.imagequant.NATIVE_ABI_VERSION" to imageQuantNativeAbiVersion.toString(),
        "org.autojs.plugin.imagequant.NATIVE_ABIS" to supportedAbis.joinToString(","),
        "org.autojs.plugin.imagequant.OPTIONS_API_VERSION" to imageQuantOptionsApiVersion.toString(),
        "requiresHostVersion" to requiredHostVersionCode.toString(),
    )
    for ((scope, metadata) in mapOf(
        "application" to directMetaData(application),
        "service" to directMetaData(service),
    )) {
        for ((name, value) in expected) {
            if (metadata[name] != value) {
                throw GradleException("${apk.name} $scope metadata mismatch for $name: ${metadata[name]}")
            }
        }
    }
    val actions = service.getElementsByTagName("action").let { nodes ->
        (0 until nodes.length).mapNotNull { nodes.item(it) as? org.w3c.dom.Element }
            .map { it.getAttributeNS(androidNamespace, "name") }
            .toSet()
    }
    val categories = service.getElementsByTagName("category").let { nodes ->
        (0 until nodes.length).mapNotNull { nodes.item(it) as? org.w3c.dom.Element }
            .map { it.getAttributeNS(androidNamespace, "name") }
            .toSet()
    }
    if (actions != setOf("org.autojs.plugin.INFO", "org.autojs.plugin.IMAGE_QUANT") ||
        categories != setOf("imagequant-runtime")
    ) {
        throw GradleException("${apk.name} has an unexpected plugin action/category contract")
    }
}

fun verifyImageQuantApk(apk: File): Pair<Set<String>, Map<String, String>> {
    ZipFile(apk).use { zip ->
        val nativeEntries = mutableSetOf<String>()
        val packagedLicenseNames = mutableSetOf<String>()
        val entries = zip.entries()
        while (entries.hasMoreElements()) {
            val entry = entries.nextElement()
            if (entry.isDirectory) continue
            if (entry.name.startsWith("lib/") && entry.name.endsWith(".so")) nativeEntries += entry.name
            if (entry.name.startsWith("assets/licenses/imagequant/")) {
                packagedLicenseNames += entry.name.removePrefix("assets/licenses/imagequant/")
            }
        }
        if (packagedLicenseNames != requiredImageQuantLicenseAssetNames) {
            throw GradleException("Unexpected Image Quantization license assets in ${apk.name}: $packagedLicenseNames")
        }
        val actualAbis = supportedAbis.filter { abi ->
            "lib/$abi/lib$imageQuantNativeLibrary.so" in nativeEntries
        }.toSet()
        val expectedNativeEntries = actualAbis.mapTo(mutableSetOf()) { abi ->
            "lib/$abi/lib$imageQuantNativeLibrary.so"
        }
        if (actualAbis.isEmpty() || nativeEntries != expectedNativeEntries) {
            throw GradleException("Unexpected native APK inventory in ${apk.name}: $nativeEntries")
        }
        val hashes = linkedMapOf<String, String>()
        for (abi in actualAbis) {
            val path = "lib/$abi/lib$imageQuantNativeLibrary.so"
            val payload = zip.getInputStream(zip.getEntry(path)).use { it.readBytes() }
            verifyNativePayload(payload, abi)
            hashes[abi] = payload.sha256Hex()
        }
        return actualAbis to hashes
    }
}

fun verifyImageQuantVariantApks(variantName: String, apkDirectory: File, sdkDirectory: File) {
    verifyImageQuantSourceAndLicenses()
    val apiHash = file("$rootDir/libs/imagequant-api.aar").readBytes().sha256Hex()
    if (apiHash != imageQuantApiAarSha256) {
        throw GradleException("Image Quantization API AAR fingerprint mismatch: $apiHash")
    }
    val apkFiles = mutableListOf<File>()
    collectApkFiles(apkDirectory, apkFiles)
    apkFiles.sortBy(File::getName)
    val inventories = mutableListOf<Set<String>>()
    val nativeHashes = mutableMapOf<String, String>()
    for (apk in apkFiles) {
        verifyManifestMetadata(apk, sdkDirectory)
        val (abis, hashes) = verifyImageQuantApk(apk)
        inventories += abis
        for ((abi, hash) in hashes) {
            val previous = nativeHashes.putIfAbsent(abi, hash)
            if (previous != null && previous != hash) {
                throw GradleException("Image Quantization $abi payload differs across $variantName APKs")
            }
        }
    }
    val expectedInventories = supportedAbis.mapTo(mutableSetOf()) { setOf(it) }.apply {
        add(supportedAbis.toSet())
    }
    if (apkFiles.size != supportedAbis.size + 1 || inventories.toSet() != expectedInventories) {
        val inventory = apkFiles.indices.joinToString { "${apkFiles[it].name}=${inventories[it]}" }
        throw GradleException("Unexpected Image Quantization APK inventory: $inventory")
    }
    println(
        "Verified Image Quantization $variantName APKs: " +
            apkFiles.indices.joinToString { "${apkFiles[it].name}=${inventories[it]}" },
    )
}

fun verifyReproducibleImageQuantBuild(apkDirectory: File, reportFile: File) {
    val expected = readReproducibleBuildFingerprints(
        file("$imageQuantLicenseAssets/BUILD-SOURCE.md"),
    )
    val sourceFingerprint = canonicalNativeSourceSha256(file("src/main/cpp"))
    val apkFiles = mutableListOf<File>()
    collectApkFiles(apkDirectory, apkFiles)
    val universalApk = apkFiles.singleOrNull { it.nameWithoutExtension.endsWith("-universal") }
        ?: throw GradleException("Unable to find exactly one universal release APK in $apkDirectory")
    val runtimeFingerprints = ZipFile(universalApk).use { zip ->
        supportedAbis.associateWith { abi ->
            val path = "lib/$abi/lib$imageQuantNativeLibrary.so"
            val entry = zip.getEntry(path)
                ?: throw GradleException("Universal release APK has no $path")
            zip.getInputStream(entry).use { it.readBytes() }.reproducibleRuntimeSha256()
        }
    }
    val report = buildString {
        appendLine("format=imagequant-reproducible-build-v1")
        appendLine("source-tree-sha256=$sourceFingerprint")
        supportedAbis.forEach { abi ->
            appendLine("runtime.$abi.sha256=${runtimeFingerprints.getValue(abi)}")
        }
    }
    reportFile.parentFile.mkdirs()
    reportFile.writeText(report, Charsets.UTF_8)

    val mismatches = buildList {
        if (sourceFingerprint != expected.sourceTreeSha256) {
            add("source tree expected=${expected.sourceTreeSha256} actual=$sourceFingerprint")
        }
        supportedAbis.forEach { abi ->
            val actual = runtimeFingerprints.getValue(abi)
            val expectedHash = expected.runtimeSha256.getValue(abi)
            if (actual != expectedHash) add("$abi expected=$expectedHash actual=$actual")
        }
    }
    if (mismatches.isNotEmpty()) {
        throw GradleException(
            "Image Quantization reproducible build fingerprint mismatch:\n" +
                mismatches.joinToString("\n") +
                "\nActual manifest: $reportFile",
        )
    }
    println("Verified reproducible Image Quantization runtime fingerprints: $runtimeFingerprints")
}

var isSignsValid = false

android {
    namespace = globalApplicationId
    compileSdk = versions.sdkVersionCompile
    ndkVersion = imageQuantNativeNdkVersion

    defaultConfig {
        applicationId = globalApplicationId
        minSdk = versions.sdkVersionMin
        targetSdk = versions.sdkVersionTarget
        versionCode = versions.appVersionCode
        versionName = versions.appVersionName

        buildConfigField("String", "VERSION_DATE", "\"${utils.getDateString("MMM d, yyyy", "GMT+08:00")}\"")
        buildConfigField("String", "IMAGE_QUANT_NATIVE_NDK_VERSION", "\"$imageQuantNativeNdkVersion\"")
        buildConfigField("int", "IMAGE_QUANT_OPTIONS_API_VERSION", imageQuantOptionsApiVersion.toString())

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        manifestPlaceholders["imageQuantContractVersion"] = imageQuantContractVersion
        manifestPlaceholders["libimagequantVersion"] = libimagequantVersion
        manifestPlaceholders["libpngVersion"] = libpngVersion
        manifestPlaceholders["imageQuantNativeLibrary"] = imageQuantNativeLibrary
        manifestPlaceholders["imageQuantNativeNdkVersion"] = imageQuantNativeNdkVersion
        manifestPlaceholders["imageQuantNativeStl"] = imageQuantNativeStl
        manifestPlaceholders["imageQuantNativeAbiVersion"] = imageQuantNativeAbiVersion
        manifestPlaceholders["imageQuantNativeAbis"] = supportedAbis.joinToString(",")
        manifestPlaceholders["imageQuantOptionsApiVersion"] = imageQuantOptionsApiVersion
        manifestPlaceholders["imageQuantRequiredHostVersion"] = requiredHostVersionCode

        ndk { abiFilters += supportedAbis }
        externalNativeBuild {
            cmake {
                arguments += "-DANDROID_STL=$imageQuantNativeStl"
                cppFlags += "-std=c++17"
            }
        }
    }

    signingConfigs {
        val props = Properties().also { properties ->
            File("${project.rootDir}/sign.properties").takeIf(File::exists)?.let { signFile ->
                signFile.inputStream().use(properties::load)
                isSignsValid = properties.isNotEmpty()
            }
        }
        if (isSignsValid) {
            create("release") {
                storeFile = props["storeFile"]?.let { file(it as String) }
                keyPassword = props["keyPassword"] as String
                keyAlias = props["keyAlias"] as String
                storePassword = props["storePassword"] as String
            }
        }
    }

    buildTypes {
        val releaseSigningConfig = takeIf { isSignsValid }?.let { signingConfigs.getByName("release") }
        debug {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            releaseSigningConfig?.let { signingConfig = it }
        }
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            releaseSigningConfig?.let { signingConfig = it }
        }
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    splits {
        abi {
            isEnable = true
            reset()
            include(*supportedAbis.toTypedArray())
            isUniversalApk = true
        }
    }

    buildFeatures { buildConfig = true }

    packaging {
        jniLibs {
            useLegacyPackaging = true
            keepDebugSymbols += "**/libpngquant_bridge.so"
        }
    }

    sourceSets {
        getByName("androidTest").assets.directories.add(rootProject.file("docs/assets").absolutePath)
    }
}

androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            val architecture = output.filters.find {
                it.filterType == FilterConfiguration.FilterType.ABI
            }?.identifier ?: "universal"
            val outputFileNameProperty = output.javaClass.methods.firstOrNull {
                it.name == "getOutputFileName" && it.parameterTypes.isEmpty()
            }?.invoke(output) as? Property<*>
            @Suppress("UNCHECKED_CAST")
            (outputFileNameProperty as? Property<String>)?.set(
                output.versionName.map { versionName ->
                    "${rootProject.name}-v$versionName-$architecture.apk".lowercase()
                },
            )
        }
    }
}

dependencies {
    implementation(files("$rootDir/libs/common-plugin-api.aar"))
    implementation(files("$rootDir/libs/imagequant-api.aar"))
    testImplementation(libs.junit)
    androidTestImplementation(libs.test.ext.junit)
    androidTestImplementation(libs.test.runner)
}

tasks {
    withType(JavaCompile::class.java) { options.encoding = "UTF-8" }

    val verifyImageQuantDocumentation = register("verifyImageQuantDocumentation") {
        group = "verification"
        description = "Verifies the runnable example, guides, README comparison, and PNG fixtures"
        val sourceAsset = rootProject.file("docs/assets/market-source.png")
        val quantizedAsset = rootProject.file("docs/assets/market-quantized.png")
        val example = rootProject.file("examples/png-quantization.js")
        val guideFiles = listOf(
            rootProject.file("docs/PNG_QUANTIZATION_GUIDE.zh-Hans.md"),
            rootProject.file("docs/PNG_QUANTIZATION_GUIDE.en.md"),
            rootProject.file("docs/assets/README.md"),
        )
        val readmeFiles = listOf(rootProject.file("README.md")) + listOf(
            "zh-Hans", "zh-Hant-HK", "zh-Hant-TW", "en", "fr", "es", "ja", "ko", "ru", "ar",
        ).map { rootProject.file(".readme/README-$it.md") }
        inputs.files(sourceAsset, quantizedAsset, example)
        inputs.files(guideFiles, readmeFiles)
        inputs.files(rootProject.file(".readme/template_readme.md"))
        inputs.files(rootProject.fileTree(".readme") { include("lang_*.json") })

        doLast {
            val sourceBytes = sourceAsset.readBytes()
            val quantizedBytes = quantizedAsset.readBytes()
            val sourceInfo = sourceBytes.readPngDocumentationInfo("market-source.png")
            val quantizedInfo = quantizedBytes.readPngDocumentationInfo("market-quantized.png")
            if (sourceBytes.size != 2_416_557 ||
                sourceBytes.sha256Hex() != "64a51891db0f772184f63a90e04b2775e6f0c379c8c07ba2c0d54b7d7f6ccdb4" ||
                sourceInfo != PngDocumentationInfo(1536, 1024, 8, 2, null)
            ) {
                throw GradleException(
                    "README source PNG no longer matches its documented fixture: " +
                        "bytes=${sourceBytes.size} sha256=${sourceBytes.sha256Hex()} info=$sourceInfo",
                )
            }
            if (quantizedBytes.size != 724_168 ||
                quantizedBytes.sha256Hex() != "c89c44b41fab5d2110d1f53a31dbc7226dfe2b58df4d1b35b4be9095b0bdf6f1" ||
                quantizedInfo != PngDocumentationInfo(1536, 1024, 8, 3, 256)
            ) {
                throw GradleException(
                    "README quantized PNG no longer matches its documented fixture: " +
                        "bytes=${quantizedBytes.size} sha256=${quantizedBytes.sha256Hex()} info=$quantizedInfo",
                )
            }
            val exampleText = example.readText(StandardCharsets.UTF_8)
            listOf(
                "images.quantizeToFile(sourcePath, outputPath, options)",
                "maxColors: 256",
                "speed: 4",
                "minQuality: 0",
                "maxQuality: 100",
                "ditheringLevel: 1.0",
                "maxPixels: 16000000",
                "maxMemoryBytes: 256 * 1024 * 1024",
                "savedPercent.toFixed(2)",
            ).forEach { required ->
                if (required !in exampleText) {
                    throw GradleException("Runnable example is missing required fragment: $required")
                }
            }
            val documentationFiles = guideFiles + readmeFiles
            documentationFiles.forEach { documentationFile ->
                val text = documentationFile.readText(StandardCharsets.UTF_8)
                listOf("market-source.png", "market-quantized.png", "70.03%").forEach { required ->
                    if (required !in text) {
                        throw GradleException("${documentationFile.name} is missing documented comparison value: $required")
                    }
                }
                if ("724,168" !in text && "724168" !in text) {
                    throw GradleException(
                        "${documentationFile.name} is missing the documented 724168-byte output size",
                    )
                }
            }
            println(
                "Verified Image Quantization documentation: " +
                    "2416557 -> 724168 bytes (70.03%), 1536x1024 truecolor -> 256-color indexed PNG",
            )
        }
    }

    val verificationTasks = listOf("Debug" to "debug", "Release" to "release").map { (title, name) ->
        register("verifyImageQuant${title}Apks") {
            group = "verification"
            description = "Verifies Image Quantization native payloads in all $name APKs"
            dependsOn("assemble$title")
            if (title == "Debug") dependsOn("testDebugUnitTest", "assembleDebugAndroidTest")
            inputs.files(
                file("$rootDir/libs/common-plugin-api.aar"),
                file("$rootDir/libs/imagequant-api.aar"),
            )
            inputs.dir(file("src/main/cpp"))
            inputs.dir(imageQuantLicenseAssets)

            doLast {
                verifyImageQuantVariantApks(
                    variantName = name,
                    apkDirectory = layout.buildDirectory.dir("outputs/apk/$name").get().asFile,
                    sdkDirectory = androidComponents.sdkComponents.sdkDirectory.get().asFile,
                )
            }
        }
    }

    val verifyImageQuantReproducibleBuild = register("verifyImageQuantReproducibleBuild") {
        group = "verification"
        description = "Verifies release native runtime fingerprints against BUILD-SOURCE.md"
        dependsOn("assembleRelease")
        inputs.dir(file("src/main/cpp"))
        inputs.file(file("$imageQuantLicenseAssets/BUILD-SOURCE.md"))
        outputs.file(layout.buildDirectory.file("reports/imagequant/reproducible-build.sha256"))
        outputs.upToDateWhen { false }

        doLast {
            verifyReproducibleImageQuantBuild(
                apkDirectory = layout.buildDirectory.dir("outputs/apk/release").get().asFile,
                reportFile = layout.buildDirectory.file(
                    "reports/imagequant/reproducible-build.sha256",
                ).get().asFile,
            )
        }
    }

    register("verifyImageQuantApks") {
        group = "verification"
        description = "Verifies debug and release Image Quantization APK artifacts"
        dependsOn(verificationTasks, verifyImageQuantReproducibleBuild, verifyImageQuantDocumentation)
    }

    val verifyImageQuantReleaseSigning = register("verifyImageQuantReleaseSigning") {
        group = "verification"
        description = "Requires a configured signing identity for publishable release APKs"
        dependsOn("assembleRelease")
        doLast {
            if (!isSignsValid) {
                throw GradleException(
                    "Image Quantization release APKs are unsigned. Configure the ignored sign.properties before publishing.",
                )
            }
        }
    }

    register("verifyImageQuantPublishableApks") {
        group = "verification"
        description = "Verifies Image Quantization APK payloads and signed release artifacts"
        dependsOn("verifyImageQuantApks", verifyImageQuantReleaseSigning)
    }

    register<Copy>("appendDigestToReleasedFiles") {
        val buildTypeRelease = "release"
        val ext = utils.FILE_EXTENSION_APK
        val dst = "${buildTypeRelease}s"
        val srcDirs = listOf(file(buildTypeRelease)) + android.productFlavors.map { flavor ->
            file("${flavor.name}/$buildTypeRelease")
        }

        from(srcDirs) {
            include("*.$ext")
            eachFile {
                val suffix = ".$ext"
                val digest = utils.digestCRC32(file)
                name = "${name.removeSuffix(suffix)}-$digest$suffix"
            }
        }
        into(dst)
        includeEmptyDirs = false
        duplicatesStrategy = DuplicatesStrategy.FAIL

        doLast { println("Destination: ${file(dst)}") }
    }
}
