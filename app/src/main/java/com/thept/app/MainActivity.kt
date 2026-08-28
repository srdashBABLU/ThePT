package com.thept.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.thept.app.core.navigation.NavGraph
import com.thept.app.core.theme.ThePTTheme

/**
 * Single Activity entry point for the app.
 * Uses edge-to-edge display and Jetpack Compose for all UI.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ThePTTheme {
                NavGraph()
            }
        }
    }
}
