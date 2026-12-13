package com.dicek.app.architecture

import com.dicek.app.network.AppError
import com.dicek.app.network.AppResult

/**
 * 通用异步页面状态模型。
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Content<T>(val data: T) : UiState<T>
    data class Error(val error: AppError) : UiState<Nothing>
}

fun <T> AppResult<T>.toUiState(): UiState<T> = when (this) {
    is AppResult.Success -> UiState.Content(data)
    is AppResult.Failure -> UiState.Error(error)
}
