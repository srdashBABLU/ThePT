package com.thept.app.domain.usecase.food

import com.thept.app.domain.model.FoodEntry
import com.thept.app.domain.repository.FoodRepository

/**
 * Use case for adding a food entry.
 * Validates calorie data before saving.
 */
class AddFoodEntryUseCase(
    private val repository: FoodRepository
) {
    suspend operator fun invoke(foodEntry: FoodEntry): Result<Unit> {
        return try {
            if (foodEntry.name.isBlank()) {
                return Result.failure(IllegalArgumentException("Food name cannot be empty"))
            }
            if (foodEntry.calories < 0) {
                return Result.failure(IllegalArgumentException("Calories cannot be negative"))
            }
            if (foodEntry.calories > 10000) {
                return Result.failure(IllegalArgumentException("Calories seem too high (max 10,000)"))
            }
            repository.addFoodEntry(foodEntry)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
