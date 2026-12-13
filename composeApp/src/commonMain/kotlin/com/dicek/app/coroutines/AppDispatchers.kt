package com.dicek.app.coroutines

import kotlinx.coroutines.CoroutineDispatcher

/**
 * 跨平台协程调度器抽象，避免业务代码直接引用 `Dispatchers.IO`（在 WasmJS 端不可用）。
 */
interface AppDispatchers {
    val main: CoroutineDispatcher
    val io: CoroutineDispatcher
    val default: CoroutineDispatcher
}

/** 全局默认调度器实例；单测时可替换为自定义的测试调度器实现。 */
object DefaultAppDispatchers : AppDispatchers by createPlatformDispatchers()

expect fun createPlatformDispatchers(): AppDispatchers
