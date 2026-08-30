package io.github.supermonster003.autojs6.plugin.imagequant

import org.autojs.plugin.imagequant.api.ImageQuantPluginContract
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class NativeLibraryInventoryTest {

    @Test
    fun `reports only packaged Image Quantization ABIs in canonical order`() {
        val entries = listOf(
            "lib/x86_64/libpngquant_bridge.so",
            "lib/arm64-v8a/libpngquant_bridge.so",
            "lib/x86_64/libunrelated.so",
            "classes.dex",
        )

        assertArrayEquals(
            arrayOf("arm64-v8a", "x86_64"),
            NativeLibraryInventory.supportedAbis(entries),
        )
    }

    @Test
    fun `ignores wrong library names and unsupported ABIs`() {
        val entries = listOf(
            "lib/arm64-v8a/libpngquant.so",
            "lib/riscv64/libpngquant_bridge.so",
        )

        assertArrayEquals(emptyArray<String>(), NativeLibraryInventory.supportedAbis(entries))
    }

    @Test
    fun `publishes stable compatibility contract`() {
        assertEquals("imagequant", ImageQuantPluginContract.PLUGIN_ID)
        assertEquals("imagequant", ImageQuantPluginContract.ENGINE)
        assertEquals("2.17.0", ImageQuantPluginContract.VARIANT_2_17_0)
        assertEquals(1, ImageQuantPluginContract.VERSION)
        assertEquals(5239L, ImageQuantPluginContract.REQUIRED_HOST_VERSION_CODE)
        assertEquals("pngquant_bridge", ImageQuantPluginContract.NATIVE_LIBRARY_NAME)
        assertEquals("26.1.10909125", ImageQuantPluginContract.EXPECTED_NATIVE_NDK_VERSION)
        assertEquals("c++_static", ImageQuantPluginContract.EXPECTED_NATIVE_STL)
        assertEquals(
            "libimagequant=2.17.0;libpng=1.6.49;nativeAbi=1;stl=c++_static",
            ImageQuantPluginContract.RUNTIME_PROBE_VALUE,
        )
        assertEquals(
            ImageQuantPluginContract.EXPECTED_NATIVE_NDK_VERSION,
            BuildConfig.IMAGE_QUANT_NATIVE_NDK_VERSION,
        )
        assertEquals(1, ImageQuantRuntimeCapabilities.OPTIONS_API_VERSION)
        assertEquals(
            ImageQuantRuntimeCapabilities.OPTIONS_API_VERSION,
            BuildConfig.IMAGE_QUANT_OPTIONS_API_VERSION,
        )
    }

    @Test
    fun `fallback ABI follows current process bitness`() {
        val supported32BitAbis = listOf("armeabi-v7a", "x86")
        val supported64BitAbis = listOf("arm64-v8a", "x86_64")

        assertEquals(
            supported32BitAbis,
            NativeLibraryInventory.processSupportedAbis(false, supported32BitAbis, supported64BitAbis),
        )
        assertEquals(
            supported64BitAbis,
            NativeLibraryInventory.processSupportedAbis(true, supported32BitAbis, supported64BitAbis),
        )
    }
}
