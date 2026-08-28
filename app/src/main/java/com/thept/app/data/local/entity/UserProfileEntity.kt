package com.thept.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for storing user profile and calculation configurations.
 * Stored as a single record (id = 1).
 */
@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey
    val id: Int = 1,
    val name: String = "User",
    val age: Int = 26,
    val gender: String = "MALE",
    val heightCm: Double = 175.0,
    val currentWeightKg: Double = 78.0,
    val targetWeightKg: Double = 72.0,
    val activityLevel: String = "MODERATELY_ACTIVE",
    val fitnessGoal: String = "LOSE_WEIGHT",
    val deficitPace: String = "MODERATE",
    val customDeficitCalories: Int = 500,
    val weeklyExerciseGoalMinutes: Int = 150,
    val useMetric: Boolean = true
)
