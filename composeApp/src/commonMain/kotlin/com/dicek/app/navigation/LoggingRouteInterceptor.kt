package com.dicek.app.navigation

import com.dicek.app.logging.AppLogger

/**
 * 路由日志拦截器：在每次导航发生时记录来源路由、目标路由及当前栈深度，不阻断导航。
 */
class LoggingRouteInterceptor : RouteInterceptor {
    private val logger = AppLogger.tag("Navigation")

    override fun intercept(context: RouteInterceptor.NavigationContext): RouteInterceptor.Result {
        logger.i(
            metadata = mapOf(
                "from" to (context.current?.let { it::class.simpleName } ?: "none"),
                "to" to (context.target::class.simpleName ?: "unknown"),
                "stackSize" to context.backStackSize.toString(),
            ),
        ) {
            "navigate -> ${context.target}"
        }
        return RouteInterceptor.Result.Proceed
    }
}
