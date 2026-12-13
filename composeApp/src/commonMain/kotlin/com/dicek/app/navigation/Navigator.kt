package com.dicek.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * 面向业务层的导航控制器，封装对 Navigation 3 [NavBackStack] 的操作与拦截器管线。
 */
@Stable
class Navigator(
    private val backStack: NavBackStack<NavKey>,
    private val interceptors: List<RouteInterceptor> = emptyList(),
) {
    val currentRoute: AppRoute?
        get() = backStack.lastOrNull() as? AppRoute

    val entries: List<AppRoute>
        get() = backStack.filterIsInstance<AppRoute>()

    val canGoBack: Boolean
        get() = backStack.size > 1

    /**
     * 跳转到指定路由；会先经过 [interceptors] 拦截链。
     */
    fun navigate(route: AppRoute) {
        val resolved = resolveWithInterceptors(route) ?: return
        backStack.add(resolved)
    }

    /**
     * 用目标路由替换栈顶页面（常用于登录成功后替换登录页）。
     */
    fun replaceTop(route: AppRoute) {
        val resolved = resolveWithInterceptors(route) ?: return
        if (backStack.isNotEmpty()) {
            backStack[backStack.lastIndex] = resolved
        } else {
            backStack.add(resolved)
        }
    }

    /**
     * 返回上一页；当仅剩根页面时返回 `false` 且不弹出。
     */
    fun pop(): Boolean {
        if (backStack.size <= 1) return false
        backStack.removeLastOrNull()
        return true
    }

    /**
     * 持续出栈直到满足 [predicate] 的路由；[inclusive] 为 `true` 时连同该路由一起弹出。
     */
    fun popUpTo(inclusive: Boolean = false, predicate: (AppRoute) -> Boolean): Boolean {
        val targetIndex = backStack.indexOfLast { it is AppRoute && predicate(it) }
        if (targetIndex == -1) return false
        val keepCount = if (inclusive) targetIndex else targetIndex + 1
        if (keepCount <= 0) return false
        while (backStack.size > keepCount) {
            backStack.removeLastOrNull()
        }
        return true
    }

    /**
     * 清空当前栈并重置为新的根路由。
     */
    fun resetTo(root: AppRoute) {
        val resolved = resolveWithInterceptors(root) ?: return
        backStack.clear()
        backStack.add(resolved)
    }

    /**
     * 用浏览器的栈目标替换整个返回栈（供 Web `popstate` / `hashchange` 同步调用，不额外触发拦截器重复跳转）。
     */
    internal fun syncFromBrowser(routes: List<AppRoute>) {
        if (routes.isEmpty()) return
        backStack.clear()
        backStack.addAll(routes)
    }

    private fun resolveWithInterceptors(initial: AppRoute): AppRoute? {
        var currentTarget = initial
        for (interceptor in interceptors) {
            val context = RouteInterceptor.NavigationContext(
                target = currentTarget,
                current = currentRoute,
                backStackSize = backStack.size,
            )
            when (val result = interceptor.intercept(context)) {
                RouteInterceptor.Result.Proceed -> Unit
                is RouteInterceptor.Result.Redirect -> {
                    currentTarget = result.route
                }
                RouteInterceptor.Result.Cancel -> return null
            }
        }
        return currentTarget
    }
}

val LocalNavigator = staticCompositionLocalOf<Navigator> {
    error("Navigator 未提供。请确保界面位于 AppNavHost 内部。")
}

@Composable
fun currentNavigator(): Navigator = LocalNavigator.current
