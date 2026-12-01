package com.thept.app.core.util

import com.thept.app.domain.model.Weight
import com.thept.app.domain.model.WeightPrediction
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Prediction engine using ordinary least squares (OLS) linear regression.
 * Computes weight trend predictions based on historical weight data.
 */
object PredictionEngine {

    /**
     * Performs linear regression on weight history and predicts future weights.
     *
     * @param history List of Weight entries, ideally 14–30 data points
     * @param daysAhead Number of days to predict into the future (default: 7)
     * @return WeightPrediction with predicted values and confidence metrics
     */
    fun predictWeight(
        history: List<Weight>,
        daysAhead: Int = 7
    ): WeightPrediction? {
        val sortedHistory = history
            .filter { it.weightKg.isFinite() && it.weightKg in 20.0..500.0 }
            .groupBy { it.date }
            .map { (date, entries) -> Weight(date = date, weightKg = entries.map { it.weightKg }.average()) }
            .sortedBy { it.date }
        if (sortedHistory.size < 3) return null
        if (ChronoUnit.DAYS.between(sortedHistory.first().date, sortedHistory.last().date) < 14) return null
        val predictionDays = daysAhead.coerceIn(1, 90)
        val referenceDate = sortedHistory.first().date

        // Convert dates to numeric x values (days since first entry)
        val xValues = sortedHistory.map { 
            ChronoUnit.DAYS.between(referenceDate, it.date).toDouble() 
        }
        val yValues = sortedHistory.map { it.weightKg }

        val n = xValues.size.toDouble()
        val sumX = xValues.sum()
        val sumY = yValues.sum()
        val sumXY = xValues.zip(yValues).sumOf { (x, y) -> x * y }
        val sumX2 = xValues.sumOf { it * it }

        val denominator = n * sumX2 - sumX * sumX
        if (denominator == 0.0) return null

        // OLS coefficients: y = slope * x + intercept
        val slope = (n * sumXY - sumX * sumY) / denominator
        val intercept = (sumY - slope * sumX) / n

        // R² (coefficient of determination)
        val meanY = sumY / n
        val ssTotal = yValues.sumOf { (it - meanY) * (it - meanY) }
        val ssResidual = xValues.zip(yValues).sumOf { (x, y) ->
            val predicted = slope * x + intercept
            (y - predicted) * (y - predicted)
        }
        val rSquared = if (ssTotal != 0.0) 1.0 - (ssResidual / ssTotal) else 0.0

        // Generate predictions
        val lastDay = xValues.last()
        val predictions = (1..predictionDays).map { dayOffset ->
            val futureDay = lastDay + dayOffset
            val predictedWeight = slope * futureDay + intercept
            val futureDate = sortedHistory.last().date.plusDays(dayOffset.toLong())
            futureDate to predictedWeight.coerceAtLeast(0.0)
        }

        // Calculate daily change rate
        val dailyChangeRate = slope

        // Calculate predicted weight at the end of the prediction period
        val targetDate = sortedHistory.last().date.plusDays(predictionDays.toLong())
        val targetWeight = predictions.last().second

        // Current weight (most recent entry)
        val currentWeight = sortedHistory.last().weightKg
        val totalChange = targetWeight - currentWeight

        return WeightPrediction(
            predictedWeights = predictions.map { (date, weight) ->
                WeightPrediction.PredictedPoint(date = date, weightKg = weight)
            },
            targetDate = targetDate,
            targetWeight = targetWeight,
            dailyChangeRate = dailyChangeRate,
            totalPredictedChange = totalChange,
            rSquared = rSquared.coerceIn(0.0, 1.0),
            confidenceLevel = getConfidenceLevel(rSquared, sortedHistory.size),
            trendDirection = when {
                slope > 0.01 -> WeightPrediction.TrendDirection.GAINING
                slope < -0.01 -> WeightPrediction.TrendDirection.LOSING
                else -> WeightPrediction.TrendDirection.STABLE
            }
        )
    }

    /**
     * Returns a human-readable confidence level based on R² and sample size.
     */
    private fun getConfidenceLevel(rSquared: Double, sampleSize: Int): String {
        if (sampleSize < 6) return "Low"
        val rScore = when {
            rSquared >= 0.8 -> 3
            rSquared >= 0.5 -> 2
            else -> 1
        }
        val sizeScore = when {
            sampleSize >= 21 -> 3
            sampleSize >= 14 -> 2
            else -> 1
        }
        val avgScore = (rScore + sizeScore) / 2.0
        return when {
            avgScore >= 2.5 -> "High"
            avgScore >= 1.5 -> "Medium"
            else -> "Low"
        }
    }
}
