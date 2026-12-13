package com.dicek.app.storage

import com.dicek.app.logging.AppLogger
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny

actual fun createPlatformStorage(name: String): KeyValueStorage =
    if (isLocalStorageAvailable()) {
        WasmLocalStorage(prefix = "$name:")
    } else {
        AppLogger.w("Storage") { "window.localStorage 不可用，降级为内存存储" }
        InMemoryKeyValueStorage()
    }

private fun isLocalStorageAvailable(): Boolean = try {
    val probeKey = "__cmp_storage_probe__"
    browserLocalStorage.setItem(probeKey, "1")
    browserLocalStorage.removeItem(probeKey)
    true
} catch (_: Throwable) {
    false
}

private class WasmLocalStorage(
    private val prefix: String,
) : KeyValueStorage {
    private fun fullKey(key: String): String = "$prefix$key"

    override fun getString(key: String, defaultValue: String?): String? =
        browserLocalStorage.getItem(fullKey(key)) ?: defaultValue

    override fun putString(key: String, value: String) {
        browserLocalStorage.setItem(fullKey(key), value)
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        when (browserLocalStorage.getItem(fullKey(key))) {
            "true" -> true
            "false" -> false
            else -> defaultValue
        }

    override fun putBoolean(key: String, value: Boolean) {
        browserLocalStorage.setItem(fullKey(key), value.toString())
    }

    override fun getInt(key: String, defaultValue: Int): Int =
        browserLocalStorage.getItem(fullKey(key))?.toIntOrNull() ?: defaultValue

    override fun putInt(key: String, value: Int) {
        browserLocalStorage.setItem(fullKey(key), value.toString())
    }

    override fun remove(key: String) {
        browserLocalStorage.removeItem(fullKey(key))
    }

    override fun clear() {
        val count = browserLocalStorage.length
        val keysToRemove = mutableListOf<String>()
        for (i in 0 until count) {
            val k = browserLocalStorage.key(i)
            if (k != null && k.startsWith(prefix)) {
                keysToRemove += k
            }
        }
        keysToRemove.forEach { browserLocalStorage.removeItem(it) }
    }

    override fun contains(key: String): Boolean =
        browserLocalStorage.getItem(fullKey(key)) != null
}

@OptIn(ExperimentalWasmJsInterop::class)
private external interface BrowserStorage : JsAny {
    val length: Int
    fun getItem(key: String): String?
    fun setItem(key: String, value: String)
    fun removeItem(key: String)
    fun key(index: Int): String?
}

@OptIn(ExperimentalWasmJsInterop::class)
private val browserLocalStorage: BrowserStorage = js("window.localStorage")
