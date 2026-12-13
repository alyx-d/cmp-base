package com.dicek.app.storage

import android.content.Context
import android.content.SharedPreferences
import com.dicek.app.logging.AppLogger

private var appContext: Context? = null

/**
 * 在 [android.app.Activity] 或 [android.app.Application] 启动时注入应用上下文，
 * 以启用基于 [SharedPreferences] 的持久化存储；未注入时自动降级为内存存储（如 Preview）。
 */
fun initPlatformStorage(context: Context) {
    appContext = context.applicationContext
}

actual fun createPlatformStorage(name: String): KeyValueStorage {
    val context = appContext
    if (context == null) {
        AppLogger.w("Storage") { "Android Context 未初始化，降级为内存存储" }
        return InMemoryKeyValueStorage()
    }
    val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
    return AndroidSharedPreferencesStorage(prefs)
}

private class AndroidSharedPreferencesStorage(
    private val prefs: SharedPreferences,
) : KeyValueStorage {
    override fun getString(key: String, defaultValue: String?): String? =
        prefs.getString(key, defaultValue)

    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        prefs.getBoolean(key, defaultValue)

    override fun putBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    override fun getInt(key: String, defaultValue: Int): Int =
        prefs.getInt(key, defaultValue)

    override fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }

    override fun contains(key: String): Boolean = prefs.contains(key)
}
