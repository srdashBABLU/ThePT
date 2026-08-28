package com.thept.app.domain.model

import java.time.LocalDate

/**
 * Domain model for aggregated daily health summary data.
 */
data class DailySummary(
    val date: LocalDate,
    val totalCaloriesIn: Int = 0,
    val totalCaloriesOut: Int = 0,
    val totalProtein: Double = 0.0,
    val totalCarbs: Double = 0.0,
    val totalFat: Double = 0.0,
    val weight: Double? = null,
    val exerciseMinutes: Int = 0,
    val mealCount: Int = 0,
    val exerciseCount: Int = 0
) {
    val netCalories: Int get() = totalCaloriesIn - totalCaloriesOut
    val calorieBalance: Int get() = totalCaloriesIn - totalCaloriesOut
}
