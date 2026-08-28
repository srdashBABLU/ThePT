package com.thept.app.domain.usecase.food

import com.thept.app.domain.model.FoodEntry
import com.thept.app.domain.model.MealType
import com.thept.app.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Use case for retrieving daily food entries, optionally grouped by meal type.
 */
class GetDailyFoodEntriesUseCase(
    private val repository: FoodRepository
) {
    operator fun invoke(date: LocalDate = LocalDate.now()): Flow<List<FoodEntry>> {
        return repository.getFoodEntriesByDate(date)
    }

    /**
     * Returns food entries grouped by meal type for a given date.
     */
    fun groupedByMeal(date: LocalDate = LocalDate.now()): Flow<Map<MealType, List<FoodEntry>>> {
        return repository.getFoodEntriesByDate(date).map { entries ->
            entries.groupBy { it.mealType }
        }
    }

    /**
     * Returns calorie total for each meal type.
     */
    fun caloriesByMeal(date: LocalDate = LocalDate.now()): Flow<Map<MealType, Int>> {
        return repository.getFoodEntriesByDate(date).map { entries ->
            entries.groupBy { it.mealType }
                .mapValues { (_, foods) -> foods.sumOf { it.calories } }
        }
    }
}
