package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProjectEntity::class,
        SkillEntity::class,
        StudioPresetEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KruzenDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun skillDao(): SkillDao
    abstract fun presetDao(): PresetDao

    companion object {
        @Volatile
        private var INSTANCE: KruzenDatabase? = null

        fun getInstance(context: Context): KruzenDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KruzenDatabase::class.java,
                    "kruzen_affiliate_studio.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
