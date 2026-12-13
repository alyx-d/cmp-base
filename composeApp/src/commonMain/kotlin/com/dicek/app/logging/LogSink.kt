package com.dicek.app.logging

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * 日志输出目标（Sink）接口。
 *
 * 通过实现 [LogSink] 并调用 [AppLogger.install]，可零侵入地扩展任意输出渠道：
 * - 平台原生控制台（Logcat / NSLog / stdout / Browser Console）
 * - 内存环形缓冲区（[InMemoryLogSink]，用于应用内调试面板或崩溃上下文附带）
 * - 本地文件持久化、远端日志/崩溃上报（Crashlytics / Sentry / 自建服务端）
 */
interface LogSink {
    val minLevel: LogLevel
        get() = LogLevel.VERBOSE

    fun isEnabled(event: LogEvent): Boolean =
        event.level.priority >= minLevel.priority

    fun emit(event: LogEvent)
}

/**
 * 内存环形缓冲区 Sink，保留最近 [maxCapacity] 条日志，并提供 Compose 可观察列表供调试界面实时展示。
 */
class InMemoryLogSink(
    private val maxCapacity: Int = 200,
    override val minLevel: LogLevel = LogLevel.VERBOSE,
) : LogSink {
    private val buffer = ArrayDeque<LogEvent>(maxCapacity)

    var events by mutableStateOf<List<LogEvent>>(emptyList())
        private set

    override fun emit(event: LogEvent) {
        if (!isEnabled(event)) return
        if (buffer.size >= maxCapacity) {
            buffer.removeFirst()
        }
        buffer.addLast(event)
        events = buffer.toList()
    }

    fun clear() {
        buffer.clear()
        events = emptyList()
    }
}

/**
 * 过滤包装器：按自定义条件（如 Tag 前缀、最低级别）过滤后转发给下游 [delegate]。
 */
class FilteredLogSink(
    private val delegate: LogSink,
    override val minLevel: LogLevel = LogLevel.VERBOSE,
    private val predicate: (LogEvent) -> Boolean = { true },
) : LogSink {
    override fun emit(event: LogEvent) {
        if (isEnabled(event) && predicate(event)) {
            delegate.emit(event)
        }
    }
}

/** 创建当前平台的原生控制台输出 Sink。 */
expect fun createPlatformLogSink(
    minLevel: LogLevel = LogLevel.VERBOSE,
    formatter: LogFormatter = DefaultLogFormatter(),
): LogSink
