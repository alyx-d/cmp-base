package com.dicek.app.logging

/**
 * 单条结构化日志事件。
 *
 * 通过 [metadata] 可附加任意业务上下文（例如 `route`、`userId`、`durationMs`），
 * 方便本地控制台格式化输出或远端日志平台检索。
 */
data class LogEvent(
    val timestampMillis: Long,
    val level: LogLevel,
    val tag: String,
    val message: String,
    val throwable: Throwable? = null,
    val metadata: Map<String, String> = emptyMap(),
)

/** 各平台提供当前毫秒时间戳（UTC Epoch）。 */
expect fun currentTimeMillis(): Long
