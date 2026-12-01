package com.thept.app.core.di

import androidx.room.Room
import com.thept.app.data.local.ThePTDatabase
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
            .addCallback(ThePTDatabase.getPrepopulateCallback(get()))
            .addMigrations(ThePTDatabase.MIGRATION_1_2, ThePTDatabase.MIGRATION_2_3)
            .build()
            .also { database ->
                // Seed common foods on first launch
                get<CoroutineScope>().launch {
                    val count = database.commonFoodDao().getCount()
                    if (count == 0) {
                        database.commonFoodDao().insertAll(ThePTDatabase.getCommonFoods())
                    }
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
