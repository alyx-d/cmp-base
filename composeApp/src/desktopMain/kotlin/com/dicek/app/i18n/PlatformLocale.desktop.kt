package com.dicek.app.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.util.Locale

@Composable
actual fun ProvideAppLocale(
    language: AppLanguage,
    content: @Composable () -> Unit,
) {
    val systemLocale = remember { Locale.getDefault() }
    val targetLocale = when (language) {
        AppLanguage.System -> systemLocale
        AppLanguage.Zh -> Locale.SIMPLIFIED_CHINESE
        AppLanguage.En -> Locale.ENGLISH
    }
    Locale.setDefault(targetLocale)
    content()
}
