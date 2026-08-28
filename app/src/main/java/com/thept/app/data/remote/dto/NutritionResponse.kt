package com.thept.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTOs for the Nutritionix API (or compatible nutrition API) responses.
 */

@Serializable
data class NutritionSearchResponse(
    @SerialName("common")
    val common: List<NutritionFoodItem> = emptyList(),
    @SerialName("branded")
    val branded: List<NutritionFoodItem> = emptyList()
)

@Serializable
data class NutritionFoodItem(
    @SerialName("food_name")
    val foodName: String = "",
    @SerialName("brand_name")
    val brandName: String? = null,
    @SerialName("nf_calories")
    val calories: Double = 0.0,
    @SerialName("nf_protein")
    val protein: Double = 0.0,
    @SerialName("nf_total_carbohydrate")
    val carbs: Double = 0.0,
    @SerialName("nf_total_fat")
    val fat: Double = 0.0,
    @SerialName("serving_unit")
    val servingUnit: String = "",
    @SerialName("serving_qty")
    val servingQty: Double = 1.0,
    @SerialName("photo")
    val photo: NutritionPhoto? = null
)

@Serializable
data class NutritionPhoto(
    @SerialName("thumb")
    val thumb: String? = null,
    @SerialName("highres")
    val highres: String? = null
)
