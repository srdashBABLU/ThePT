package com.thept.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.thept.app.data.local.entity.CommonFoodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommonFoodDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(foods: List<CommonFoodEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(food: CommonFoodEntity)

    @Query("SELECT * FROM common_foods WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun findByName(name: String): CommonFoodEntity?

    @Transaction
    suspend fun upsertSearchResults(foods: List<CommonFoodEntity>) {
        foods.forEach { food ->
            val existing = findByName(food.name)
            insert(food.copy(id = existing?.id ?: 0L))
        }
    }

    @Transaction
    suspend fun seedIfEmpty(foods: List<CommonFoodEntity>) {
        if (getCount() == 0) insertAll(foods)
    }

    @Query("SELECT * FROM common_foods WHERE name LIKE '%' || :query || '%' ORDER BY name ASC LIMIT 20")
    suspend fun searchFoods(query: String): List<CommonFoodEntity>

    @Query("SELECT COUNT(*) FROM common_foods")
    suspend fun getCount(): Int
}
