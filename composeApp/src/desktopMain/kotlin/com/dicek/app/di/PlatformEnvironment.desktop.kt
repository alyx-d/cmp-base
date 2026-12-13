package com.dicek.app.di

actual fun defaultAppEnvironment(): AppEnvironment =
    AppEnvironment.fromName(System.getProperty("app.env"))
