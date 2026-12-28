package com.progressone.nativeapp.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

val LocalAppLanguage = staticCompositionLocalOf { "en" }

object AppLanguages {
    val values = linkedMapOf(
        "system" to "System default",
        "it" to "Italiano",
        "en" to "English",
    )
}

object AppLocalization {
    var currentLanguage by mutableStateOf("en")

    fun resolveLanguage(setting: String, deviceLanguage: String = Locale.getDefault().language): String {
        val normalizedSetting = setting.trim().lowercase(Locale.ROOT)
        val normalizedDevice = deviceLanguage.trim().lowercase(Locale.ROOT)
        return when {
            normalizedSetting == "it" -> "it"
            normalizedSetting == "system" && (normalizedDevice == "it" || normalizedDevice.startsWith("it-") || normalizedDevice.startsWith("it_")) -> "it"
            else -> "en"
        }
    }

    val locale: Locale
        get() = if (currentLanguage == "it") Locale.ITALIAN else Locale.US
}

fun tr(value: String, language: String = AppLocalization.currentLanguage): String =
    if (language == "it") TranslationsIt.map[value] ?: value else value

fun trf(template: String, vararg args: Any): String =
    String.format(AppLocalization.locale, tr(template), *args)
