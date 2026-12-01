package com.thept.app.core.di

import androidx.room.Room
import com.thept.app.data.local.ThePTDatabase
import com.thept.app.data.local.migration.DatabaseMigrations
import com.thept.app.data.local.seed.CommonFoodSeedData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * Koin module for Room database and DAO dependencies.
 */
val databaseModule = module {

    // Application-scoped coroutine scope for database operations
    single { CoroutineScope(SupervisorJob() + Dispatchers.IO) }

    // Room Database singleton
    single {
        Room.databaseBuilder(
            androidContext(),
            ThePTDatabase::class.java,
            ThePTDatabase.DATABASE_NAME
        )
            .addMigrations(
                DatabaseMigrations.MIGRATION_1_2,
                DatabaseMigrations.MIGRATION_2_3,
                DatabaseMigrations.MIGRATION_3_4
            )
            .build()
            .also { database ->
                // Seed common foods on first launch
                get<CoroutineScope>().launch {
                    database.commonFoodDao().seedIfEmpty(CommonFoodSeedData.commonFoods())
                }
            }
    }

    // DAOs
    single { get<ThePTDatabase>().weightDao() }
    single { get<ThePTDatabase>().foodDao() }
    single { get<ThePTDatabase>().exerciseDao() }
    single { get<ThePTDatabase>().commonFoodDao() }
    single { get<ThePTDatabase>().userProfileDao() }
}
