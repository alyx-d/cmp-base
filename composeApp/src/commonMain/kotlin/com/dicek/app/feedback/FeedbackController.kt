package com.dicek.app.feedback

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dicek.app.network.AppError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

data class FeedbackMessage(
    val text: String,
    val isError: Boolean = false,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
)

/**
 * 全局 UI 反馈控制器，统一处理 Snackbar 提示与全局阻塞 Loading。
 */
@Stable
class FeedbackController {
    private val _messages = Channel<FeedbackMessage>(Channel.BUFFERED)
    val messages: Flow<FeedbackMessage> = _messages.receiveAsFlow()

    var isLoading by mutableStateOf(false)
        private set

    fun showMessage(
        text: String,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null,
    ) {
        _messages.trySend(
            FeedbackMessage(
                text = text,
                isError = false,
                actionLabel = actionLabel,
                onAction = onAction,
            ),
        )
    }

    fun showError(text: String) {
        _messages.trySend(FeedbackMessage(text = text, isError = true))
    }

    fun showError(error: AppError) {
        showError(error.userMessage)
    }

    fun showLoading() {
        isLoading = true
    }

    fun hideLoading() {
        isLoading = false
    }
}

val LocalFeedbackController = staticCompositionLocalOf<FeedbackController> {
    error("FeedbackController 未提供。请确保界面位于 AppFeedbackHost 内部。")
}

/**
 * 全局反馈宿主：在应用顶层挂载 [SnackbarHost] 与全屏 Loading 遮罩。
 */
@Composable
fun AppFeedbackHost(
    controller: FeedbackController,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var lastIsError by remember { mutableStateOf(false) }

    LaunchedEffect(controller) {
        controller.messages.collect { message ->
            lastIsError = message.isError
            val result = snackbarHostState.showSnackbar(
                message = message.text,
                actionLabel = message.actionLabel,
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) {
                message.onAction?.invoke()
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        content()

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeContentPadding()
                .padding(16.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = if (lastIsError) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.inverseSurface
                },
                contentColor = if (lastIsError) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.inverseOnSurface
                },
            )
        }

        if (controller.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }
    }
}
