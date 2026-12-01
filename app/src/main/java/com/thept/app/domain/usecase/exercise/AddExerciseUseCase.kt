package com.thept.app.domain.usecase.exercise

import com.thept.app.domain.model.Exercise
import com.thept.app.domain.repository.ExerciseRepository

/**
 * Use case for adding an exercise entry with validation.
 */
class AddExerciseUseCase(
    private val repository: ExerciseRepository
) {
    suspend operator fun invoke(exercise: Exercise): Result<Unit> {
        return try {
            if (exercise.name.isBlank()) {
                return Result.failure(IllegalArgumentException("Exercise name cannot be empty"))
            }
            if (exercise.durationMinutes <= 0) {
                return Result.failure(IllegalArgumentException("Duration must be greater than 0"))
            }
            if (exercise.durationMinutes > 600) {
                return Result.failure(IllegalArgumentException("Duration seems too high (max 10 hours)"))
            }
            if (exercise.caloriesBurned !in 0..10000) {
                return Result.failure(IllegalArgumentException("Calories burned must be between 0 and 10,000"))
            }
            repository.addExercise(exercise)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
