package com.dicek.app.storage

import platform.Foundation.NSUserDefaults

actual fun createPlatformStorage(name: String): KeyValueStorage =
    IosUserDefaultsStorage(
        defaults = NSUserDefaults(suiteName = name),
    )

private class IosUserDefaultsStorage(
    private val defaults: NSUserDefaults,
) : KeyValueStorage {
    override fun getString(key: String, defaultValue: String?): String? =
        defaults.stringForKey(key) ?: defaultValue

    override fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = key)
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        if (contains(key)) defaults.boolForKey(key) else defaultValue

    override fun putBoolean(key: String, value: Boolean) {
        defaults.setBool(value, forKey = key)
    }

    override fun getInt(key: String, defaultValue: Int): Int =
        if (contains(key)) defaults.integerForKey(key).toInt() else defaultValue

    override fun putInt(key: String, value: Int) {
        defaults.setInteger(value.toLong(), forKey = key)
    }

    override fun remove(key: String) {
        defaults.removeObjectForKey(key)
    }

    override fun clear() {
        val keys = defaults.dictionaryRepresentation().keys
        for (key in keys) {
            if (key is String) {
                defaults.removeObjectForKey(key)
            }
        }
    }

    override fun contains(key: String): Boolean =
        defaults.objectForKey(key) != null
}
