package com.example.vitaltrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.vitaltrack.navigation.AppNavigation
import com.example.vitaltrack.ui.theme.VitalTrackTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            VitalTrackTheme {
                AppNavigation()
            }
        }
    }
}
