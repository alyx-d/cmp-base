package com.dicek.app.architecture

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dicek.app.coroutines.AppDispatchers
import com.dicek.app.coroutines.DefaultAppDispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 面向 MVI/MVVM 页面的基础 ViewModel。
 *
 * 配合 `rememberViewModelStoreNavEntryDecorator()`，生命周期自动绑定到 Navigation 3 的 `NavEntry`，
 * 页面出栈时自动取消 [viewModelScope] 内的所有协程。
 */
abstract class BaseViewModel<S, E>(
    initialState: S,
    protected val dispatchers: AppDispatchers = DefaultAppDispatchers,
) : ViewModel() {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    private val _effects = Channel<E>(Channel.BUFFERED)
    val effects: Flow<E> = _effects.receiveAsFlow()

    protected val currentState: S
        get() = _state.value

    protected fun updateState(reducer: S.() -> S) {
        _state.update { it.reducer() }
    }

    protected fun sendEffect(effect: E) {
        _effects.trySend(effect)
    }

    protected fun launchIO(block: suspend CoroutineScope.() -> Unit): Job =
        viewModelScope.launch(dispatchers.io, block = block)

    protected fun launchMain(block: suspend CoroutineScope.() -> Unit): Job =
        viewModelScope.launch(dispatchers.main, block = block)
}
