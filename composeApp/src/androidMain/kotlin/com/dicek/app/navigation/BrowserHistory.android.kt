package com.dicek.app.navigation

import androidx.compose.runtime.Composable
import com.dicek.app.i18n.AppStrings

actual fun readInitialBrowserUrl(): String? = null

@Composable
actual fun BrowserHistorySync(
    registry: RouteRegistry,
    navigator: Navigator,
    startRoute: AppRoute,
    strings: AppStrings,
) = Unit
