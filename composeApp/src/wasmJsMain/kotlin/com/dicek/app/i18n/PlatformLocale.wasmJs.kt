package com.dicek.app.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import kotlin.js.ExperimentalWasmJsInterop

@Composable
actual fun ProvideAppLocale(
    language: AppLanguage,
    content: @Composable () -> Unit,
) {
    SideEffect {
        val tag = language.languageTag ?: getBrowserLanguage()
        setDocumentLang(tag)
    }
    content()
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun getBrowserLanguage(): String = js("navigator.language || 'zh'")

@OptIn(ExperimentalWasmJsInterop::class)
private fun setDocumentLang(lang: String): Unit =
    js("document.documentElement.lang = lang")
