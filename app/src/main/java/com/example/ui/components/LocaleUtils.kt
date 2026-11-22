package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

@Composable
fun ProvideAppLocale(
    languageCode: String,
    content: @Composable () -> Unit
) {
    val normalized = when (languageCode.lowercase(Locale.ROOT)) {
        "fr" -> "fr"
        "en" -> "en"
        else -> "ar"
    }
    val baseContext = LocalContext.current
    val baseConfiguration = LocalConfiguration.current

    // Key only on (baseContext, normalized) so IME/keyboard configuration changes
    // never recreate LocalContext mid-typing across the NavHost.
    val localizedContext = remember(baseContext, normalized) {
        val locale = Locale.forLanguageTag(normalized)
        Locale.setDefault(locale)
        val config = Configuration(baseContext.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        baseContext.createConfigurationContext(config)
    }

    val localizedConfiguration = remember(baseConfiguration, normalized) {
        val locale = Locale.forLanguageTag(normalized)
        Configuration(baseConfiguration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }

    val layoutDirection = if (normalized == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfiguration,
        LocalLayoutDirection provides layoutDirection,
        content = content
    )
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
