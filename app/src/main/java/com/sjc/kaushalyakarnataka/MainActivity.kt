package com.sjc.kaushalyakarnataka

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.sjc.kaushalyakarnataka.ui.navigation.AppNavigation
import com.sjc.kaushalyakarnataka.ui.theme.KaushalyaTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        val app = application as KaushalyaApp
        setContent {
            val scope = rememberCoroutineScope()
            val darkTheme by app.themePreferences.isDarkMode.collectAsState(initial = false)
            KaushalyaTheme(darkTheme = darkTheme) {
                AppNavigation(
                    darkTheme = darkTheme,
                    onToggleTheme = {
                        scope.launch {
                            app.themePreferences.setDarkMode(!darkTheme)
                        }
                    }
                )
            }
        }
    }
}
