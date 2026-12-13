package com.dicek.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.dicek.app.di.AppKoinConfiguration
import com.dicek.app.features.home.HomeRoute
import com.dicek.app.feedback.AppFeedbackHost
import com.dicek.app.feedback.FeedbackController
import com.dicek.app.feedback.LocalFeedbackController
import com.dicek.app.i18n.LanguageController
import com.dicek.app.i18n.LocalAppStrings
import com.dicek.app.i18n.LocalLanguageController
import com.dicek.app.i18n.ProvideAppLocale
import com.dicek.app.i18n.currentSystemLanguageCode
import com.dicek.app.i18n.resolveAppStrings
import com.dicek.app.navigation.AppNavHost
import com.dicek.app.navigation.RouteRegistry
import com.dicek.app.theme.AppTheme
import com.dicek.app.theme.ThemeController
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.plugin.module.dsl.koinConfiguration

/**
 * 所有平台共享的 UI 入口。
 *
 * 通过 [KoinApplication] 与 [AppKoinConfiguration] 统一完成依赖注入与编译期装配校验。
 */
@Composable
fun App() {
    KoinApplication(
        configuration = koinConfiguration<AppKoinConfiguration>(),
    ) {
        val themeController = koinInject<ThemeController>()
        val languageController = koinInject<LanguageController>()
        val feedbackController = koinInject<FeedbackController>()
        val routeRegistry = koinInject<RouteRegistry>()
        val strings = resolveAppStrings(
            language = languageController.language,
            systemLanguageCode = currentSystemLanguageCode(),
        )

        CompositionLocalProvider(
            LocalLanguageController provides languageController,
            LocalAppStrings provides strings,
            LocalFeedbackController provides feedbackController,
        ) {
            ProvideAppLocale(language = languageController.language) {
                AppTheme(controller = themeController) {
                    AppFeedbackHost(controller = feedbackController) {
                        AppNavHost(
                            registry = routeRegistry,
                            startRoute = HomeRoute,
                        )
                    }
                }
            }
        }
    }
}

/** 各平台自行实现，用于在界面上展示当前运行环境。 */
expect fun platformName(): String
