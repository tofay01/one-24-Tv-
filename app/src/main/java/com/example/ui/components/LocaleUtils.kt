package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

private class LocalizedContextWrapper(
    base: Context,
    private val localizedResources: Resources
) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedResources
    override fun getAssets(): AssetManager = localizedResources.assets
}

fun resolveAppLanguageCode(
    languageCode: String,
    configuration: Configuration? = null
): String {
    val cleaned = languageCode.trim().lowercase(Locale.ROOT)
    val rawLang = if (cleaned.isEmpty() || cleaned == "system") {
        val cfgLocale = configuration?.locales?.takeIf { !it.isEmpty }?.get(0)
        val sysLocale = Resources.getSystem().configuration.locales.takeIf { !it.isEmpty }?.get(0)
        (cfgLocale ?: sysLocale ?: Locale.getDefault()).language.lowercase(Locale.ROOT)
    } else {
        cleaned
    }
    return when {
        rawLang.startsWith("ar") -> "ar"
        rawLang.startsWith("fr") -> "fr"
        else -> "en"
    }
}

@Composable
fun ProvideAppLocale(
    languageCode: String,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    val normalized = resolveAppLanguageCode(languageCode, baseConfiguration)

    // Key on (baseContext, normalized) and wrap baseContext instead of replacing it
    // with a detached ContextImpl so Activity/Window/IME tokens stay intact.
    val localizedContext = remember(baseContext, normalized) {
        val locale = Locale.forLanguageTag(normalized)
        Locale.setDefault(locale)
        val config = Configuration(baseContext.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        val configContext = baseContext.createConfigurationContext(config)
        LocalizedContextWrapper(baseContext, configContext.resources)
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
