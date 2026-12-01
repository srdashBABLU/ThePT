package com.thept.app

import android.os.Bundle
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.thept.app.core.navigation.NavGraph
import com.thept.app.core.theme.ThePTTheme
import com.thept.app.data.local.ThePTDatabase
import com.thept.app.features.onboarding.OnboardingScreen
import com.thept.app.features.widget.DailyWellnessWidgetProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/**
 * Single Activity entry point for the app.
 * Uses edge-to-edge display and Jetpack Compose for all UI.
 */
class MainActivity : ComponentActivity() {

    override fun onResume() {
        super.onResume()
        val manager = AppWidgetManager.getInstance(this)
        val widgetIds = manager.getAppWidgetIds(ComponentName(this, DailyWellnessWidgetProvider::class.java))
        if (widgetIds.isNotEmpty()) {
            sendBroadcast(
                Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                    .setComponent(ComponentName(this, DailyWellnessWidgetProvider::class.java))
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, widgetIds)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferences = getSharedPreferences("thept_setup", MODE_PRIVATE)
        val hasExistingData = getDatabasePath(ThePTDatabase.DATABASE_NAME).exists()
        if (!preferences.contains("onboarding_complete")) {
            preferences.edit()
                .putBoolean("onboarding_complete", hasExistingData)
                .putBoolean("first_run_onboarding", !hasExistingData)
                .apply()
        }

        setContent {
            ThePTTheme {
                var onboardingComplete by remember { mutableStateOf(preferences.getBoolean("onboarding_complete", hasExistingData)) }
                var firstRun by remember { mutableStateOf(preferences.getBoolean("first_run_onboarding", false)) }
                Box(Modifier.fillMaxSize()) {
                    NavGraph(onReplayOnboarding = {
                        firstRun = false
                        onboardingComplete = false
                    })
                    if (!onboardingComplete) OnboardingScreen(isFirstRun = firstRun, onFinish = {
                        preferences.edit().putBoolean("onboarding_complete", true)
                            .putBoolean("first_run_onboarding", false).apply()
                        onboardingComplete = true
                    })
                }
            }
        }
    }
}
