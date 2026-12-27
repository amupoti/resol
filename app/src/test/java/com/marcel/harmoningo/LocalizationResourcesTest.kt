package com.marcel.harmoningo

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class LocalizationResourcesTest {
    private data class Entry(val text: String, val translatable: Boolean)

    private fun load(folder: String): Map<String, Entry> {
        val files = File("src/main/res/$folder").listFiles { f -> f.name.startsWith("strings") }!!
        return files.flatMap { file ->
            val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(file).getElementsByTagName("string")
            (0 until nodes.length).map { nodes.item(it) as Element }
        }.associate {
            it.getAttribute("name") to
                Entry(it.textContent, it.getAttribute("translatable") != "false")
        }
    }

    private val placeholder = Regex("""%\d+\$[sd]""")

    @Test
    fun everyLanguageHasTheSameKeysAndPlaceholders() {
        val catalan = load("values").filterValues { it.translatable }
        assertTrue(catalan.isNotEmpty())
        for (folder in listOf("values-es", "values-en")) {
            val other = load(folder)
            assertEquals(folder, catalan.keys, other.keys)
            catalan.forEach { (key, entry) ->
                assertEquals(
                    "$folder/$key",
                    placeholder.findAll(entry.text).map { it.value }.sorted().toList(),
                    placeholder.findAll(other.getValue(key).text).map { it.value }.sorted().toList(),
                )
                assertTrue("$folder/$key is blank", other.getValue(key).text.isNotBlank())
            }
        }
    }
}
