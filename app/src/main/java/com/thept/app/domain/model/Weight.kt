package com.thept.app.domain.model

import java.time.LocalDate

/**
 * Domain model representing a weight entry.
 */
data class Weight(
    val id: Long = 0,
    val weightKg: Double,
    val date: LocalDate,
    val note: String = ""
)
