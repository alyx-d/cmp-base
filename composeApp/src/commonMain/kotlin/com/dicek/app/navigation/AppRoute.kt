package com.dicek.app.navigation

import androidx.navigation3.runtime.NavKey

/**
 * 所有应用路由的统一基类接口，继承自 Navigation 3 的 [NavKey]。
 *
 * 采用非 sealed 接口设计，以便未来拆分多个 Gradle Feature 模块时，各模块可独立定义自己的
 * `@Serializable` 路由类型，并通过 [RouteFeature] 向 [RouteRegistry] 注册多态序列化器与页面构建器。
 */
interface AppRoute : NavKey {
    /**
     * 是否需要登录后才能访问；由 [RouteInterceptor] 统一拦截处理。
     */
    val requiresAuth: Boolean
        get() = false
}
