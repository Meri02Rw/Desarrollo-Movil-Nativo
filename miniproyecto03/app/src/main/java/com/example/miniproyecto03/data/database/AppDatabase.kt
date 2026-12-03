package com.example.miniproyecto03.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PublicacionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun publicacionDao(): PublicacionDao
}