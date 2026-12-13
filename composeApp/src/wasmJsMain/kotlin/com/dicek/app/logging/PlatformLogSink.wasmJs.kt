package com.dicek.app.logging

import kotlin.js.ExperimentalWasmJsInterop

actual fun currentTimeMillis(): Long = jsDateNow().toLong()

actual fun createPlatformLogSink(
    minLevel: LogLevel,
    formatter: LogFormatter,
): LogSink = WasmJsLogSink(minLevel, formatter)

private class WasmJsLogSink(
    override val minLevel: LogLevel,
    private val formatter: LogFormatter,
) : LogSink {
    override fun emit(event: LogEvent) {
        val text = formatter.format(event)
        when (event.level) {
            LogLevel.VERBOSE, LogLevel.DEBUG -> consoleDebug(text)
            LogLevel.INFO -> consoleInfo(text)
            LogLevel.WARN -> consoleWarn(text)
            LogLevel.ERROR -> consoleError(text)
        }
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun jsDateNow(): Double = js("Date.now()")

@OptIn(ExperimentalWasmJsInterop::class)
private fun consoleDebug(message: String): Unit = js("console.debug(message)")

@OptIn(ExperimentalWasmJsInterop::class)
private fun consoleInfo(message: String): Unit = js("console.info(message)")

@OptIn(ExperimentalWasmJsInterop::class)
private fun consoleWarn(message: String): Unit = js("console.warn(message)")

@OptIn(ExperimentalWasmJsInterop::class)
private fun consoleError(message: String): Unit = js("console.error(message)")
