package com.christianrincon.todayonlytodo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

// This is the main Room database holder for the app's local tables and DAOs.
@Database(
    entities = [TaskEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}
