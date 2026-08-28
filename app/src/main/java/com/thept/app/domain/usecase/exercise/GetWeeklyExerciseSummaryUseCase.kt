package com.thept.app.domain.usecase.exercise

import com.thept.app.domain.model.Exercise
import com.thept.app.domain.model.ExerciseCategory
import com.thept.app.domain.repository.ExerciseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Data class for weekly exercise summary statistics.
 */
data class WeeklyExerciseSummary(
    val totalMinutes: Int,
    val totalCaloriesBurned: Int,
    val totalSessions: Int,
    val averageMinutesPerDay: Double,
    val categoryBreakdown: Map<ExerciseCategory, Int>,
    val dailyMinutes: Map<LocalDate, Int>
)

/**
 * Use case for generating weekly exercise summary.
 */
class GetWeeklyExerciseSummaryUseCase(
    private val repository: ExerciseRepository
) {
    operator fun invoke(
        startDate: LocalDate = LocalDate.now().minusDays(6),
        endDate: LocalDate = LocalDate.now()
    ): Flow<WeeklyExerciseSummary> {
        return repository.getExercisesBetweenDates(startDate, endDate).map { exercises ->
            val totalMinutes = exercises.sumOf { it.durationMinutes }
            val totalCalories = exercises.sumOf { it.caloriesBurned }
            val totalSessions = exercises.size
            val dayCount = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1

            val categoryBreakdown = exercises
                .groupBy { it.category }
                .mapValues { (_, exList) -> exList.sumOf { it.durationMinutes } }

            val dailyMinutes = exercises
                .groupBy { it.date }
                .mapValues { (_, exList) -> exList.sumOf { it.durationMinutes } }

            WeeklyExerciseSummary(
                totalMinutes = totalMinutes,
                totalCaloriesBurned = totalCalories,
                totalSessions = totalSessions,
                averageMinutesPerDay = totalMinutes.toDouble() / dayCount,
                categoryBreakdown = categoryBreakdown,
                dailyMinutes = dailyMinutes
            )
        }
    }
}
