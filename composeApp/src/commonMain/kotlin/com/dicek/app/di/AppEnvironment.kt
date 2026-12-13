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

        fun fromName(name: String?): AppEnvironment = when (name?.trim()?.lowercase()) {
            "prod", "production", "release" -> Prod
            "staging", "stage", "pre" -> Staging
            else -> Dev
        }
    }
}

/** 按各平台运行时特征（Debug 标记 / JVM 参数 / Info.plist / 域名）自动解析默认环境。 */
expect fun defaultAppEnvironment(): AppEnvironment
