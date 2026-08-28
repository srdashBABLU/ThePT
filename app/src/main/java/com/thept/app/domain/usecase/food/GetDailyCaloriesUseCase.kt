package com.thept.app.domain.usecase.food

import com.thept.app.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Use case for getting daily calorie totals.
 * Returns both the total for a specific day and history over time.
 */
class GetDailyCaloriesUseCase(
    private val repository: FoodRepository
) {
    operator fun invoke(date: LocalDate = LocalDate.now()): Flow<Int> {
        return repository.getDailyCalorieTotal(date)
    }

    /**
     * Returns calorie history for the last N days.
     */
    fun history(days: Int = 7): Flow<List<Pair<LocalDate, Int>>> {
        return repository.getCalorieHistory(days)
    }

    /**
     * Returns macro breakdown (protein, carbs, fat) for a given day.
     */
    fun macros(date: LocalDate = LocalDate.now()): Flow<Triple<Double, Double, Double>> {
        return repository.getDailyMacros(date)
    }
}
