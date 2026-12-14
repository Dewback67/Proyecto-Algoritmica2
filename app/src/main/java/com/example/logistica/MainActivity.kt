package com.example.logistica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.logistica.core.ui.MainScreen
import com.example.logistica.core.ui.theme.LogisticaTheme
import com.example.logistica.di.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as LogisticaApplication).container
        val viewModelFactory = ViewModelFactory(appContainer)

        setContent {
            LogisticaTheme {
                MainScreen(viewModelFactory = viewModelFactory)
            }
        }
    }
}
