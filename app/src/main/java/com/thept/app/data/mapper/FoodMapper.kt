package com.thept.app.data.mapper

import com.thept.app.data.local.entity.CommonFoodEntity
import com.thept.app.data.local.entity.FoodEntryEntity
import com.thept.app.domain.model.FoodEntry
import com.thept.app.domain.model.MealType
import com.thept.app.domain.model.NutritionInfo
import java.time.LocalDate

/**
 * Mapper functions for food-related entities and domain models.
 */
object FoodMapper {

    fun FoodEntryEntity.toDomain(): FoodEntry {
        return FoodEntry(
            id = id,
            name = name,
            calories = calories,
            proteinGrams = proteinGrams,
            carbsGrams = carbsGrams,
            fatGrams = fatGrams,
            servingSize = servingSize,
            photoUrl = photoUrl,
            mealType = MealType.valueOf(mealType),
            date = LocalDate.parse(date)
        )
    }

    fun FoodEntry.toEntity(): FoodEntryEntity {
        return FoodEntryEntity(
            id = id,
            name = name,
            calories = calories,
            proteinGrams = proteinGrams,
            carbsGrams = carbsGrams,
            fatGrams = fatGrams,
            servingSize = servingSize,
            photoUrl = photoUrl,
            mealType = mealType.name,
            date = date.toString()
        )
    }

    fun List<FoodEntryEntity>.toDomainList(): List<FoodEntry> {
        return map { it.toDomain() }
    }

    fun CommonFoodEntity.toNutritionInfo(): NutritionInfo {
        return NutritionInfo(
            foodName = name,
            calories = calories,
            proteinGrams = proteinGrams,
            carbsGrams = carbsGrams,
            fatGrams = fatGrams,
            servingSize = servingSize,
            photoUrl = photoUrl
        )
    }

    fun List<CommonFoodEntity>.toNutritionInfoList(): List<NutritionInfo> {
        return map { it.toNutritionInfo() }
    }
}
