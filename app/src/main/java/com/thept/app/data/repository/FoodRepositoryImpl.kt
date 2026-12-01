package com.thept.app.data.repository

import com.thept.app.data.local.dao.CommonFoodDao
import com.thept.app.data.local.dao.FoodDao
import com.thept.app.data.mapper.FoodMapper.toDomain
import com.thept.app.data.mapper.FoodMapper.toDomainList
import com.thept.app.data.mapper.FoodMapper.toEntity
import com.thept.app.data.mapper.FoodMapper.toNutritionInfoList
import com.thept.app.data.remote.NutritionApiService
import com.thept.app.domain.model.FoodEntry
import com.thept.app.domain.model.MealType
import com.thept.app.domain.model.NutritionInfo
import com.thept.app.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class FoodRepositoryImpl(
    private val foodDao: FoodDao,
    private val commonFoodDao: CommonFoodDao,
    private val nutritionApiService: NutritionApiService
) : FoodRepository {

    override fun getFoodEntriesByDate(date: LocalDate): Flow<List<FoodEntry>> {
        return foodDao.getFoodEntriesByDate(date.toString()).map { it.toDomainList() }
    }

    override fun getFoodEntriesByDateAndMeal(
        date: LocalDate,
        mealType: MealType
    ): Flow<List<FoodEntry>> {
        return foodDao.getFoodEntriesByDateAndMeal(date.toString(), mealType.name)
            .map { it.toDomainList() }
    }

    override fun getRecentFoodEntries(limit: Int): Flow<List<FoodEntry>> =
        foodDao.getRecentFoodEntries(limit).map { it.toDomainList() }

    override fun getDailyCalorieTotal(date: LocalDate): Flow<Int> {
        return foodDao.getDailyCalorieTotal(date.toString())
    }

    override fun getDailyMacros(date: LocalDate): Flow<Triple<Double, Double, Double>> {
        return foodDao.getDailyMacros(date.toString()).map { macros ->
            Triple(macros.proteinGrams, macros.carbsGrams, macros.fatGrams)
        }
    }

    override suspend fun addFoodEntry(foodEntry: FoodEntry) {
        foodDao.insert(foodEntry.toEntity())
    }

    override suspend fun updateFoodEntry(foodEntry: FoodEntry) {
        foodDao.update(foodEntry.toEntity())
    }

    override suspend fun deleteFoodEntry(id: Long) {
        foodDao.deleteById(id)
    }

    /**
     * Searches for food items — tries local common foods database first,
     * then falls back to API if available and local results are insufficient.
     */
    override suspend fun searchFood(query: String): List<NutritionInfo> {
        // First, search local common foods database
        val localResults = commonFoodDao.searchFoods(query).toNutritionInfoList()

        // If we have enough local results, return them
        if (localResults.size >= 5) {
            return localResults
        }

        // Try API for additional results
        val apiResults = nutritionApiService.searchFood(query)

        // Combine and deduplicate
        val combined = mutableListOf<NutritionInfo>()
        combined.addAll(localResults)
        apiResults.forEach { apiResult ->
            if (combined.none { it.foodName.equals(apiResult.foodName, ignoreCase = true) }) {
                combined.add(apiResult)
            }
        }

        return combined
    }

    override fun getCalorieHistory(days: Int): Flow<List<Pair<LocalDate, Int>>> {
        val startDate = LocalDate.now().minusDays((days.coerceAtLeast(1) - 1).toLong()).toString()
        return foodDao.getCalorieHistory(startDate).map { tuples ->
            tuples.map { Pair(LocalDate.parse(it.date), it.totalCalories) }
        }
    }
}
