package com.dicek.app.i18n

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
actual fun ProvideAppLocale(
    language: AppLanguage,
    content: @Composable () -> Unit,
) {
    val systemLocale = remember { Locale.getDefault() }
    val targetLocale = remember(language, systemLocale) {
        when (language) {
            AppLanguage.System -> systemLocale
            AppLanguage.Zh -> Locale.SIMPLIFIED_CHINESE
            AppLanguage.En -> Locale.ENGLISH
        }
    }
    Locale.setDefault(targetLocale)

    val context = LocalContext.current
    val baseConfig = LocalConfiguration.current
    val localizedConfig = remember(baseConfig, targetLocale) {
        Configuration(baseConfig).apply { setLocale(targetLocale) }
    }
    val localizedContext = remember(context, localizedConfig) {
        context.createConfigurationContext(localizedConfig)
    }

    CompositionLocalProvider(
        LocalConfiguration provides localizedConfig,
        LocalContext provides localizedContext,
    ) {
        content()
    }
}
