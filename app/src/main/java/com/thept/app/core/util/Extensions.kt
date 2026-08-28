package com.thept.app.core.util

import java.text.DecimalFormat
import java.time.LocalDate

/**
 * Extension functions used throughout the app.
 */

// ─── Number Formatting ─────────────────────────────────────────────────────

private val oneDecimalFormat = DecimalFormat("#,##0.0")
private val noDecimalFormat = DecimalFormat("#,##0")
private val twoDecimalFormat = DecimalFormat("#,##0.00")

/**
 * Formats a Double to 1 decimal place (e.g., 78.2)
 */
fun Double.toOneDecimal(): String = oneDecimalFormat.format(this)

/**
 * Formats a Double to no decimal places (e.g., 1,847)
 */
fun Double.toNoDecimal(): String = noDecimalFormat.format(this)

/**
 * Formats a Double to 2 decimal places
 */
fun Double.toTwoDecimal(): String = twoDecimalFormat.format(this)

/**
 * Formats an Int with comma separators (e.g., 1,847)
 */
fun Int.formatted(): String = noDecimalFormat.format(this)

// ─── Percentage / Trend ─────────────────────────────────────────────────────

/**
 * Calculates the percentage change between two values.
 * Returns null if the previous value is 0.
 */
fun calculatePercentageChange(previous: Double, current: Double): Double? {
    if (previous == 0.0) return null
    return ((current - previous) / previous) * 100
}

/**
 * Returns a trend indicator string like "▲ 12%" or "▼ 3%"
 */
fun formatTrendIndicator(percentChange: Double?): String {
    if (percentChange == null) return "—"
    val arrow = if (percentChange >= 0) "▲" else "▼"
    return "$arrow ${kotlin.math.abs(percentChange).toOneDecimal()}%"
}

// ─── BMI ────────────────────────────────────────────────────────────────────

/**
 * Calculates BMI given weight in kg and height in cm.
 */
fun calculateBMI(weightKg: Double, heightCm: Double): Double {
    val heightM = heightCm / 100.0
    return weightKg / (heightM * heightM)
}

/**
 * Returns the BMI category label.
 */
fun getBMICategory(bmi: Double): String {
    return when {
        bmi < 18.5 -> "Underweight"
        bmi < 25.0 -> "Normal"
        bmi < 30.0 -> "Overweight"
        else -> "Obese"
    }
}

// ─── Duration Formatting ────────────────────────────────────────────────────

/**
 * Formats minutes to a human readable string.
 * e.g., 90 -> "1h 30m", 45 -> "45m"
 */
fun Int.formatDuration(): String {
    val hours = this / 60
    val mins = this % 60
    return when {
        hours > 0 && mins > 0 -> "${hours}h ${mins}m"
        hours > 0 -> "${hours}h"
        else -> "${mins}m"
    }
}

// ─── Calorie Formatting ────────────────────────────────────────────────────

/**
 * Formats calorie value with "kcal" suffix.
 */
fun Int.formatCalories(): String = "${this.formatted()} kcal"

fun Double.formatCalories(): String = "${this.toInt().formatted()} kcal"
