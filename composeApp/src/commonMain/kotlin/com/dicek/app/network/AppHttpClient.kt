package com.dicek.app.network

import com.dicek.app.logging.AppLogger
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * 网络客户端配置，支持多环境 BaseURL、动态请求头（如 Token）、超时与日志级别。
 */
data class NetworkConfig(
    val baseUrl: String = "",
    val connectTimeoutMillis: Long = 10_000L,
    val requestTimeoutMillis: Long = 15_000L,
    val socketTimeoutMillis: Long = 15_000L,
    val logLevel: LogLevel = LogLevel.INFO,
    val defaultHeaders: () -> Map<String, String> = { emptyMap() },
    val json: Json = defaultNetworkJson(),
)

fun defaultNetworkJson(): Json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
}

/**
 * 统一创建配置好的 Ktor [HttpClient]，自动装配：
 * - [ContentNegotiation]（`kotlinx.serialization.json`）
 * - [HttpTimeout]
 * - [DefaultRequest]（BaseURL + 动态请求头）
 * - [Logging]（桥接到 [AppLogger]，可在应用内日志面板查看）
 * - `expectSuccess = true`（非 2xx 响应自动转为 [io.ktor.client.plugins.ResponseException]，配合 [safeApiCall] 映射为 [AppError.Http]）
 */
fun createAppHttpClient(
    config: NetworkConfig = NetworkConfig(),
    extraConfig: HttpClientConfig<*>.() -> Unit = {},
): HttpClient = createPlatformHttpClient {
    expectSuccess = true

    install(ContentNegotiation) {
        json(config.json)
    }

    install(HttpTimeout) {
        connectTimeoutMillis = config.connectTimeoutMillis
        requestTimeoutMillis = config.requestTimeoutMillis
        socketTimeoutMillis = config.socketTimeoutMillis
    }

    install(DefaultRequest) {
        if (config.baseUrl.isNotBlank()) {
            url(config.baseUrl)
        }
        contentType(ContentType.Application.Json)
        config.defaultHeaders().forEach { (key, value) ->
            header(key, value)
        }
    }

    install(Logging) {
        level = config.logLevel
        logger = AppHttpLogger
    }

    extraConfig()
}

private object AppHttpLogger : Logger {
    private val tagLogger = AppLogger.tag("Http")

    override fun log(message: String) {
        tagLogger.d { message }
    }
}

/** 由各平台提供原生引擎（OkHttp / Darwin / Js）的 [HttpClient] 工厂。 */
expect fun createPlatformHttpClient(block: HttpClientConfig<*>.() -> Unit): HttpClient
