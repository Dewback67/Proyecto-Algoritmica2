package com.example.logistica

import android.app.Application
import android.preference.PreferenceManager
import com.example.logistica.di.AppContainer
import com.example.logistica.di.DefaultAppContainer
import org.osmdroid.config.Configuration

class LogisticaApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer()

        // Configuración de osmdroid (User-Agent y caché)
        val ctx = applicationContext
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx))
        Configuration.getInstance().userAgentValue = packageName
    }
}
