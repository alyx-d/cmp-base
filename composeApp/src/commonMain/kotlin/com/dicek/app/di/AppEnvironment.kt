package com.dicek.app.di

import com.dicek.app.logging.LogLevel

/**
 * 应用运行环境配置，集中管理接口地址、日志级别与调试开关。
 */
data class AppEnvironment(
    val name: String,
    val apiBaseUrl: String,
    val minLogLevel: LogLevel,
    val enableDebugTools: Boolean,
) {
    companion object {
        val Dev = AppEnvironment(
            name = "dev",
            apiBaseUrl = "https://dev-api.example.com/",
            minLogLevel = LogLevel.VERBOSE,
            enableDebugTools = true,
        )

        val Staging = AppEnvironment(
            name = "staging",
            apiBaseUrl = "https://staging-api.example.com/",
            minLogLevel = LogLevel.INFO,
            enableDebugTools = true,
        )

        val Prod = AppEnvironment(
            name = "prod",
            apiBaseUrl = "https://api.example.com/",
            minLogLevel = LogLevel.WARN,
            enableDebugTools = false,
        )
    }
}
