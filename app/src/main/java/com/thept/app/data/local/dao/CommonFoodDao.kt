package com.thept.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.thept.app.data.local.entity.CommonFoodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommonFoodDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(foods: List<CommonFoodEntity>)

    @Query("SELECT * FROM common_foods WHERE name LIKE '%' || :query || '%' ORDER BY name ASC LIMIT 20")
    suspend fun searchFoods(query: String): List<CommonFoodEntity>

    @Query("SELECT COUNT(*) FROM common_foods")
    suspend fun getCount(): Int
}
