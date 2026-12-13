package com.dicek.app.di

import platform.Foundation.NSBundle

actual fun defaultAppEnvironment(): AppEnvironment {
    val raw = NSBundle.mainBundle.objectForInfoDictionaryKey("APP_ENV") as? String
    return AppEnvironment.fromName(raw)
}
