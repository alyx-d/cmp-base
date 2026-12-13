package com.dicek.app.logging

/**
 * 日志级别定义，按严重程度递增排列。
 */
enum class LogLevel(
    val priority: Int,
    val shortLabel: String,
) {
    VERBOSE(priority = 2, shortLabel = "V"),
    DEBUG(priority = 3, shortLabel = "D"),
    INFO(priority = 4, shortLabel = "I"),
    WARN(priority = 5, shortLabel = "W"),
    ERROR(priority = 6, shortLabel = "E"),
}
