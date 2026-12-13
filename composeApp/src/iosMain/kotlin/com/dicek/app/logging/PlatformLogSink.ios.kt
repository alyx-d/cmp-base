package com.dicek.app.logging

import platform.Foundation.NSDate
import platform.Foundation.NSLog
import platform.Foundation.timeIntervalSince1970

actual fun currentTimeMillis(): Long =
    (NSDate().timeIntervalSince1970 * 1000.0).toLong()

actual fun createPlatformLogSink(
    minLevel: LogLevel,
    formatter: LogFormatter,
): LogSink = IosLogSink(minLevel, formatter)

private class IosLogSink(
    override val minLevel: LogLevel,
    private val formatter: LogFormatter,
) : LogSink {
    override fun emit(event: LogEvent) {
        NSLog("%@", formatter.format(event))
    }
}
