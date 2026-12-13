package com.dicek.app.logging

/**
 * 日志格式化器：将 [LogEvent] 转换为可读文本。
 *
 * 可实现自定义格式（例如 JSON 行格式化器供文件落盘或远端上报使用）。
 */
fun interface LogFormatter {
    fun format(event: LogEvent): String
}

/**
 * 默认控制台格式化器，输出形如：
 * `14:26:10.123 [I/Navigation] navigate -> DetailRoute {from=HomeRoute, stack=2}`
 */
class DefaultLogFormatter(
    private val includeTimestamp: Boolean = true,
    private val includeStackTrace: Boolean = true,
) : LogFormatter {
    override fun format(event: LogEvent): String = buildString {
        if (includeTimestamp) {
            append(formatUtcTime(event.timestampMillis))
            append(' ')
        }
        append('[')
        append(event.level.shortLabel)
        append('/')
        append(event.tag)
        append("] ")
        append(event.message)

        if (event.metadata.isNotEmpty()) {
            append(" {")
            event.metadata.entries.forEachIndexed { index, (k, v) ->
                if (index > 0) append(", ")
                append(k)
                append('=')
                append(v)
            }
            append('}')
        }

        val err = event.throwable
        if (includeStackTrace && err != null) {
            append('\n')
            append(err.stackTraceToString().trimEnd())
        }
    }

    private fun formatUtcTime(epochMillis: Long): String {
        val totalSeconds = (epochMillis / 1_000L).coerceAtLeast(0L)
        val millis = (epochMillis % 1_000L).coerceAtLeast(0L)
        val hours = (totalSeconds / 3_600L) % 24L
        val minutes = (totalSeconds / 60L) % 60L
        val seconds = totalSeconds % 60L
        return "${hours.pad2()}:${minutes.pad2()}:${seconds.pad2()}.${millis.pad3()}"
    }

    private fun Long.pad2(): String = if (this < 10) "0$this" else toString()
    private fun Long.pad3(): String = when {
        this < 10 -> "00$this"
        this < 100 -> "0$this"
        else -> toString()
    }
}
