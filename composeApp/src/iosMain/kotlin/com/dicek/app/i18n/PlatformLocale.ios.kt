package com.dicek.app.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import platform.Foundation.NSUserDefaults

@Composable
actual fun ProvideAppLocale(
    language: AppLanguage,
    content: @Composable () -> Unit,
) {
    SideEffect {
        val defaults = NSUserDefaults.standardUserDefaults
        if (language.languageTag != null) {
            defaults.setObject(listOf(language.languageTag), forKey = "AppleLanguages")
        } else {
            defaults.removeObjectForKey("AppleLanguages")
        }
    }
    content()
}
