package com.dicek.app.di

import android.content.Context
import android.content.pm.ApplicationInfo

private var isDebugBuild: Boolean = true

fun initPlatformEnvironment(context: Context) {
    isDebugBuild = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
}

actual fun defaultAppEnvironment(): AppEnvironment =
    if (isDebugBuild) AppEnvironment.Dev else AppEnvironment.Prod
