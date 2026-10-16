package io.github.supermonster003.autojs6.plugin.imagequant

import android.content.Context
import android.content.pm.PackageInfo
import android.os.Build
import android.os.Bundle
import org.autojs.plugin.common.api.PluginCapabilityKeys
import org.autojs.plugin.common.api.PluginInfo
import org.autojs.plugin.imagequant.api.ImageQuantPluginContract
import org.autojs.plugin.tool.api.PluginToolCapabilityKeys
import org.autojs.plugin.tool.api.PluginToolContract

internal fun Context.imageQuantPluginInfo(): PluginInfo {
    val packageInfo = packageManager.getPackageInfo(packageName, 0)
    return PluginInfo().apply {
        name = getString(R.string.app_name)
        description = getString(R.string.plugin_description)
        instruction = resources.openRawResource(R.raw.plugin_instruction)
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText().trim() }
        author = "SuperMonster003"
        versionName = packageInfo.versionName.orEmpty()
        versionCode = packageInfo.versionCodeCompat()
        versionDate = BuildConfig.VERSION_DATE
        id = ImageQuantPluginContract.PLUGIN_ID
        engine = ImageQuantPluginContract.ENGINE
        variant = ImageQuantPluginContract.VARIANT_2_17_0
        supportedAbis = NativeLibraryInventory.supportedAbis(this@imageQuantPluginInfo)
        capabilities = Bundle().apply {
            putLong(
                PluginCapabilityKeys.REQUIRES_HOST_VERSION,
                ImageQuantPluginContract.REQUIRED_HOST_VERSION_CODE,
            )
            putInt(
                ImageQuantPluginContract.META_DATA_CONTRACT_VERSION,
                ImageQuantPluginContract.VERSION,
            )
            putString(
                ImageQuantPluginContract.META_DATA_LIBIMAGEQUANT_VERSION,
                ImageQuantPluginContract.EXPECTED_LIBIMAGEQUANT_VERSION,
            )
            putString(
                ImageQuantPluginContract.META_DATA_LIBPNG_VERSION,
                ImageQuantPluginContract.EXPECTED_LIBPNG_VERSION,
            )
            putString(
                ImageQuantPluginContract.META_DATA_NATIVE_LIBRARY,
                ImageQuantPluginContract.NATIVE_LIBRARY_NAME,
            )
            putString(
                ImageQuantPluginContract.META_DATA_NATIVE_NDK_VERSION,
                BuildConfig.IMAGE_QUANT_NATIVE_NDK_VERSION,
            )
            putString(
                ImageQuantPluginContract.META_DATA_NATIVE_STL,
                ImageQuantPluginContract.EXPECTED_NATIVE_STL,
            )
            putInt(
                ImageQuantPluginContract.META_DATA_NATIVE_ABI_VERSION,
                ImageQuantPluginContract.EXPECTED_NATIVE_ABI_VERSION,
            )
            putString(
                ImageQuantPluginContract.META_DATA_NATIVE_ABIS,
                ImageQuantPluginContract.EXPECTED_NATIVE_ABIS,
            )
            putInt(
                ImageQuantRuntimeCapabilities.META_DATA_OPTIONS_API_VERSION,
                ImageQuantRuntimeCapabilities.OPTIONS_API_VERSION,
            )
            putInt(PluginToolCapabilityKeys.CONTRACT_VERSION, PluginToolContract.CONTRACT_VERSION)
        }
    }
}

private fun PackageInfo.versionCodeCompat(): Long {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) return longVersionCode
    @Suppress("DEPRECATION")
    return versionCode.toLong()
}
