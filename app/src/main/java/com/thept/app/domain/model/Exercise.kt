package com.thept.app.domain.model

import java.time.LocalDate

/**
 * Enum representing exercise categories.
 */
enum class ExerciseCategory {
    CARDIO,
    STRENGTH,
    FLEXIBILITY,
    SPORTS
}

/**
 * Domain model representing an exercise entry.
 */
data class Exercise(
    val id: Long = 0,
    val name: String,
    val category: ExerciseCategory,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val sets: Int? = null,
    val reps: Int? = null,
    val date: LocalDate
)
