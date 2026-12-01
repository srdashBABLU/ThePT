package com.thept.app.domain.model

import java.time.LocalDate

/**
 * Enum representing meal categories.
 */
enum class MealType {
    BREAKFAST,
    LUNCH,
    DINNER,
    SNACK,
    SUPPLEMENT
}

/**
 * Domain model representing a food entry log.
 */
data class FoodEntry(
    val id: Long = 0,
    val name: String,
    val calories: Int,
    val proteinGrams: Double = 0.0,
    val carbsGrams: Double = 0.0,
    val fatGrams: Double = 0.0,
    val servingSize: String = "",
    val photoUrl: String? = null,
    val mealType: MealType,
    val date: LocalDate
)
