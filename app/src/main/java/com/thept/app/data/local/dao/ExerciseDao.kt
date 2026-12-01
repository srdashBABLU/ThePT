package com.thept.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.thept.app.data.local.entity.ExerciseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exercise: ExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(exercises: List<ExerciseEntity>)

    @Update
    suspend fun update(exercise: ExerciseEntity)

    @Query("DELETE FROM exercise_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM exercise_entries WHERE date = :date ORDER BY createdAt ASC, id ASC")
    fun getExercisesByDate(date: String): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercise_entries ORDER BY date DESC, createdAt DESC, id DESC LIMIT :limit")
    fun getRecentExercises(limit: Int): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercise_entries WHERE date = :date AND category = :category ORDER BY createdAt ASC, id ASC")
    fun getExercisesByDateAndCategory(date: String, category: String): Flow<List<ExerciseEntity>>

    @Query("SELECT COALESCE(SUM(durationMinutes), 0) FROM exercise_entries WHERE date = :date")
    fun getDailyExerciseMinutes(date: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(caloriesBurned), 0) FROM exercise_entries WHERE date = :date")
    fun getDailyCaloriesBurned(date: String): Flow<Int>

    @Query("SELECT * FROM exercise_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC, createdAt ASC, id ASC")
    fun getExercisesBetweenDates(startDate: String, endDate: String): Flow<List<ExerciseEntity>>
}
