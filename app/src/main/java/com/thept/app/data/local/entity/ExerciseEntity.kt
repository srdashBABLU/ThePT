package com.thept.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

/**
 * Room entity for exercise log entries.
 */
@Entity(tableName = "exercise_entries", indices = [
    Index(value = ["date", "createdAt"]),
    Index(value = ["date", "category", "createdAt"])
])
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val category: String,       // "CARDIO", "STRENGTH", "FLEXIBILITY", "SPORTS"
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val sets: Int? = null,
    val reps: Int? = null,
    val date: String,           // ISO format: "2026-08-27"
    val createdAt: Long = System.currentTimeMillis()
)
