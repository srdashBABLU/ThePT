package com.thept.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

/**
 * Room entity for food intake entries.
 */
@Entity(tableName = "food_entries", indices = [
    Index(value = ["date", "createdAt"]),
    Index(value = ["date", "mealType", "createdAt"])
])
data class FoodEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val calories: Int,
    val proteinGrams: Double = 0.0,
    val carbsGrams: Double = 0.0,
    val fatGrams: Double = 0.0,
    val servingSize: String = "",
    val photoUrl: String? = null,
    val mealType: String,    // "BREAKFAST", "LUNCH", "DINNER", "SNACK"
    val date: String,        // ISO format: "2026-08-27"
    val createdAt: Long = System.currentTimeMillis()
)
