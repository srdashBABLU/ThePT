package com.thept.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

/**
 * Room entity for weight tracking entries.
 */
@Entity(tableName = "weight_entries", indices = [Index(value = ["date", "createdAt"])])
data class WeightEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val weightKg: Double,
    val date: String,       // ISO format: "2026-08-27"
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
