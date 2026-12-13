package com.dicek.app

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.dicek.app.architecture.UiState
import com.dicek.app.architecture.toUiState
import com.dicek.app.di.AppEnvironment
import com.dicek.app.di.AppKoinConfiguration
import com.dicek.app.di.KoinAppModule
import com.dicek.app.features.auth.AuthInterceptor
import com.dicek.app.features.auth.AuthSession
import com.dicek.app.features.auth.LoginRoute
import com.dicek.app.features.auth.ProfileRoute
import com.dicek.app.features.detail.DetailRoute
import com.dicek.app.features.home.HomeRoute
import com.dicek.app.feedback.FeedbackController
import com.dicek.app.i18n.AppLanguage
import com.dicek.app.i18n.EnStrings
import com.dicek.app.i18n.LanguageController
import com.dicek.app.i18n.ZhStrings
import com.dicek.app.logging.AppLogger
import com.dicek.app.logging.DefaultLogFormatter
import com.dicek.app.logging.InMemoryLogSink
import com.dicek.app.logging.LogEvent
import com.dicek.app.logging.LogLevel
import com.dicek.app.navigation.Navigator
import com.dicek.app.navigation.RouteRegistry
import com.dicek.app.network.AppError
import com.dicek.app.network.AppResult
import com.dicek.app.network.map
import com.dicek.app.storage.InMemoryKeyValueStorage
import com.dicek.app.storage.KeyValueStorage
import com.dicek.app.theme.PersistentThemeStorage
import com.dicek.app.theme.ThemeAppearance
import com.dicek.app.theme.ThemeController
import com.dicek.app.theme.ThemeMode
import com.dicek.app.theme.ThemePalette
import io.ktor.client.HttpClient
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.plugin.module.dsl.withConfiguration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FoundationTest {
    @Test
    fun appResultCombinatorsWork() {
        val success: AppResult<Int> = AppResult.Success(21)
        val doubled = success.map { it * 2 }
        assertTrue(doubled.isSuccess)
        assertEquals(42, doubled.getOrNull())

        val failure: AppResult<Int> = AppResult.Failure(AppError.Business(code = "401", userMessage = "Unauthorized"))
        val mappedFailure = failure.map { it * 2 }
        assertFalse(mappedFailure.isSuccess)
        assertNull(mappedFailure.getOrNull())
        assertEquals("401", (mappedFailure as AppResult.Failure).error.let { (it as AppError.Business).code })
    }

    @Test
    fun themeModeAndPersistentStorageWork() {
        assertEquals(ThemeAppearance.Dark, ThemeMode.System.resolve(systemDark = true))
        assertEquals(ThemeAppearance.Light, ThemeMode.System.resolve(systemDark = false))
        assertEquals(ThemeAppearance.Light, ThemeMode.Light.resolve(systemDark = true))
        assertEquals(ThemeAppearance.Dark, ThemeMode.Dark.resolve(systemDark = false))

        val kv = InMemoryKeyValueStorage()
        val themeStorage = PersistentThemeStorage(kv)
        val controller = ThemeController(storage = themeStorage)
        controller.select(ThemeMode.Dark)
        controller.selectPalette(ThemePalette.Ocean)

        assertEquals("dark", themeStorage.loadModeId())
        assertEquals("ocean", themeStorage.loadPaletteId())
    }

    @Test
    fun inMemoryLogSinkRespectsCapacityAndFormatting() {
        val sink = InMemoryLogSink(maxCapacity = 2, minLevel = LogLevel.INFO)
        sink.emit(LogEvent(timestampMillis = 1_000L, level = LogLevel.DEBUG, tag = "T", message = "ignored"))
        sink.emit(LogEvent(timestampMillis = 2_000L, level = LogLevel.INFO, tag = "T", message = "first"))
        sink.emit(LogEvent(timestampMillis = 3_000L, level = LogLevel.WARN, tag = "T", message = "second"))
        sink.emit(
            LogEvent(
                timestampMillis = 4_000L,
                level = LogLevel.ERROR,
                tag = "Net",
                message = "third",
                metadata = mapOf("status" to "500"),
            ),
        )

        assertEquals(2, sink.events.size)
        assertEquals("second", sink.events[0].message)
        assertEquals("third", sink.events[1].message)

        val formatted = DefaultLogFormatter().format(sink.events[1])
        assertTrue(formatted.contains("[E/Net] third {status=500}"))
    }

    @Test
    fun uiStateAndFeedbackControllerWork() {
        val successState = AppResult.Success("ok").toUiState()
        assertEquals(UiState.Content("ok"), successState)

        val error = AppError.Network("timeout")
        val errorState = AppResult.Failure(error).toUiState()
        assertEquals(UiState.Error(error), errorState)

        val feedback = FeedbackController()
        assertFalse(feedback.isLoading)
        feedback.showLoading()
        assertTrue(feedback.isLoading)
        feedback.hideLoading()
        assertFalse(feedback.isLoading)
    }

    @Test
    fun navigatorAuthInterceptorAndBackStackWork() {
        val storage = InMemoryKeyValueStorage()
        val session = AuthSession(storage)
        val backStack = NavBackStack<NavKey>(HomeRoute)
        val navigator = Navigator(
            backStack = backStack,
            interceptors = listOf(AuthInterceptor(session)),
        )

        assertFalse(navigator.canGoBack)
        assertFalse(navigator.pop())

        // 未登录访问受保护路由，应被重定向到 LoginRoute
        navigator.navigate(ProfileRoute)
        assertEquals(LoginRoute(redirectTo = ProfileRoute), navigator.currentRoute)

        // 登录后替换栈顶，直接进入 ProfileRoute
        session.login("Tester")
        navigator.replaceTop(ProfileRoute)
        assertEquals(ProfileRoute, navigator.currentRoute)

        // 继续入栈 DetailRoute，再 popUpTo 回到 HomeRoute
        navigator.navigate(DetailRoute(itemId = "1", title = "Detail"))
        assertEquals(3, navigator.entries.size)
        assertTrue(navigator.popUpTo { it is HomeRoute })
        assertEquals(listOf(HomeRoute), navigator.entries)
    }

    @Test
    fun koinConfigurationResolvesCoreGraphWithTestOverrides() {
        val app = koinApplication {
            withConfiguration<AppKoinConfiguration>()
            modules(
                module {
                    single { AppEnvironment.Prod }
                    single<KeyValueStorage> { InMemoryKeyValueStorage() }
                },
            )
        }
        try {
            val koin = app.koin
            val env = koin.get<AppEnvironment>()
            val httpClient = koin.get<HttpClient>()
            val registry = koin.get<RouteRegistry>()

            assertEquals("prod", env.name)
            assertEquals(LogLevel.WARN, AppLogger.minLevel)
            assertTrue(httpClient.toString().isNotEmpty())
            assertTrue(registry.interceptors.isNotEmpty())

            val detail = DetailRoute(itemId = "item-1", title = "详情测试 #1", depth = 2)
            val encoded = registry.encodeUrl(detail)
            assertEquals(detail, registry.decodeUrl("#$encoded"))
            assertEquals(HomeRoute, registry.decodeUrl("#/"))
            assertEquals("详情测试 #1", registry.titleFor(detail, ZhStrings))
            assertEquals("Settings & BackStack", registry.titleFor(com.dicek.app.features.settings.SettingsRoute, EnStrings))

            val langController = LanguageController(storage = koin.get())
            assertEquals(AppLanguage.System, langController.language)
            langController.select(AppLanguage.En)
            assertEquals(AppLanguage.En, LanguageController(storage = koin.get()).language)
        } finally {
            app.close()
            AppLogger.setMinLevel(LogLevel.VERBOSE)
        }
    }
}
