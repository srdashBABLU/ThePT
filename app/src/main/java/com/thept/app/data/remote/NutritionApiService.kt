package com.thept.app.data.remote

import com.thept.app.data.remote.dto.NutritionSearchResponse
import com.thept.app.domain.model.NutritionInfo
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import kotlinx.coroutines.CancellationException

/**
 * Network service for nutrition-related API calls using Ktor.
 * Uses Nutritionix API format — configure with your own API key.
 */
class NutritionApiService(
    private val client: HttpClient
) {
    companion object {
        // TODO: Replace with your actual API key and App ID
        private const val BASE_URL = "https://trackapi.nutritionix.com/v2"
        private const val APP_ID = ""
        private const val APP_KEY = ""
    }

    /**
     * Searches for foods matching the query string.
     * Returns empty list if API keys are not configured.
     */
    suspend fun searchFood(query: String): List<NutritionInfo> {
        if (APP_ID.isBlank() || APP_KEY.isBlank()) {
            return emptyList() // API not configured, fall back to local
        }

        return try {
            val response: NutritionSearchResponse = client.get("$BASE_URL/search/instant") {
                header("x-app-id", APP_ID)
                header("x-app-key", APP_KEY)
                parameter("query", query)
            }.body()

            val results = mutableListOf<NutritionInfo>()

            response.common.forEach { item ->
                results.add(
                    NutritionInfo(
                        foodName = item.foodName,
                        brandName = item.brandName,
                        calories = item.calories.toInt(),
                        proteinGrams = item.protein,
                        carbsGrams = item.carbs,
                        fatGrams = item.fat,
                        servingSize = "${item.servingQty} ${item.servingUnit}",
                        servingUnit = item.servingUnit,
                        photoUrl = item.photo?.thumb
                    )
                )
            }

            response.branded.take(10).forEach { item ->
                results.add(
                    NutritionInfo(
                        foodName = item.foodName,
                        brandName = item.brandName,
                        calories = item.calories.toInt(),
                        proteinGrams = item.protein,
                        carbsGrams = item.carbs,
                        fatGrams = item.fat,
                        servingSize = "${item.servingQty} ${item.servingUnit}",
                        servingUnit = item.servingUnit,
                        photoUrl = item.photo?.thumb
                    )
                )
            }

            results
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyList() // Graceful fallback on network error
        }
    }
}
