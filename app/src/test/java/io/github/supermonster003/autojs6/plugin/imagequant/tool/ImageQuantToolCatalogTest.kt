package io.github.supermonster003.autojs6.plugin.imagequant.tool

import org.autojs.plugin.tool.api.PluginToolLimits
import org.autojs.plugin.tool.api.PluginToolNames
import org.autojs.plugin.tool.api.PluginToolValues
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.security.MessageDigest

class ImageQuantToolCatalogTest {

    @Test
    fun catalogDeclaresTheQuantizeToolWithThePngOutput() {
        val json = ImageQuantToolCatalog.JSON
        assertTrue(PluginToolNames.isValidShortName(ImageQuantToolCatalog.SHORT_NAME))
        assertFalse(PluginToolNames.isReservedShortName(ImageQuantToolCatalog.SHORT_NAME))
        assertEquals("imagequant_quantize", PluginToolNames.fullName(ImageQuantToolCatalog.SHORT_NAME, ImageQuantToolCatalog.TOOL_QUANTIZE))
        assertTrue(json.toByteArray(Charsets.UTF_8).size < PluginToolLimits.MAX_CATALOG_BYTES)
        assertTrue(json.contains(""""x-autojs6-type": "${PluginToolValues.SPECIAL_TYPE_IMAGE}""""))
        assertTrue(json.contains(""""outputs": [{"name": "png", "mimeType": "image/png""""))
        assertTrue(json.contains(""""risk": "write""""))
        // The defaults of images.quantize (roadmap D52); quality, minQuality and maxQuality depend on each other.
        assertTrue(json.contains(""""default": 256""") && json.contains(""""default": 8""") && json.contains(""""default": 0.0""") && json.contains(""""default": true"""))
        assertFalse(Regex(""""(quality|minQuality|maxQuality)": \{[^}]*"default"""").containsMatchIn(json))
        val description = Regex(""""description": "(Turns an image.*?)",\n""").find(json)!!.groupValues[1]
        assertTrue(description.length <= PluginToolLimits.MAX_DESCRIPTION_CHARS)
        assertTrue("descriptions stay ASCII", json.all { it.code in 0x0a..0x7e })
        assertEquals(json.count { it == '{' }, json.count { it == '}' })
        assertEquals(json.count { it == '[' }, json.count { it == ']' })
        assertEquals("every object of the schemas is closed", json.split("\"type\": \"object\"").size - 1, json.split("\"additionalProperties\": false").size - 1)
    }

    @Test
    fun summaryNamesTheSizeAndQuality() {
        assertEquals("810x1080 quantized to a PNG of 12345 bytes, quality 97", ImageQuantToolCatalog.summary(810, 1080, 12345L, 97))
    }

    @Test
    fun thePluginToolAarMatchesItsLock() {
        val libs = File("../libs").takeIf { it.isDirectory } ?: File("libs")
        val lock = File(libs, "plugin-tool-api.lock.json").readText()
        val aar = File(libs, "plugin-tool-api.aar").readBytes()
        val sha256 = MessageDigest.getInstance("SHA-256").digest(aar).joinToString("") { "%02x".format(it) }
        assertTrue("the lock names the AAR SHA-256", lock.contains(""""sha256": "$sha256""""))
        assertTrue("the lock names the AAR length", lock.contains(""""length": ${aar.size}"""))
    }
}
