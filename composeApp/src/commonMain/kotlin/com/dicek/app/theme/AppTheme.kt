package com.dicek.app.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color

/**
 * 把 [ThemeController.mode] 和 [ThemeController.palette] 解析成 Material3 主题，
 * 并同步平台系统栏/窗口外观。
 */
@Composable
fun AppTheme(
    controller: ThemeController = rememberThemeController(),
    content: @Composable () -> Unit,
) {
    val appearance = controller.mode.resolve(isSystemInDarkTheme())
    val targetScheme = controller.palette.scheme(appearance)
    val animatedScheme = targetScheme.animated()

    PlatformThemeSideEffect(appearance)

    CompositionLocalProvider(
        LocalThemeController provides controller,
        LocalThemeAppearance provides appearance,
    ) {
        MaterialTheme(
            colorScheme = animatedScheme,
            content = content,
        )
    }
}

/** 同步各平台系统栏（Android 状态栏/导航栏图标、iOS 界面样式、Web color-scheme）。 */
@Composable
expect fun PlatformThemeSideEffect(appearance: ThemeAppearance)

@Composable
private fun ColorScheme.animated(): ColorScheme = copy(
    primary = animatedColor(primary),
    onPrimary = animatedColor(onPrimary),
    primaryContainer = animatedColor(primaryContainer),
    onPrimaryContainer = animatedColor(onPrimaryContainer),
    secondary = animatedColor(secondary),
    onSecondary = animatedColor(onSecondary),
    secondaryContainer = animatedColor(secondaryContainer),
    onSecondaryContainer = animatedColor(onSecondaryContainer),
    tertiary = animatedColor(tertiary),
    tertiaryContainer = animatedColor(tertiaryContainer),
    onTertiaryContainer = animatedColor(onTertiaryContainer),
    errorContainer = animatedColor(errorContainer),
    onErrorContainer = animatedColor(onErrorContainer),
    background = animatedColor(background),
    onBackground = animatedColor(onBackground),
    surface = animatedColor(surface),
    onSurface = animatedColor(onSurface),
    surfaceVariant = animatedColor(surfaceVariant),
    onSurfaceVariant = animatedColor(onSurfaceVariant),
    surfaceContainerLowest = animatedColor(surfaceContainerLowest),
    surfaceContainerLow = animatedColor(surfaceContainerLow),
    surfaceContainer = animatedColor(surfaceContainer),
    surfaceContainerHigh = animatedColor(surfaceContainerHigh),
    surfaceContainerHighest = animatedColor(surfaceContainerHighest),
    outline = animatedColor(outline),
)

@Composable
private fun animatedColor(target: Color): Color {
    val color by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 250),
    )
    return color
}
