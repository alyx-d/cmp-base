package com.dicek.app.logging

import kotlin.concurrent.Volatile

/**
 * 统一日志门面（Facade）与多 Sink 分发中心。
 *
 * 特点：
 * - 支持全局最低级别 [minLevel] 开关与多 [LogSink] 动态插拔
 * - 提供 [tag] 生成模块专属 [TaggedLogger]，避免在业务代码中重复传 Tag
 * - 支持内联懒求值重载，级别未开启时不构造日志字符串
 */
object AppLogger {
    @Volatile
    var minLevel: LogLevel = LogLevel.VERBOSE
        private set

    private val sinks = mutableListOf<LogSink>()

    /** 内置内存调试 Sink，可直接供应用内日志查看器读取。 */
    val memorySink: InMemoryLogSink = InMemoryLogSink(maxCapacity = 200)

    init {
        sinks += createPlatformLogSink()
        sinks += memorySink
    }

    fun setMinLevel(level: LogLevel) {
        minLevel = level
    }

    fun install(sink: LogSink) {
        if (sink !in sinks) {
            sinks += sink
        }
    }

    fun uninstall(sink: LogSink) {
        sinks.remove(sink)
    }

    fun isLoggable(level: LogLevel): Boolean =
        level.priority >= minLevel.priority

    fun tag(tag: String): TaggedLogger = TaggedLogger(tag)

    fun log(
        level: LogLevel,
        tag: String,
        message: String,
        throwable: Throwable? = null,
        metadata: Map<String, String> = emptyMap(),
    ) {
        if (!isLoggable(level)) return
        val event = LogEvent(
            timestampMillis = currentTimeMillis(),
            level = level,
            tag = tag,
            message = message,
            throwable = throwable,
            metadata = metadata,
        )
        for (sink in sinks) {
            if (sink.isEnabled(event)) {
                sink.emit(event)
            }
        }
    }

    inline fun v(tag: String, metadata: Map<String, String> = emptyMap(), message: () -> String) {
        if (isLoggable(LogLevel.VERBOSE)) log(LogLevel.VERBOSE, tag, message(), metadata = metadata)
    }

    inline fun d(tag: String, metadata: Map<String, String> = emptyMap(), message: () -> String) {
        if (isLoggable(LogLevel.DEBUG)) log(LogLevel.DEBUG, tag, message(), metadata = metadata)
    }

    inline fun i(tag: String, metadata: Map<String, String> = emptyMap(), message: () -> String) {
        if (isLoggable(LogLevel.INFO)) log(LogLevel.INFO, tag, message(), metadata = metadata)
    }

    inline fun w(
        tag: String,
        throwable: Throwable? = null,
        metadata: Map<String, String> = emptyMap(),
        message: () -> String,
    ) {
        if (isLoggable(LogLevel.WARN)) log(LogLevel.WARN, tag, message(), throwable, metadata)
    }

    inline fun e(
        tag: String,
        throwable: Throwable? = null,
        metadata: Map<String, String> = emptyMap(),
        message: () -> String,
    ) {
        if (isLoggable(LogLevel.ERROR)) log(LogLevel.ERROR, tag, message(), throwable, metadata)
    }
}

/**
 * 绑定了固定 Tag 的轻量级 Logger，推荐在各模块/类中作为成员使用。
 */
class TaggedLogger(val tag: String) {
    inline fun v(metadata: Map<String, String> = emptyMap(), message: () -> String) =
        AppLogger.v(tag, metadata, message)

    inline fun d(metadata: Map<String, String> = emptyMap(), message: () -> String) =
        AppLogger.d(tag, metadata, message)

    inline fun i(metadata: Map<String, String> = emptyMap(), message: () -> String) =
        AppLogger.i(tag, metadata, message)

    inline fun w(
        throwable: Throwable? = null,
        metadata: Map<String, String> = emptyMap(),
        message: () -> String,
    ) = AppLogger.w(tag, throwable, metadata, message)

    inline fun e(
        throwable: Throwable? = null,
        metadata: Map<String, String> = emptyMap(),
        message: () -> String,
    ) = AppLogger.e(tag, throwable, metadata, message)
}
