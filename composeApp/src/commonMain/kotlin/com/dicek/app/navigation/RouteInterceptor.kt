package com.dicek.app.navigation

/**
 * 路由拦截器，用于在真正入栈前统一处理鉴权、埋点、灰度开关、重定向等横切逻辑。
 *
 * 多个拦截器按注册顺序依次执行；任一拦截器返回 [Result.Redirect] 或 [Result.Cancel] 时，
 * 将中断后续流程或改用新路由。
 */
fun interface RouteInterceptor {
    fun intercept(context: NavigationContext): Result

    data class NavigationContext(
        val target: AppRoute,
        val current: AppRoute?,
        val backStackSize: Int,
    )

    sealed interface Result {
        /** 放行当前目标路由，继续执行后续拦截器。 */
        data object Proceed : Result

        /** 重定向到另一个路由（例如未登录时跳转到登录页）。 */
        data class Redirect(val route: AppRoute) : Result

        /** 取消本次导航操作。 */
        data object Cancel : Result
    }
}
