package com.thept.app.domain.usecase.exercise

import com.thept.app.domain.model.Exercise
import com.thept.app.domain.model.ExerciseCategory
import com.thept.app.domain.repository.ExerciseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Use case for retrieving daily exercises with optional category filtering.
 */
class GetDailyExercisesUseCase(
    private val repository: ExerciseRepository
) {
    operator fun invoke(date: LocalDate = LocalDate.now()): Flow<List<Exercise>> {
        return repository.getExercisesByDate(date)
    }

    fun byCategory(
        date: LocalDate = LocalDate.now(),
        category: ExerciseCategory
    ): Flow<List<Exercise>> {
        return repository.getExercisesByCategory(date, category)
    }

    fun totalMinutes(date: LocalDate = LocalDate.now()): Flow<Int> {
        return repository.getDailyExerciseMinutes(date)
    }

    fun totalCaloriesBurned(date: LocalDate = LocalDate.now()): Flow<Int> {
        return repository.getDailyCaloriesBurned(date)
    }
}
