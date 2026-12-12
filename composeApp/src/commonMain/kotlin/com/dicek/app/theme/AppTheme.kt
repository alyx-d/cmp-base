package com.dicek.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * 把 [ThemeMode] 和 [ThemePalette] 解析成 Material3 主题。
 *
 * 各端入口继续调用 [com.dicek.app.App] 即可。需要固定某种偏好或换一套配色时，再把
 * [controller] / [palette] 从外面传进来。
 */
@Composable
fun AppTheme(
    controller: ThemeController = rememberThemeController(),
    palette: ThemePalette = ThemePalette.Default,
    content: @Composable () -> Unit,
) {
    val appearance = controller.mode.resolve(isSystemInDarkTheme())
    CompositionLocalProvider(
        LocalThemeController provides controller,
        LocalThemeAppearance provides appearance,
    ) {
        MaterialTheme(
            colorScheme = palette.scheme(appearance),
            content = content,
        )
    }
}
