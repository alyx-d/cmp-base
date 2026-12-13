package com.dicek.app.logging

import android.util.Log

actual fun currentTimeMillis(): Long = System.currentTimeMillis()

actual fun createPlatformLogSink(
    minLevel: LogLevel,
    formatter: LogFormatter,
): LogSink = AndroidLogSink(minLevel, formatter)

private class AndroidLogSink(
    override val minLevel: LogLevel,
    private val formatter: LogFormatter,
) : LogSink {
    override fun emit(event: LogEvent) {
        val text = formatter.format(event)
        when (event.level) {
            LogLevel.VERBOSE -> Log.v(event.tag, text)
            LogLevel.DEBUG -> Log.d(event.tag, text)
            LogLevel.INFO -> Log.i(event.tag, text)
            LogLevel.WARN -> Log.w(event.tag, text)
            LogLevel.ERROR -> Log.e(event.tag, text)
        }
    }
}
