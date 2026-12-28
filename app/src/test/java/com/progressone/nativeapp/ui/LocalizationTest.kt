package com.progressone.nativeapp.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalizationTest {
    @Test
    fun englishPassthroughReturnsOriginalString() {
        assertEquals("Settings", tr("Settings", "en"))
        assertEquals("Automatic backup", tr("Automatic backup", "en"))
        assertEquals("Unknown string key", tr("Unknown string key", "en"))
    }

    @Test
    fun italianTranslatesCoreUiStrings() {
        val expected = mapOf(
            "Settings" to "Impostazioni",
            "Food" to "Alimentazione",
            "Gym" to "Palestra",
            "Sleep" to "Sonno",
            "Money" to "Denaro",
            "School" to "Scuola",
            "Tasks" to "Attività",
            "Social monitor" to "Monitor social",
            "Automatic backup" to "Backup automatico",
            "System default" to "Predefinito di sistema",
        )
        expected.forEach { (key, translation) ->
            assertEquals(translation, tr(key, "it"))
        }
    }

    @Test
    fun unknownKeyFallsBackToOriginal() {
        val unknown = "Some unmapped dynamic phrase 123"
        assertEquals(unknown, tr(unknown, "it"))
        assertEquals(unknown, tr(unknown, "en"))
    }

    @Test
    fun resolveLanguageHandlesSystemAndExplicitSettings() {
        assertEquals("it", AppLocalization.resolveLanguage("system", "it"))
        assertEquals("en", AppLocalization.resolveLanguage("system", "en"))
        assertEquals("en", AppLocalization.resolveLanguage("system", "fr"))
        assertEquals("it", AppLocalization.resolveLanguage("it", "en"))
        assertEquals("en", AppLocalization.resolveLanguage("en", "it"))
        assertEquals("en", AppLocalization.resolveLanguage("unknown", "it"))
    }

    @Test
    fun translationsPreservePlaceholdersAcrossAllEntries() {
        val printfPlaceholder = Regex("""%(?:\d+\$)?[-#+ 0,(]*(?:\d+)?(?:\.\d+)?[a-zA-Z%]""")
        val bracePlaceholder = Regex("""\{[A-Za-z0-9_, ]+\}""")

        assertTrue(TranslationsIt.map.size >= 539)
        TranslationsIt.map.forEach { (source, target) ->
            val sourcePrintf = printfPlaceholder.findAll(source).map { it.value }.toList()
            val targetPrintf = printfPlaceholder.findAll(target).map { it.value }.toList()
            assertEquals("Printf placeholder mismatch for '$source' -> '$target'", sourcePrintf, targetPrintf)

            val sourceBraces = bracePlaceholder.findAll(source).map { it.value }.toList()
            val targetBraces = bracePlaceholder.findAll(target).map { it.value }.toList()
            assertEquals("Brace placeholder mismatch for '$source' -> '$target'", sourceBraces, targetBraces)
        }
    }
}
