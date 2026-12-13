package com.dicek.app.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * 主题持久化扩展点。
 *
 * 各平台后续可按需提供基于 `SharedPreferences` / `NSUserDefaults` / `localStorage` 的实现，
 * 传入 [rememberThemeController] 即可在冷启动时恢复用户的主题偏好与配色选择。
 */
interface ThemeStorage {
    fun loadModeId(): String? = null
    fun saveModeId(id: String) {}
    fun loadPaletteId(): String? = null
    fun savePaletteId(id: String) {}

    data object NoOp : ThemeStorage
}

/**
 * 当前主题状态控制器，同时管理深浅偏好 [mode] 与配色方案 [palette]。
 */
@Stable
class ThemeController(
    initialMode: ThemeMode = ThemeMode.System,
    initialPalette: ThemePalette = ThemePalette.Default,
    private val storage: ThemeStorage = ThemeStorage.NoOp,
) {
    var mode by mutableStateOf(initialMode)
        private set

    var palette by mutableStateOf(initialPalette)
        private set

    fun select(mode: ThemeMode) {
        this.mode = mode
        storage.saveModeId(mode.storageId())
    }

    fun selectPalette(palette: ThemePalette) {
        this.palette = palette
        storage.savePaletteId(palette.id)
    }
}

private fun ThemeMode.storageId(): String = when (this) {
    ThemeMode.System -> "system"
    ThemeMode.Light -> "light"
    ThemeMode.Dark -> "dark"
}

private fun restoreMode(id: String?, fallback: ThemeMode): ThemeMode = when (id) {
    "system" -> ThemeMode.System
    "light" -> ThemeMode.Light
    "dark" -> ThemeMode.Dark
    else -> fallback
}

val LocalThemeController = staticCompositionLocalOf<ThemeController> {
    error("ThemeController 未提供。把界面包在 AppTheme 里。")
}

val LocalThemeAppearance = staticCompositionLocalOf<ThemeAppearance> {
    error("ThemeAppearance 未提供。把界面包在 AppTheme 里。")
}

fun createThemeController(
    initialMode: ThemeMode = ThemeMode.System,
    initialPalette: ThemePalette = ThemePalette.Default,
    storage: ThemeStorage = ThemeStorage.NoOp,
): ThemeController {
    val restoredMode = restoreMode(storage.loadModeId(), initialMode)
    val savedPaletteId = storage.loadPaletteId()
    val restoredPalette = ThemePalette.builtIn.firstOrNull { it.id == savedPaletteId } ?: initialPalette
    return ThemeController(
        initialMode = restoredMode,
        initialPalette = restoredPalette,
        storage = storage,
    )
}

@Composable
fun rememberThemeController(
    initialMode: ThemeMode = ThemeMode.System,
    initialPalette: ThemePalette = ThemePalette.Default,
    storage: ThemeStorage = ThemeStorage.NoOp,
): ThemeController = remember(storage) {
    createThemeController(
        initialMode = initialMode,
        initialPalette = initialPalette,
        storage = storage,
    )
}
