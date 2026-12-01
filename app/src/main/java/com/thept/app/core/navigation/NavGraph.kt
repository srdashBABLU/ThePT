package com.thept.app.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.thept.app.core.theme.DarkBackground
import com.thept.app.presentation.components.AdaptiveLayout
import com.thept.app.presentation.components.BottomNavBar
import com.thept.app.presentation.components.DeviceFormFactor
import com.thept.app.presentation.dashboard.DashboardScreen
import com.thept.app.presentation.exercise.ExerciseScreen
import com.thept.app.presentation.food.FoodScreen
import com.thept.app.presentation.profile.ProfileScreen
import com.thept.app.presentation.weight.WeightScreen

/**
 * Main navigation graph with type-safe routes and adaptive layout.
 */
@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    onReplayOnboarding: () -> Unit = {}
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = getCurrentScreen(navBackStackEntry?.destination?.route)

    AdaptiveLayout(
        currentRoute = currentRoute,
        onNavigate = { screen -> navigateToScreen(navController, screen) }
    ) { formFactor ->

        Scaffold(
            containerColor = DarkBackground,
            bottomBar = {
                // Only show bottom bar on compact (phone) and medium devices
                if (formFactor != DeviceFormFactor.EXPANDED) {
                    BottomNavBar(
                        currentRoute = currentRoute,
                        onItemClick = { screen -> navigateToScreen(navController, screen) }
                    )
                }
            }
        ) { innerPadding ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = Screen.Dashboard,
                    enterTransition = {
                        fadeIn(animationSpec = tween(300))
                    },
                    exitTransition = {
                        fadeOut(animationSpec = tween(300))
                    }
                ) {
                    composable<Screen.Dashboard> {
                        DashboardScreen(
                            onNavigateToProfile = {
                                navigateToScreen(navController, Screen.Profile)
                            }
                        )
                    }

                    composable<Screen.WeightTracker> {
                        WeightScreen()
                    }

                    composable<Screen.FoodTracker> {
                        FoodScreen()
                    }

                    composable<Screen.ExerciseTracker> {
                        ExerciseScreen()
                    }

                    composable<Screen.Profile> {
                        ProfileScreen(onReplayOnboarding = onReplayOnboarding)
                    }
                }
            }
        }
    }
}

/**
 * Navigate to a screen with proper back stack handling.
 * Avoids creating duplicate entries and pops back to the start destination.
 */
private fun navigateToScreen(navController: NavHostController, screen: Screen) {
    navController.navigate(screen) {
        // Pop up to the start destination to avoid building a tall back stack
        popUpTo(Screen.Dashboard) {
            saveState = true
        }
        // Avoid multiple copies of the same destination
        launchSingleTop = true
        // Restore state when re-selecting a previously selected item
        restoreState = true
    }
}

/**
 * Maps a route string back to a Screen object for bottom nav selection state.
 */
private fun getCurrentScreen(route: String?): Screen? {
    if (route == null) return null
    return when {
        route.contains("Dashboard") -> Screen.Dashboard
        route.contains("WeightTracker") -> Screen.WeightTracker
        route.contains("FoodTracker") -> Screen.FoodTracker
        route.contains("ExerciseTracker") -> Screen.ExerciseTracker
        route.contains("Profile") -> Screen.Profile
        else -> null
    }
}
