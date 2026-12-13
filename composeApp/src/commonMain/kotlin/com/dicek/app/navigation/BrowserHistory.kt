package com.dicek.app.navigation

import androidx.compose.runtime.Composable
import com.dicek.app.i18n.AppStrings

/**
 * 读取浏览器初始地址（仅 Web 端有效，其余平台返回 `null`）。
 */
expect fun readInitialBrowserUrl(): String?

/**
 * 将应用内导航栈与浏览器地址栏 / History 栈 / 页面标题（`document.title`）双向同步（仅 Web 端生效）。
 */
@Composable
expect fun BrowserHistorySync(
    registry: RouteRegistry,
    navigator: Navigator,
    startRoute: AppRoute,
    strings: AppStrings,
)
