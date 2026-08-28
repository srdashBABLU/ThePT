package com.thept.app.domain.model

/**
 * Domain model for nutrition information returned from API search.
 */
data class NutritionInfo(
    val foodName: String,
    val brandName: String? = null,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val servingSize: String,
    val servingUnit: String = "",
    val photoUrl: String? = null
)
