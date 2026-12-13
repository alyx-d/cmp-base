package com.dicek.app.storage

import java.util.prefs.Preferences

actual fun createPlatformStorage(name: String): KeyValueStorage =
    DesktopPreferencesStorage(
        prefs = Preferences.userRoot().node("com/dicek/app/$name"),
    )

private class DesktopPreferencesStorage(
    private val prefs: Preferences,
) : KeyValueStorage {
    override fun getString(key: String, defaultValue: String?): String? =
        prefs.get(key, defaultValue)

    override fun putString(key: String, value: String) {
        prefs.put(key, value)
        prefs.flush()
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        prefs.getBoolean(key, defaultValue)

    override fun putBoolean(key: String, value: Boolean) {
        prefs.putBoolean(key, value)
        prefs.flush()
    }

    override fun getInt(key: String, defaultValue: Int): Int =
        prefs.getInt(key, defaultValue)

    override fun putInt(key: String, value: Int) {
        prefs.putInt(key, value)
        prefs.flush()
    }

    override fun remove(key: String) {
        prefs.remove(key)
        prefs.flush()
    }

    override fun clear() {
        prefs.clear()
        prefs.flush()
    }

    override fun contains(key: String): Boolean =
        prefs.get(key, null) != null
}
