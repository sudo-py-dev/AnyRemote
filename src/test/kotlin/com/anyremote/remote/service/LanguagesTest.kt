package com.anyremote.remote.service

import com.anyremote.remote.R
import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.w3c.dom.Element

@RunWith(RobolectricTestRunner::class)
class LanguagesTest {
    private val place = Regex("%\\d*\\$?[sd]")

    private fun texts(language: String): Map<String, List<String>> {
        val folder = if (language == "en") "values" else "values-$language"
        val file = File("src/main/res/$folder/strings.xml")
        val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
        val nodes = root.childNodes
        return (0 until nodes.length)
            .mapNotNull { nodes.item(it) as? Element }
            .filter { it.getAttribute("translatable") != "false" }
            .associate {
                it.getAttribute("name") to place.findAll(it.textContent).map { m -> m.value }.toList().sorted()
            }
    }

    @Test fun `no text is missing in any language, and all have the same places for values`() {
        val english = texts("en")
        AppLocale.languages.drop(1).forEach { language ->
            val other = texts(language)
            assertEquals(language, english.keys, other.keys)
            (english.keys - "remotes").forEach { assertEquals("$language $it", english[it], other[it]) }
        }
    }

    @Test fun `each language has its own name`() {
        assertEquals("עברית", AppLocale.nameOf("iw"))
        assertEquals("English", AppLocale.nameOf("en"))
        assertEquals("Français", AppLocale.nameOf("fr"))
        assertEquals(AppLocale.languages.size, AppLocale.languages.map(AppLocale::nameOf).toSet().size)
    }

    @Test fun `every language has a form for every count`() {
        val context = RuntimeEnvironment.getApplication()
        AppLocale.languages.forEach { language ->
            RuntimeEnvironment.setQualifiers(language)
            (0..30).forEach { count ->
                assertTrue(context.resources.getQuantityString(R.plurals.remotes, count, count).isNotBlank())
            }
        }
    }

    @Config(sdk = [31])
    @Test
    fun `before Android 13 the choice is saved and used`() {
        val context = RuntimeEnvironment.getApplication()
        AppLocale.choose(context, "iw")
        assertEquals("iw", AppLocale.chosen(context))
        val wrapped = AppLocale.wrap(context).resources.configuration.locales[0]
        assertEquals(Locale.forLanguageTag("iw").language, wrapped.language)
        AppLocale.choose(context, null)
        assertEquals(null, AppLocale.chosen(context))
    }
}
