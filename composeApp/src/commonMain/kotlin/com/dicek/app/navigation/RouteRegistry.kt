package com.dicek.app.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.savedstate.serialization.SavedStateConfiguration
import com.dicek.app.i18n.AppStrings
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/**
 * 解析后的轻量 URL 结构（纯 Kotlin 实现，跨全平台可用）。
 */
data class ParsedRouteUrl(
    val path: String,
    val segments: List<String>,
    val query: Map<String, String>,
) {
    companion object {
        fun parse(raw: String): ParsedRouteUrl {
            val cleaned = raw.trim().removePrefix("#")
            val qIndex = cleaned.indexOf('?')
            val rawPath = if (qIndex >= 0) cleaned.substring(0, qIndex) else cleaned
            val normalizedPath = "/" + rawPath.trim('/').ifEmpty { "" }
            val segments = if (normalizedPath == "/") {
                emptyList()
            } else {
                normalizedPath.trim('/').split('/').map(::decodeUrlComponent)
            }
            val query = if (qIndex >= 0 && qIndex + 1 < cleaned.length) {
                cleaned.substring(qIndex + 1)
                    .split('&')
                    .mapNotNull { pair ->
                        if (pair.isBlank()) return@mapNotNull null
                        val eq = pair.indexOf('=')
                        if (eq >= 0) {
                            decodeUrlComponent(pair.substring(0, eq)) to
                                decodeUrlComponent(pair.substring(eq + 1))
                        } else {
                            decodeUrlComponent(pair) to ""
                        }
                    }
                    .toMap()
            } else {
                emptyMap()
            }
            return ParsedRouteUrl(
                path = normalizedPath,
                segments = segments,
                query = query,
            )
        }
    }
}

/** 极简 URL 百分号编码（用于查询参数值）。 */
fun encodeUrlComponent(value: String): String = buildString {
    for (byte in value.encodeToByteArray()) {
        val c = byte.toInt() and 0xFF
        val ch = c.toChar()
        if (ch in 'a'..'z' || ch in 'A'..'Z' || ch in '0'..'9' || ch == '-' || ch == '_' || ch == '.' || ch == '~') {
            append(ch)
        } else {
            append('%')
            append("0123456789ABCDEF"[c ushr 4])
            append("0123456789ABCDEF"[c and 0x0F])
        }
    }
}

fun decodeUrlComponent(value: String): String {
    if ('%' !in value && '+' !in value) return value
    val bytes = ArrayList<Byte>(value.length)
    var i = 0
    while (i < value.length) {
        val ch = value[i]
        when {
            ch == '+' -> {
                bytes.add(' '.code.toByte())
                i++
            }
            ch == '%' && i + 2 < value.length -> {
                val hi = value[i + 1].digitToIntOrNull(16)
                val lo = value[i + 2].digitToIntOrNull(16)
                if (hi != null && lo != null) {
                    bytes.add(((hi shl 4) or lo).toByte())
                    i += 3
                } else {
                    bytes.add(ch.code.toByte())
                    i++
                }
            }
            else -> {
                value.substring(i, i + 1).encodeToByteArray().forEach { bytes.add(it) }
                i++
            }
        }
    }
    return bytes.toByteArray().decodeToString()
}

/**
 * 业务模块路由注册契约。
 *
 * 每个功能模块实现一个 [RouteFeature]，集中声明：
 * 1. [registerSerializers]：向 `NavKey` 多态模块注册本模块的 `@Serializable` 路由（用于状态恢复）。
 * 2. [registerEntries]：向 Navigation 3 的 [EntryProviderScope] 注册路由对应的 Composable 页面。
 * 3. [encodeUrl] / [decodeUrl]：可选声明路由与 Web URL 的双向映射。
 */
interface RouteFeature {
    fun PolymorphicModuleBuilder<NavKey>.registerSerializers() {}

    fun EntryProviderScope<NavKey>.registerEntries(navigator: Navigator)

    fun encodeUrl(route: AppRoute): String? = null

    fun decodeUrl(url: ParsedRouteUrl): AppRoute? = null

    fun titleFor(route: AppRoute, strings: AppStrings): String? = null
}

/**
 * 路由注册中心：聚合所有 [RouteFeature] 与 [RouteInterceptor]，统一生成
 * [SavedStateConfiguration]、[NavEntry] 提供器及 URL 编解码能力。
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

    fun encodeUrl(route: AppRoute): String? =
        features.firstNotNullOfOrNull { it.encodeUrl(route) }

    fun decodeUrl(rawUrl: String): AppRoute? {
        val parsed = ParsedRouteUrl.parse(rawUrl)
        return features.firstNotNullOfOrNull { it.decodeUrl(parsed) }
    }

    fun titleFor(route: AppRoute, strings: AppStrings): String? =
        features.firstNotNullOfOrNull { it.titleFor(route, strings) }

    fun resolveWithInterceptors(
        initial: AppRoute,
        current: AppRoute? = null,
        backStackSize: Int = 1,
    ): AppRoute? {
        var currentTarget = initial
        for (interceptor in interceptors) {
            val context = RouteInterceptor.NavigationContext(
                target = currentTarget,
                current = current,
                backStackSize = backStackSize,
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
