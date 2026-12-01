package com.thept.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.thept.app.data.local.entity.WeightEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(weight: WeightEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(weights: List<WeightEntity>)

    @Update
    suspend fun update(weight: WeightEntity)

    @Query("DELETE FROM weight_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM weight_entries ORDER BY date DESC, createdAt DESC")
    fun getAllWeights(): Flow<List<WeightEntity>>

    @Query("SELECT * FROM weight_entries WHERE date >= :startDate ORDER BY date ASC, createdAt ASC")
    fun getWeightsSince(startDate: String): Flow<List<WeightEntity>>

    @Query("SELECT * FROM weight_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC, createdAt ASC")
    fun getWeightsBetween(startDate: String, endDate: String): Flow<List<WeightEntity>>

    @Query("SELECT * FROM weight_entries ORDER BY date DESC, createdAt DESC LIMIT 1")
    fun getLatestWeight(): Flow<WeightEntity?>

    @Query("SELECT * FROM weight_entries ORDER BY date DESC, createdAt DESC LIMIT :limit")
    fun getRecentWeights(limit: Int): Flow<List<WeightEntity>>
}
