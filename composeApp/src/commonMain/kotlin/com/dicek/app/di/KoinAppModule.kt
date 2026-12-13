package com.dicek.app.di

import com.dicek.app.coroutines.AppDispatchers
import com.dicek.app.coroutines.DefaultAppDispatchers
import com.dicek.app.features.auth.AuthFeature
import com.dicek.app.features.auth.AuthInterceptor
import com.dicek.app.features.auth.AuthSession
import com.dicek.app.features.detail.DetailFeature
import com.dicek.app.features.form.FormFeature
import com.dicek.app.features.home.HomeFeature
import com.dicek.app.features.logging.LogViewerFeature
import com.dicek.app.features.settings.SettingsFeature
import com.dicek.app.feedback.FeedbackController
import com.dicek.app.i18n.LanguageController
import com.dicek.app.logging.AppLogger
import com.dicek.app.navigation.LoggingRouteInterceptor
import com.dicek.app.navigation.RouteRegistry
import com.dicek.app.network.NetworkConfig
import com.dicek.app.network.createAppHttpClient
import com.dicek.app.storage.KeyValueStorage
import com.dicek.app.storage.createPlatformStorage
import com.dicek.app.theme.PersistentThemeStorage
import com.dicek.app.theme.ThemeController
import com.dicek.app.theme.createThemeController
import io.ktor.client.HttpClient
import io.ktor.client.plugins.logging.LogLevel as KtorLogLevel
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.KoinApplication
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

/**
 * Koin 注解驱动的根装配模块，通过 Koin Compiler Plugin 在编译期生成与校验依赖图。
 *
 * 各业务模块中的 `@KoinViewModel` / `@Factory` / `@Single` 会被 [ComponentScan] 自动扫描注册。
 */
@Module
@ComponentScan("com.dicek.app")
class KoinAppModule {
    @Single
    fun provideEnvironment(): AppEnvironment = defaultAppEnvironment()

    @Single
    fun provideDispatchers(): AppDispatchers = DefaultAppDispatchers

    @Single
    fun provideStorage(): KeyValueStorage = createPlatformStorage()

    @Single
    fun provideThemeController(storage: KeyValueStorage): ThemeController =
        createThemeController(storage = PersistentThemeStorage(storage))

    @Single
    fun provideLanguageController(storage: KeyValueStorage): LanguageController =
        LanguageController(storage = storage)

    @Single
    fun provideFeedbackController(): FeedbackController = FeedbackController()

    @Single
    fun provideAuthSession(storage: KeyValueStorage): AuthSession =
        AuthSession(storage = storage)

    @Single
    fun provideHttpClient(
        environment: AppEnvironment,
        authSession: AuthSession,
    ): HttpClient {
        AppLogger.setMinLevel(environment.minLogLevel)
        return createAppHttpClient(
            config = NetworkConfig(
                baseUrl = environment.apiBaseUrl,
                logLevel = if (environment.enableDebugTools) KtorLogLevel.INFO else KtorLogLevel.NONE,
                defaultHeaders = {
                    authSession.username?.let { mapOf("X-User" to it) } ?: emptyMap()
                },
            ),
        )
    }

    @Single
    fun provideRouteRegistry(
        environment: AppEnvironment,
        authSession: AuthSession,
    ): RouteRegistry {
        val features = buildList {
            add(HomeFeature)
            add(DetailFeature)
            add(FormFeature)
            add(AuthFeature(authSession))
            add(SettingsFeature)
            if (environment.enableDebugTools) {
                add(LogViewerFeature)
            }
        }
        return RouteRegistry(
            features = features,
            interceptors = listOf(
                LoggingRouteInterceptor(),
                AuthInterceptor(authSession),
            ),
        )
    }
}

@KoinApplication(modules = [KoinAppModule::class])
object AppKoinConfiguration
