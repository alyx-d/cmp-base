package com.dicek.app.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/**
 * 业务模块路由注册契约。
 *
 * 每个功能模块实现一个 [RouteFeature]，集中声明：
 * 1. [registerSerializers]：向 `NavKey` 多态模块注册本模块的 `@Serializable` 路由（用于状态恢复）。
 * 2. [registerEntries]：向 Navigation 3 的 [EntryProviderScope] 注册路由对应的 Composable 页面。
 */
interface RouteFeature {
    fun PolymorphicModuleBuilder<NavKey>.registerSerializers() {}

    fun EntryProviderScope<NavKey>.registerEntries(navigator: Navigator)
}

/**
 * 路由注册中心：聚合所有 [RouteFeature] 与 [RouteInterceptor]，统一生成
 * [SavedStateConfiguration] 和 [NavEntry] 提供器。
 */
class RouteRegistry(
    private val features: List<RouteFeature>,
    val interceptors: List<RouteInterceptor> = emptyList(),
) {
    val savedStateConfiguration: SavedStateConfiguration by lazy {
        val module = SerializersModule {
            polymorphic(NavKey::class) {
                features.forEach { feature ->
                    with(feature) { registerSerializers() }
                }
            }
        }
        SavedStateConfiguration {
            serializersModule = module
        }
    }

    fun buildEntryProvider(navigator: Navigator): (NavKey) -> NavEntry<NavKey> =
        entryProvider {
            features.forEach { feature ->
                with(feature) { registerEntries(navigator) }
            }
        }
}
