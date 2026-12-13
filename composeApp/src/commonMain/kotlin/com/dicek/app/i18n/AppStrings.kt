package com.dicek.app.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLocale

/**
 * 跨全平台零重启即时切换的强类型文案表。
 *
 * 配合 `staticCompositionLocalOf` 与 `@Immutable`，日常渲染无额外订阅开销，
 * 切换语言时保留所有页面 `remember` 状态与导航栈。
 */
@Immutable
data class AppStrings(
    val appTitle: String,
    val runningPlatform: (String) -> String,
    val clickCount: (Int) -> String,
    val tapPlusOne: String,
    val navDemoSection: String,
    val navDetail: String,
    val navProfile: String,
    val navSettings: String,
    val navDialog: String,
    val navLogs: String,
    val navForm: String,
    val settingsTitle: String,
    val back: String,
    val languageLabel: String,
    val languageSystem: String,
    val languageZh: String,
    val languageEn: String,
)

val ZhStrings = AppStrings(
    appTitle = "Compose Multiplatform",
    runningPlatform = { "运行平台：$it" },
    clickCount = { "已点击 $it 次" },
    tapPlusOne = "点我 +1",
    navDemoSection = "Navigation 3 可扩展路由演示",
    navDetail = "参数路由 (Detail)",
    navProfile = "鉴权拦截 (Profile)",
    navSettings = "设置与路由栈",
    navDialog = "Dialog 路由",
    navLogs = "日志面板 (LogViewer)",
    navForm = "输入框示例 (Form)",
    settingsTitle = "设置与路由栈检查",
    back = "返回",
    languageLabel = "应用语言",
    languageSystem = "跟随系统",
    languageZh = "简体中文",
    languageEn = "English",
)

val EnStrings = AppStrings(
    appTitle = "Compose Multiplatform",
    runningPlatform = { "Platform: $it" },
    clickCount = { "Clicked $it times" },
    tapPlusOne = "Tap +1",
    navDemoSection = "Navigation 3 Extensible Routing",
    navDetail = "Parameterized (Detail)",
    navProfile = "Auth Guard (Profile)",
    navSettings = "Settings & BackStack",
    navDialog = "Dialog Route",
    navLogs = "Log Viewer",
    navForm = "Form Input Demo",
    settingsTitle = "Settings & BackStack",
    back = "Back",
    languageLabel = "Language",
    languageSystem = "System",
    languageZh = "简体中文",
    languageEn = "English",
)

fun resolveAppStrings(
    language: AppLanguage,
    systemLanguageCode: String,
): AppStrings = when (language) {
    AppLanguage.Zh -> ZhStrings
    AppLanguage.En -> EnStrings
    AppLanguage.System -> if (systemLanguageCode.startsWith("zh", ignoreCase = true)) {
        ZhStrings
    } else {
        EnStrings
    }
}

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { ZhStrings }

@Composable
fun appStrings(): AppStrings = LocalAppStrings.current

@Composable
fun currentSystemLanguageCode(): String = LocalLocale.current.language
