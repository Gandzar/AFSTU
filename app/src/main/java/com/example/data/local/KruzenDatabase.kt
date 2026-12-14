package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ProjectEntity::class,
        SkillEntity::class,
        StudioPresetEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class KruzenDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun skillDao(): SkillDao
    abstract fun presetDao(): PresetDao

    companion object {
        @Volatile
        private var INSTANCE: KruzenDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE projects ADD COLUMN renderStyleKey TEXT NOT NULL DEFAULT 'REALISTIC_HUMAN'")
                db.execSQL("ALTER TABLE projects ADD COLUMN personTypeKey TEXT NOT NULL DEFAULT 'INDO_CASUAL_GIRL'")
                db.execSQL("ALTER TABLE projects ADD COLUMN referenceSlotsJson TEXT NOT NULL DEFAULT '[]'")

                db.execSQL("ALTER TABLE skills ADD COLUMN iconKey TEXT NOT NULL DEFAULT 'auto_awesome'")
                db.execSQL("ALTER TABLE skills ADD COLUMN isCustomTemplate INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE skills ADD COLUMN renderStyleHint TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE skills ADD COLUMN personTypeHint TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE skills ADD COLUMN motionTextGuide TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE skills ADD COLUMN soundDesignGuide TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): KruzenDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KruzenDatabase::class.java,
                    "kruzen_affiliate_studio.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
