package io.github.supermonster003.autojs6.plugin.imagequant

import android.content.Context
import android.os.Build
import org.autojs.plugin.imagequant.api.ImageQuantPluginContract
import java.io.File
import java.util.zip.ZipFile

internal object NativeLibraryInventory {

    fun supportedAbis(context: Context): Array<String> {
        val applicationInfo = context.applicationInfo
        val entries = buildSet {
            val apkPaths = listOfNotNull(applicationInfo.sourceDir) + applicationInfo.splitSourceDirs.orEmpty()
            apkPaths.forEach { path ->
                runCatching {
                    ZipFile(path).use { zip ->
                        val enumeration = zip.entries()
                        while (enumeration.hasMoreElements()) add(enumeration.nextElement().name)
                    }
                }
            }
        }
        val packagedAbis = supportedAbis(entries)
        if (packagedAbis.isNotEmpty()) return packagedAbis

        val extractedLibrary = File(
            applicationInfo.nativeLibraryDir,
            ImageQuantPluginContract.NATIVE_LIBRARY_FILE_NAME,
        )
        val loadedAbi = processSupportedAbis(
            is64Bit = android.os.Process.is64Bit(),
            supported32BitAbis = Build.SUPPORTED_32_BIT_ABIS.toList(),
            supported64BitAbis = Build.SUPPORTED_64_BIT_ABIS.toList(),
        ).firstOrNull().takeIf { extractedLibrary.isFile }
        return listOfNotNull(loadedAbi).toTypedArray()
    }

    fun supportedAbis(entryNames: Iterable<String>): Array<String> {
        val entries = entryNames.toHashSet()
        return ImageQuantPluginContract.SUPPORTED_ABIS.filter { abi ->
            "lib/$abi/${ImageQuantPluginContract.NATIVE_LIBRARY_FILE_NAME}" in entries
        }.toTypedArray()
    }

    fun processSupportedAbis(
        is64Bit: Boolean,
        supported32BitAbis: List<String>,
        supported64BitAbis: List<String>,
    ): List<String> = if (is64Bit) supported64BitAbis else supported32BitAbis
}
