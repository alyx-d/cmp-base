package com.dicek.app.network

import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException

/**
 * 统一应用错误模型，屏蔽底层网络/序列化异常细节。
 */
sealed interface AppError {
    val userMessage: String

    data class Network(
        override val userMessage: String = "网络连接异常，请稍后重试",
        val cause: Throwable? = null,
    ) : AppError

    data class Http(
        val statusCode: Int,
        override val userMessage: String,
        val rawBody: String? = null,
    ) : AppError

    data class Serialization(
        override val userMessage: String = "数据解析失败",
        val cause: Throwable? = null,
    ) : AppError

    data class Business(
        val code: String,
        override val userMessage: String,
    ) : AppError

    data class Unknown(
        override val userMessage: String = "未知错误",
        val cause: Throwable? = null,
    ) : AppError
}

/**
 * 统一结果容器，替代直接向上抛出异常。
 */
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>

    val isSuccess: Boolean
        get() = this is Success

    fun getOrNull(): T? = (this as? Success)?.data
}

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Failure -> this
}

inline fun <T, R> AppResult<T>.flatMap(transform: (T) -> AppResult<R>): AppResult<R> = when (this) {
    is AppResult.Success -> transform(data)
    is AppResult.Failure -> this
}

inline fun <T> AppResult<T>.onSuccess(action: (T) -> Unit): AppResult<T> {
    if (this is AppResult.Success) action(data)
    return this
}

inline fun <T> AppResult<T>.onFailure(action: (AppError) -> Unit): AppResult<T> {
    if (this is AppResult.Failure) action(error)
    return this
}

inline fun <T, R> AppResult<T>.fold(
    onSuccess: (T) -> R,
    onFailure: (AppError) -> R,
): R = when (this) {
    is AppResult.Success -> onSuccess(data)
    is AppResult.Failure -> onFailure(error)
}

/**
 * 安全执行网络请求并映射为 [AppResult]，确保透传协程取消信号 [CancellationException]。
 */
suspend inline fun <T> safeApiCall(crossinline block: suspend () -> T): AppResult<T> = try {
    AppResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: ResponseException) {
    val status = e.response.status.value
    val body = runCatching { e.response.bodyAsText() }.getOrNull()
    AppResult.Failure(
        AppError.Http(
            statusCode = status,
            userMessage = "请求失败 ($status)",
            rawBody = body,
        ),
    )
} catch (e: HttpRequestTimeoutException) {
    AppResult.Failure(AppError.Network(userMessage = "请求超时，请检查网络", cause = e))
} catch (e: SerializationException) {
    AppResult.Failure(AppError.Serialization(cause = e))
} catch (e: Throwable) {
    AppResult.Failure(AppError.Network(userMessage = e.message ?: "网络连接失败", cause = e))
}
