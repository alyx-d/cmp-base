package com.dicek.app.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import kotlin.js.ExperimentalWasmJsInterop

@Composable
actual fun PlatformThemeSideEffect(appearance: ThemeAppearance) {
    SideEffect {
        val scheme = if (appearance == ThemeAppearance.Dark) "dark" else "light"
        setDocumentColorScheme(scheme)
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun setDocumentColorScheme(scheme: String): Unit =
    js("document.documentElement.style.colorScheme = scheme")
