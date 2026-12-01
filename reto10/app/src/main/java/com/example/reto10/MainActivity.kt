package com.example.reto10

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.reto10.ui.AuthViewModel
import com.example.reto10.ui.MainScreen
import com.example.reto10.ui.MainViewModel
import com.example.reto10.ui.theme.Reto10Theme
import org.osmdroid.config.Configuration

class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure osmdroid userAgent BEFORE creating MapView
        val appUserAgent = "Reto10AuthApp/1.0 ($packageName; Android)"
        Configuration.getInstance().userAgentValue = appUserAgent
        Configuration.getInstance().additionalHttpRequestProperties["User-Agent"] = appUserAgent
        Configuration.getInstance().load(applicationContext, getSharedPreferences("osmdroid", MODE_PRIVATE))

        enableEdgeToEdge()
        setContent {
            Reto10Theme {
                MainScreen(
                    mainViewModel = mainViewModel,
                    authViewModel = authViewModel
                )
            }
        }
    }
}
