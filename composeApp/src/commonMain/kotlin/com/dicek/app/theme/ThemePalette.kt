package com.dicek.app.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * 一套可替换的配色。每种 [ThemeAppearance] 对应一个 [ColorScheme]。
 *
 * 换肤时新增一个 [ThemePalette]，不要改 [ThemeMode]。
 */
class ThemePalette(
    val id: String,
    val light: ColorScheme,
    val dark: ColorScheme,
) {
    fun scheme(appearance: ThemeAppearance): ColorScheme = when (appearance) {
        ThemeAppearance.Light -> light
        ThemeAppearance.Dark -> dark
    }

    companion object {
        val Default: ThemePalette = ThemePalette(
            id = "default",
            light = LightColors,
            dark = DarkColors,
        )
    }
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF1B6B4A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA8F0CB),
    onPrimaryContainer = Color(0xFF002113),
    secondary = Color(0xFF4D6356),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF6FBF6),
    onBackground = Color(0xFF171D19),
    surface = Color(0xFFF6FBF6),
    onSurface = Color(0xFF171D19),
    surfaceVariant = Color(0xFFDCE5DD),
    onSurfaceVariant = Color(0xFF404943),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F5F1),
    surfaceContainer = Color(0xFFEAEFEA),
    surfaceContainerHigh = Color(0xFFE4EAE5),
    surfaceContainerHighest = Color(0xFFDEE5DF),
    outline = Color(0xFF707972),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8DD4B0),
    onPrimary = Color(0xFF003824),
    primaryContainer = Color(0xFF005236),
    onPrimaryContainer = Color(0xFFA8F0CB),
    secondary = Color(0xFFB4CCBC),
    onSecondary = Color(0xFF1F352A),
    background = Color(0xFF0F1511),
    onBackground = Color(0xFFDEE5DF),
    surface = Color(0xFF0F1511),
    onSurface = Color(0xFFDEE5DF),
    surfaceVariant = Color(0xFF404943),
    onSurfaceVariant = Color(0xFFBFC9C2),
    surfaceContainerLowest = Color(0xFF0A0F0C),
    surfaceContainerLow = Color(0xFF171D19),
    surfaceContainer = Color(0xFF1B211D),
    surfaceContainerHigh = Color(0xFF252B27),
    surfaceContainerHighest = Color(0xFF303632),
    outline = Color(0xFF8A938C),
)
