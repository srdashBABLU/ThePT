package com.thept.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.thept.app.data.local.entity.FoodEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(food: FoodEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(foods: List<FoodEntryEntity>)

    @Update
    suspend fun update(food: FoodEntryEntity)

    @Query("DELETE FROM food_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM food_entries WHERE date = :date ORDER BY createdAt ASC, id ASC")
    fun getFoodEntriesByDate(date: String): Flow<List<FoodEntryEntity>>

    @Query("SELECT * FROM food_entries WHERE date = :date AND mealType = :mealType ORDER BY createdAt ASC, id ASC")
    fun getFoodEntriesByDateAndMeal(date: String, mealType: String): Flow<List<FoodEntryEntity>>

    @Query("SELECT COALESCE(SUM(calories), 0) FROM food_entries WHERE date = :date")
    fun getDailyCalorieTotal(date: String): Flow<Int>

    @Query("""
        SELECT COALESCE(SUM(proteinGrams), 0.0) AS proteinGrams, 
               COALESCE(SUM(carbsGrams), 0.0) AS carbsGrams, 
               COALESCE(SUM(fatGrams), 0.0) AS fatGrams 
        FROM food_entries WHERE date = :date
    """)
    fun getDailyMacros(date: String): Flow<MacroTuple>

    @Query("""
        SELECT date, COALESCE(SUM(calories), 0) as totalCalories 
        FROM food_entries 
        WHERE date >= :startDate 
        GROUP BY date 
        ORDER BY date ASC
    """)
    fun getCalorieHistory(startDate: String): Flow<List<CalorieHistoryTuple>>

    @Query("SELECT * FROM food_entries ORDER BY date DESC, createdAt DESC LIMIT :limit")
    fun getRecentFoodEntries(limit: Int): Flow<List<FoodEntryEntity>>
}

/**
 * Tuple for macro nutrient query results.
 */
data class MacroTuple(
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double
)

/**
 * Tuple for calorie history query results.
 */
data class CalorieHistoryTuple(
    val date: String,
    val totalCalories: Int
)
