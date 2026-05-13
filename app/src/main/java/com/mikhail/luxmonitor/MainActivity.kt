package com.mikhail.luxmonitor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mikhail.luxmonitor.navigation.LuxNavigation
import com.mikhail.luxmonitor.ui.theme.LuxMonitorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LuxMonitorTheme {
                LuxNavigation()
            }
        }
    }
}