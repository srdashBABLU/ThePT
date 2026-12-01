package com.thept.app.domain.usecase.food

import com.thept.app.domain.model.NutritionInfo
import com.thept.app.domain.repository.FoodRepository
import kotlinx.coroutines.CancellationException

/**
 * Use case for searching food items.
 * Searches local database first, then falls back to API if needed.
 */
class SearchFoodUseCase(
    private val repository: FoodRepository
) {
    suspend operator fun invoke(query: String): Result<List<NutritionInfo>> {
        return try {
            if (query.isBlank()) {
                return Result.success(emptyList())
            }
            val results = repository.searchFood(query.trim())
            Result.success(results)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
