package com.dicek.app.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.dicek.app.i18n.appStrings

/**
 * 基于 Navigation 3 的应用路由宿主。
 *
 * 负责：
 * - 创建可保存/恢复的 [rememberNavBackStack]（Web 端支持从浏览器初始 URL 还原栈）
 * - 注入 [LocalNavigator] 供子页面使用
 * - 双向同步 Web 端地址栏与浏览器历史栈（[BrowserHistorySync]）
 * - 配置 [DialogSceneStrategy] 以支持弹窗型路由
 * - 提供默认转场动画（单个路由也可通过 `NavEntry` metadata 覆盖）
 */
@Composable
fun AppNavHost(
    registry: RouteRegistry,
    startRoute: AppRoute,
    modifier: Modifier = Modifier,
) {
    val initialRoutes = remember(registry, startRoute) {
        val browserUrl = readInitialBrowserUrl()
        val decoded = browserUrl?.let { registry.decodeUrl(it) }
        val resolved = decoded?.let {
            registry.resolveWithInterceptors(
                initial = it,
                current = startRoute,
                backStackSize = 1,
            )
        }
        if (resolved != null && resolved != startRoute) {
            arrayOf<NavKey>(startRoute, resolved)
        } else {
            arrayOf<NavKey>(startRoute)
        }
    }

    val backStack = rememberNavBackStack(
        configuration = registry.savedStateConfiguration,
        *initialRoutes,
    )
    val navigator = remember(backStack, registry.interceptors) {
        Navigator(
            backStack = backStack,
            interceptors = registry.interceptors,
        )
    }
    val entryProvider = remember(registry, navigator) {
        registry.buildEntryProvider(navigator)
    }
    val dialogStrategy = remember { DialogSceneStrategy<NavKey>() }

    CompositionLocalProvider(LocalNavigator provides navigator) {
        BrowserHistorySync(
            registry = registry,
            navigator = navigator,
            startRoute = startRoute,
            strings = appStrings(),
        )

        NavDisplay(
            backStack = backStack,
            onBack = { navigator.pop() },
            modifier = modifier,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            sceneStrategies = listOf(dialogStrategy),
            transitionSpec = {
                (slideInHorizontally(tween(260)) { it / 4 } + fadeIn(tween(260))) togetherWith
                    (slideOutHorizontally(tween(220)) { -it / 6 } + fadeOut(tween(220)))
            },
            popTransitionSpec = {
                (slideInHorizontally(tween(260)) { -it / 4 } + fadeIn(tween(260))) togetherWith
                    (slideOutHorizontally(tween(220)) { it / 4 } + fadeOut(tween(220)))
            },
            predictivePopTransitionSpec = {
                (slideInHorizontally(tween(260)) { -it / 4 } + fadeIn(tween(260))) togetherWith
                    (slideOutHorizontally(tween(220)) { it / 4 } + fadeOut(tween(220)))
            },
            entryProvider = entryProvider,
        )
    }
}
