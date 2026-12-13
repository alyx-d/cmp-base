package com.dicek.app.theme

import com.dicek.app.storage.KeyValueStorage

/**
 * 基于 [KeyValueStorage] 的主题持久化实现。
 */
class PersistentThemeStorage(
    private val storage: KeyValueStorage,
) : ThemeStorage {
    override fun loadModeId(): String? = storage.getString(KEY_THEME_MODE)

    override fun saveModeId(id: String) {
        storage.putString(KEY_THEME_MODE, id)
    }

    override fun loadPaletteId(): String? = storage.getString(KEY_THEME_PALETTE)

    override fun savePaletteId(id: String) {
        storage.putString(KEY_THEME_PALETTE, id)
    }

    private companion object {
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_THEME_PALETTE = "theme_palette"
    }
}
