package com.thept.app.domain.model

import java.time.LocalDate

/**
 * Domain model representing a weight prediction result from linear regression.
 */
data class WeightPrediction(
    val predictedWeights: List<PredictedPoint>,
    val targetDate: LocalDate,
    val targetWeight: Double,
    val dailyChangeRate: Double,
    val totalPredictedChange: Double,
    val rSquared: Double,
    val confidenceLevel: String,
    val trendDirection: TrendDirection
) {
    /**
     * A single predicted weight data point.
     */
    data class PredictedPoint(
        val date: LocalDate,
        val weightKg: Double
    )

    /**
     * Direction of the weight trend.
     */
    enum class TrendDirection {
        GAINING,
        LOSING,
        STABLE
    }
}
