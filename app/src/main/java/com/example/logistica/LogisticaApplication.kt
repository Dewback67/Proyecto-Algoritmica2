package com.example.logistica

import android.app.Application
import com.example.logistica.di.AppContainer
import com.example.logistica.di.DefaultAppContainer

class LogisticaApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer()
    }
}
