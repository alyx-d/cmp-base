package com.dicek.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.dicek.app.i18n.AppStrings
import kotlin.js.ExperimentalWasmJsInterop

actual fun readInitialBrowserUrl(): String? =
    getWindowLocationHash().takeIf { it.isNotBlank() }

@Composable
actual fun BrowserHistorySync(
    registry: RouteRegistry,
    navigator: Navigator,
    startRoute: AppRoute,
    strings: AppStrings,
) {
    var syncingFromBrowser by remember { mutableStateOf(false) }
    var initialized by remember { mutableStateOf(false) }
    val currentEntries = navigator.entries
    val topRoute = navigator.currentRoute

    // 同步浏览器标签页标题（路由或语言切换时实时更新）
    LaunchedEffect(topRoute, strings) {
        val route = topRoute ?: return@LaunchedEffect
        val pageTitle = registry.titleFor(route, strings)
        val fullTitle = when {
            pageTitle == null || pageTitle == strings.appTitle -> strings.appTitle
            else -> "$pageTitle · ${strings.appTitle}"
        }
        setDocumentTitle(fullTitle)
    }

    // 应用内栈变化 -> 同步到浏览器地址栏与 History
    LaunchedEffect(currentEntries) {
        if (syncingFromBrowser) {
            syncingFromBrowser = false
            return@LaunchedEffect
        }
        val route = navigator.currentRoute ?: return@LaunchedEffect
        val encodedPath = registry.encodeUrl(route) ?: return@LaunchedEffect
        val targetHash = "#$encodedPath"
        val currentHash = getWindowLocationHash()

        if (!initialized) {
            initialized = true
            if (currentHash.isBlank() || currentHash != targetHash) {
                replaceBrowserHash(targetHash)
            }
            return@LaunchedEffect
        }

        if (currentHash != targetHash) {
            pushBrowserHash(targetHash)
        }
    }

    // 浏览器前进/后退或手动修改 Hash -> 同步回应用内栈
    DisposableEffect(registry, navigator, startRoute) {
        val listenerId = registerBrowserPopListener { newHash ->
            val decoded = registry.decodeUrl(newHash) ?: startRoute
            val resolved = registry.resolveWithInterceptors(
                initial = decoded,
                current = navigator.currentRoute,
                backStackSize = navigator.entries.size,
            ) ?: return@registerBrowserPopListener

            if (resolved != navigator.currentRoute) {
                syncingFromBrowser = true
                if (resolved == startRoute) {
                    navigator.syncFromBrowser(listOf(startRoute))
                } else {
                    navigator.syncFromBrowser(listOf(startRoute, resolved))
                }
            }
        }
        onDispose {
            unregisterBrowserPopListener(listenerId)
        }
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun getWindowLocationHash(): String = js("window.location.hash || ''")

@OptIn(ExperimentalWasmJsInterop::class)
private fun setDocumentTitle(title: String): Unit =
    js("document.title = title")

@OptIn(ExperimentalWasmJsInterop::class)
private fun pushBrowserHash(hash: String): Unit =
    js("window.history.pushState(null, '', hash)")

@OptIn(ExperimentalWasmJsInterop::class)
private fun replaceBrowserHash(hash: String): Unit =
    js("window.history.replaceState(null, '', hash)")

@OptIn(ExperimentalWasmJsInterop::class)
private fun registerBrowserPopListener(onHashChange: (String) -> Unit): Int = js(
    """
    (function() {
        var handler = function() { onHashChange(window.location.hash || ''); };
        window.__cmpPopHandlers = window.__cmpPopHandlers || {};
        window.__cmpPopSeq = (window.__cmpPopSeq || 0) + 1;
        var id = window.__cmpPopSeq;
        window.__cmpPopHandlers[id] = handler;
        window.addEventListener('popstate', handler);
        window.addEventListener('hashchange', handler);
        return id;
    })()
    """,
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun unregisterBrowserPopListener(id: Int): Unit = js(
    """
    (function() {
        if (!window.__cmpPopHandlers) return;
        var handler = window.__cmpPopHandlers[id];
        if (handler) {
            window.removeEventListener('popstate', handler);
            window.removeEventListener('hashchange', handler);
            delete window.__cmpPopHandlers[id];
        }
    })()
    """,
)
