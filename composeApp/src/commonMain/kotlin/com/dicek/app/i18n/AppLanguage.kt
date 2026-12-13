package com.dicek.app.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.dicek.app.storage.InMemoryKeyValueStorage
import com.dicek.app.storage.KeyValueStorage

enum class AppLanguage(
    val id: String,
    val languageTag: String?,
) {
    System(id = "system", languageTag = null),
    Zh(id = "zh", languageTag = "zh"),
    En(id = "en", languageTag = "en"),
    ;

    companion object {
        fun fromId(id: String?): AppLanguage =
            entries.firstOrNull { it.id == id } ?: System
    }
}

/**
 * 应用语言控制器，通过 [KeyValueStorage] 持久化用户选择的语言偏好。
 */
@Stable
class LanguageController(
    private val storage: KeyValueStorage = InMemoryKeyValueStorage(),
) {
    var language by mutableStateOf(AppLanguage.fromId(storage.getString(KEY_LANGUAGE)))
        private set

    fun select(language: AppLanguage) {
        this.language = language
        storage.putString(KEY_LANGUAGE, language.id)
    }

    private companion object {
        const val KEY_LANGUAGE = "app_language"
    }
}

val LocalLanguageController = staticCompositionLocalOf<LanguageController> {
    error("LanguageController 未提供。请确保界面位于 App 内部。")
}

/**
 * 在各端同步应用语言环境并触发资源子树重组。
 */
@Composable
expect fun ProvideAppLocale(
    language: AppLanguage,
    content: @Composable () -> Unit,
)
