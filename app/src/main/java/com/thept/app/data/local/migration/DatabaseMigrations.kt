package com.thept.app.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Explicit, additive migrations so user history survives app upgrades. */
object DatabaseMigrations {

    // Version 2 shipped with the same tables as version 1.
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) = Unit
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_weight_entries_date_createdAt` ON `weight_entries` (`date`, `createdAt`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_food_entries_date_createdAt` ON `food_entries` (`date`, `createdAt`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_food_entries_date_mealType_createdAt` ON `food_entries` (`date`, `mealType`, `createdAt`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_entries_date_createdAt` ON `exercise_entries` (`date`, `createdAt`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_entries_date_category_createdAt` ON `exercise_entries` (`date`, `category`, `createdAt`)")
        }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `food_entries` ADD COLUMN `photoUrl` TEXT")
            db.execSQL("ALTER TABLE `common_foods` ADD COLUMN `photoUrl` TEXT")
        }
    }
}
