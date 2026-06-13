package com.rapsodo.golftracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rapsodo.golftracker.ui.navigation.AppNavigation
import com.rapsodo.golftracker.ui.theme.GolfTrackerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GolfTrackerTheme {
                AppNavigation()
            }
        }
    }
}