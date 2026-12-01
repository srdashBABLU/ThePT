package com.thept.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for pre-populated common food items used for offline search.
 */
@Entity(tableName = "common_foods")
data class CommonFoodEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val servingSize: String,
    val photoUrl: String? = null,
    val category: String = ""    // e.g., "Fruit", "Meat", "Grain", etc.
)
