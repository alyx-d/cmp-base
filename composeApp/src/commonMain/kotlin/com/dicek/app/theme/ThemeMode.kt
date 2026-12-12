package com.dicek.app.theme

/**
 * 用户选择的主题偏好。
 *
 * 新增一种偏好时实现 [resolve]，例如按时段切换；配色本身放在 [ThemePalette]，不要写进这里。
 */
sealed interface ThemeMode {
    fun resolve(systemDark: Boolean): ThemeAppearance

    data object System : ThemeMode {
        override fun resolve(systemDark: Boolean): ThemeAppearance =
            if (systemDark) ThemeAppearance.Dark else ThemeAppearance.Light
    }

    data object Light : ThemeMode {
        override fun resolve(systemDark: Boolean): ThemeAppearance = ThemeAppearance.Light
    }

    data object Dark : ThemeMode {
        override fun resolve(systemDark: Boolean): ThemeAppearance = ThemeAppearance.Dark
    }

    companion object {
        val builtIn: List<ThemeMode> = listOf(System, Light, Dark)
    }
}

/** 解析之后真正用来取色的外观。目前只有浅色和深色。 */
enum class ThemeAppearance {
    Light,
    Dark,
}
