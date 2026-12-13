package com.dicek.app.logging

actual fun currentTimeMillis(): Long = System.currentTimeMillis()

actual fun createPlatformLogSink(
    minLevel: LogLevel,
    formatter: LogFormatter,
): LogSink = DesktopLogSink(minLevel, formatter)

private class DesktopLogSink(
    override val minLevel: LogLevel,
    private val formatter: LogFormatter,
) : LogSink {
    override fun emit(event: LogEvent) {
        val text = formatter.format(event)
        if (event.level.priority >= LogLevel.ERROR.priority) {
            System.err.println(text)
        } else {
            println(text)
        }
    }
}
