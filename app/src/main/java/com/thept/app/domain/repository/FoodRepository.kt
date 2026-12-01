package com.thept.app.domain.repository

import com.thept.app.domain.model.FoodEntry
import com.thept.app.domain.model.MealType
import com.thept.app.domain.model.NutritionInfo
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Repository interface for food and nutrition data operations.
 */
interface FoodRepository {
    fun getFoodEntriesByDate(date: LocalDate): Flow<List<FoodEntry>>
    fun getFoodEntriesByDateAndMeal(date: LocalDate, mealType: MealType): Flow<List<FoodEntry>>
    fun getRecentFoodEntries(limit: Int): Flow<List<FoodEntry>>
    fun getDailyCalorieTotal(date: LocalDate): Flow<Int>
    fun getDailyMacros(date: LocalDate): Flow<Triple<Double, Double, Double>> // protein, carbs, fat
    suspend fun addFoodEntry(foodEntry: FoodEntry)
    suspend fun updateFoodEntry(foodEntry: FoodEntry)
    suspend fun deleteFoodEntry(id: Long)
    suspend fun searchFood(query: String): List<NutritionInfo>
    fun getCalorieHistory(days: Int): Flow<List<Pair<LocalDate, Int>>>
}
