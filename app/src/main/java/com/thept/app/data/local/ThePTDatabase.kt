package com.thept.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.thept.app.data.local.dao.CommonFoodDao
import com.thept.app.data.local.dao.ExerciseDao
import com.thept.app.data.local.dao.FoodDao
import com.thept.app.data.local.dao.UserProfileDao
import com.thept.app.data.local.dao.WeightDao
import com.thept.app.data.local.entity.CommonFoodEntity
import com.thept.app.data.local.entity.ExerciseEntity
import com.thept.app.data.local.entity.FoodEntryEntity
import com.thept.app.data.local.entity.UserProfileEntity
import com.thept.app.data.local.entity.WeightEntity

@Database(
    entities = [
        WeightEntity::class,
        FoodEntryEntity::class,
        ExerciseEntity::class,
        CommonFoodEntity::class,
        UserProfileEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class ThePTDatabase : RoomDatabase() {

    abstract fun weightDao(): WeightDao
    abstract fun foodDao(): FoodDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun commonFoodDao(): CommonFoodDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        const val DATABASE_NAME = "thept_database"
    }
}
