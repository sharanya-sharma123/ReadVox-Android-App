package com.example.readvox.ui.localization

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

data class ReadVoxAppLanguage(val displayName: String, val languageTag: String)

val ReadVoxAppLanguages = listOf(
    ReadVoxAppLanguage("English", "en"),
    ReadVoxAppLanguage("Hindi", "hi"),
    ReadVoxAppLanguage("Tamil", "ta"),
    ReadVoxAppLanguage("Telugu", "te"),
    ReadVoxAppLanguage("Malayalam", "ml"),
    ReadVoxAppLanguage("Kannada", "kn"),
    ReadVoxAppLanguage("French", "fr"),
    ReadVoxAppLanguage("Spanish", "es"),
    ReadVoxAppLanguage("German", "de"),
    ReadVoxAppLanguage("Japanese", "ja")
)

fun appLanguageTagFor(displayName: String): String =
    ReadVoxAppLanguages.firstOrNull { it.displayName == displayName }?.languageTag ?: "en"

@Composable
fun ProvideReadVoxAppLocale(languageTag: String, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val locale = remember(languageTag) { Locale.forLanguageTag(languageTag) }
    val configuration = remember(context, languageTag) {
        Configuration(context.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }
    val localizedContext = remember(context, configuration) {
        context.createConfigurationContext(configuration)
    }
    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides configuration,
        LocalLayoutDirection provides if (locale.language == "ar" || locale.language == "fa") LayoutDirection.Rtl else LayoutDirection.Ltr,
        content = content
    )
}
