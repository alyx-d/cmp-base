package com.dicek.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dicek.app.di.initPlatformEnvironment
import com.dicek.app.storage.initPlatformStorage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        initPlatformEnvironment(applicationContext)
        initPlatformStorage(applicationContext)
        setContent {
            App()
        }
    }
}
