package com.example.logistica

import android.app.Application
import android.preference.PreferenceManager
import com.example.logistica.di.AppContainer
import com.example.logistica.di.DefaultAppContainer
import org.osmdroid.config.Configuration
import java.io.File

class LogisticaApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer()

        // Configuración de osmdroid (User-Agent y caché)
        val ctx = applicationContext
        val prefs = PreferenceManager.getDefaultSharedPreferences(ctx)
        Configuration.getInstance().load(ctx, prefs)
        Configuration.getInstance().osmdroidBasePath = File(ctx.cacheDir, "osmdroid")
        Configuration.getInstance().osmdroidTileCache = File(ctx.cacheDir, "osmdroid/tiles")
        Configuration.getInstance().userAgentValue = "Algoritmica2LogisticaApp/1.0 (Android; contact@logistica.app)"
        Configuration.getInstance().save(ctx, prefs)
    }
}
