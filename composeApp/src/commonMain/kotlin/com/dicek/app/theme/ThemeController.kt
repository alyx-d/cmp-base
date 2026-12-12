package com.dicek.app.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * 当前主题偏好。界面通过 [select] 修改；持久化可以以后包在这一层外面。
 */
class ThemeController(initial: ThemeMode = ThemeMode.System) {
    var mode by mutableStateOf(initial)
        private set

    fun select(mode: ThemeMode) {
        this.mode = mode
    }
}

val LocalThemeController = staticCompositionLocalOf<ThemeController> {
    error("ThemeController 未提供。把界面包在 AppTheme 里。")
}

val LocalThemeAppearance = staticCompositionLocalOf<ThemeAppearance> {
    error("ThemeAppearance 未提供。把界面包在 AppTheme 里。")
}

@Composable
fun rememberThemeController(initial: ThemeMode = ThemeMode.System): ThemeController =
    remember { ThemeController(initial) }
