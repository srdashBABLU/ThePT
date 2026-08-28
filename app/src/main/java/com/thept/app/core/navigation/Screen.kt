package com.thept.app.core.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation destinations for ThePT app.
 * Each destination is a @Serializable object/data class used with Navigation Compose 2.8+.
 */
sealed interface Screen {

    @Serializable
    data object Dashboard : Screen

    @Serializable
    data object WeightTracker : Screen

    @Serializable
    data object FoodTracker : Screen

    @Serializable
    data object ExerciseTracker : Screen

    @Serializable
    data object Profile : Screen
}
