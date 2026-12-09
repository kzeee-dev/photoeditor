package com.example.photoeditor.data.db

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [PhotoEntity::class, EditVersionEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun photoDao(): PhotoDao
    abstract fun editDao(): EditDao
}
