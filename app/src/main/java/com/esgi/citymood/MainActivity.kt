package com.esgi.citymood

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.esgi.citymood.ui.screens.welcome.WelcomeScreen
import com.esgi.citymood.ui.theme.CityMoodTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CityMoodTheme {
                WelcomeScreen(
                    onAuthClick = {
                    }
                )
            }
        }
    }
}