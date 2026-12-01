package com.thept.app.data.repository

import com.thept.app.data.local.dao.CommonFoodDao
import com.thept.app.data.local.dao.FoodDao
import com.thept.app.data.local.entity.CommonFoodEntity
import com.thept.app.data.local.seed.CommonFoodSeedData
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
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
        // Guarantee the bundled search catalog is ready before looking it up.
        if (commonFoodDao.getCount() == 0) {
            val bundledFoods = withContext(Dispatchers.IO) { CommonFoodSeedData.commonFoods() }
            commonFoodDao.seedIfEmpty(bundledFoods)
        }
        val localResults = commonFoodDao.searchFoods(query).toNutritionInfoList()

        // Local matches return immediately and work without network access.
        if (localResults.isNotEmpty()) {
            return localResults
        }

        // Only use the optional network catalog when the local catalog has no match.
        val apiResults = withTimeoutOrNull(3_000) { nutritionApiService.searchFood(query) }.orEmpty()
        if (apiResults.isNotEmpty()) {
            commonFoodDao.upsertSearchResults(apiResults.map { result ->
                CommonFoodEntity(
                    name = result.foodName,
                    calories = result.calories,
                    proteinGrams = result.proteinGrams,
                    carbsGrams = result.carbsGrams,
                    fatGrams = result.fatGrams,
                    servingSize = result.servingSize,
                    photoUrl = result.photoUrl?.trim()?.takeIf { url ->
                        url.length <= 2048 && url.startsWith("https://", ignoreCase = true)
                    },
                    category = "Online catalog"
                )
            })
        }

        return apiResults
    }

    override fun getCalorieHistory(days: Int): Flow<List<Pair<LocalDate, Int>>> {
        val startDate = LocalDate.now().minusDays((days.coerceAtLeast(1) - 1).toLong()).toString()
        return foodDao.getCalorieHistory(startDate).map { tuples ->
            tuples.map { Pair(LocalDate.parse(it.date), it.totalCalories) }
        }
    }
}
