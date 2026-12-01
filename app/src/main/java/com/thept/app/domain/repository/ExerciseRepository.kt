package com.thept.app.domain.repository

import com.thept.app.domain.model.Exercise
import com.thept.app.domain.model.ExerciseCategory
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Repository interface for exercise data operations.
 */
interface ExerciseRepository {
    fun getExercisesByDate(date: LocalDate): Flow<List<Exercise>>
    fun getRecentExercises(limit: Int): Flow<List<Exercise>>
    fun getExercisesByCategory(date: LocalDate, category: ExerciseCategory): Flow<List<Exercise>>
    fun getDailyExerciseMinutes(date: LocalDate): Flow<Int>
    fun getDailyCaloriesBurned(date: LocalDate): Flow<Int>
    fun getExercisesBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<Exercise>>
    suspend fun addExercise(exercise: Exercise)
    suspend fun updateExercise(exercise: Exercise)
    suspend fun deleteExercise(id: Long)
}
