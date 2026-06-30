package com.example.gymprogress.di.migration

// Puedes poner esto en tu DatabaseModule.kt o en un archivo dedicado a las migraciones.
// Por ejemplo, en un archivo Migrations.kt dentro de tu paquete com.di o com.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase


val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `body_measurements` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, 
                `profileId` INTEGER NOT NULL, 
                `date` INTEGER NOT NULL, 
                `armCircumference` REAL, 
                `chestCircumference` REAL, 
                `waistCircumference` REAL, 
                `hipCircumference` REAL, 
                `thighCircumference` REAL, 
                `calfCircumference` REAL, 
                `bodyFatPercentage` REAL,
                FOREIGN KEY(`profileId`) REFERENCES `profile`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """.trimIndent())


        db.execSQL("CREATE INDEX IF NOT EXISTS `index_body_measurements_profileId_date` ON `body_measurements` (`profileId`, `date`)")
    }
}

val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `meals` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, 
                `name` TEXT NOT NULL, 
                `calories` REAL NOT NULL, 
                `protein` REAL NOT NULL, 
                `carbs` REAL NOT NULL, 
                `fats` REAL NOT NULL, 
                `date` TEXT NOT NULL, 
                `timestamp` INTEGER NOT NULL
            )
        """.trimIndent())
    }
}

val MIGRATION_10_11 = object : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `daily_steps` (
                `date` TEXT PRIMARY KEY NOT NULL, 
                `steps` INTEGER NOT NULL,
                `timestamp` INTEGER NOT NULL
            )
        """.trimIndent())
    }
}




