package com.dicek.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.dicek.app.features.auth.AuthFeature
import com.dicek.app.features.auth.AuthInterceptor
import com.dicek.app.features.auth.AuthSession
import com.dicek.app.features.detail.DetailFeature
import com.dicek.app.features.home.HomeFeature
import com.dicek.app.features.home.HomeRoute
import com.dicek.app.features.logging.LogViewerFeature
import com.dicek.app.features.settings.SettingsFeature
import com.dicek.app.feedback.AppFeedbackHost
import com.dicek.app.feedback.FeedbackController
import com.dicek.app.feedback.LocalFeedbackController
import com.dicek.app.navigation.AppNavHost
import com.dicek.app.navigation.LoggingRouteInterceptor
import com.dicek.app.navigation.RouteRegistry
import com.dicek.app.storage.createPlatformStorage
import com.dicek.app.theme.AppTheme
import com.dicek.app.theme.PersistentThemeStorage
import com.dicek.app.theme.rememberThemeController

/**
 * 所有平台共享的 UI 入口。
 *
 * Kotlin 2.4.21 / Compose Multiplatform 1.13.0 / Navigation 3
 */
@Composable
fun App() {
    val storage = remember { createPlatformStorage() }
    val themeController = rememberThemeController(
        storage = remember(storage) { PersistentThemeStorage(storage) },
    )
    val feedbackController = remember { FeedbackController() }

    AppTheme(controller = themeController) {
        val authSession = remember(storage) { AuthSession(storage) }
        val registry = remember(authSession) {
            RouteRegistry(
                features = listOf(
                    HomeFeature,
                    DetailFeature,
                    AuthFeature(authSession),
                    SettingsFeature,
                    LogViewerFeature,
                ),
                interceptors = listOf(
                    LoggingRouteInterceptor(),
                    AuthInterceptor(authSession),
                ),
            )
        }

        CompositionLocalProvider(LocalFeedbackController provides feedbackController) {
            AppFeedbackHost(controller = feedbackController) {
                AppNavHost(
                    registry = registry,
                    startRoute = HomeRoute,
                )
            }
        }
    }
}

/** 各平台自行实现，用于在界面上展示当前运行环境。 */
expect fun platformName(): String
