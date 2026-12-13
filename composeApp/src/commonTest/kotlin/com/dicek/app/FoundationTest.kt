package com.dicek.app

import com.dicek.app.architecture.UiState
import com.dicek.app.architecture.toUiState
import com.dicek.app.feedback.FeedbackController
import com.dicek.app.logging.DefaultLogFormatter
import com.dicek.app.logging.InMemoryLogSink
import com.dicek.app.logging.LogEvent
import com.dicek.app.logging.LogLevel
import com.dicek.app.network.AppError
import com.dicek.app.network.AppResult
import com.dicek.app.network.map
import com.dicek.app.storage.InMemoryKeyValueStorage
import com.dicek.app.theme.PersistentThemeStorage
import com.dicek.app.theme.ThemeAppearance
import com.dicek.app.theme.ThemeController
import com.dicek.app.theme.ThemeMode
import com.dicek.app.theme.ThemePalette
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
}
