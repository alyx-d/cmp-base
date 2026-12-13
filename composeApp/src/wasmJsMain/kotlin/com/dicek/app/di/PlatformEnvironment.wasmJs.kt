package com.dicek.app.di

import kotlin.js.ExperimentalWasmJsInterop

actual fun defaultAppEnvironment(): AppEnvironment {
    val host = getHostname().lowercase()
    return if (host == "localhost" || host == "127.0.0.1" || host.isBlank()) {
        AppEnvironment.Dev
    } else {
        AppEnvironment.Prod
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun getHostname(): String = js("window.location.hostname || ''")
