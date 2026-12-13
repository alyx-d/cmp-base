package com.dicek.app.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import platform.UIKit.UIApplication
import platform.UIKit.UIUserInterfaceStyle

@Composable
actual fun PlatformThemeSideEffect(appearance: ThemeAppearance) {
    SideEffect {
        val style = when (appearance) {
            ThemeAppearance.Light -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
            ThemeAppearance.Dark -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
        }
        @Suppress("DEPRECATION")
        UIApplication.sharedApplication.keyWindow?.overrideUserInterfaceStyle = style
    }
}
