package com.dicek.app.storage

/**
 * 跨平台轻量级键值对（KV）持久化接口。
 *
 * 用于存储用户偏好（主题模式、配色、语言）、轻量会话状态（登录标识）及开关标记。
 * 默认由各端原生实现（Android SharedPreferences / iOS NSUserDefaults /
 * Desktop Preferences / Web localStorage），也可传入 [InMemoryKeyValueStorage] 用于预览或单测。
 */
interface KeyValueStorage {
    fun getString(key: String, defaultValue: String? = null): String?
    fun putString(key: String, value: String)

    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean
    fun putBoolean(key: String, value: Boolean)

    fun getInt(key: String, defaultValue: Int = 0): Int
    fun putInt(key: String, value: Int)

    fun remove(key: String)
    fun clear()
    operator fun contains(key: String): Boolean
}

/**
 * 基于内存 Map 的实现，适用于 Compose Preview、单元测试或无宿主上下文时的降级方案。
 */
class InMemoryKeyValueStorage : KeyValueStorage {
    private val map = mutableMapOf<String, Any>()

    override fun getString(key: String, defaultValue: String?): String? =
        map[key] as? String ?: defaultValue

    override fun putString(key: String, value: String) {
        map[key] = value
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        map[key] as? Boolean ?: defaultValue

    override fun putBoolean(key: String, value: Boolean) {
        map[key] = value
    }

    override fun getInt(key: String, defaultValue: Int): Int =
        map[key] as? Int ?: defaultValue

    override fun putInt(key: String, value: Int) {
        map[key] = value
    }

    override fun remove(key: String) {
        map.remove(key)
    }

    override fun clear() {
        map.clear()
    }

    override fun contains(key: String): Boolean = key in map
}

/** 创建当前平台的默认持久化存储实例。 */
expect fun createPlatformStorage(name: String = "cmp_app_prefs"): KeyValueStorage
