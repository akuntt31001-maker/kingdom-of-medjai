package com.example.medjai.storage

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BuildingEntity::class,
        PlayerStateEntity::class,
        GameSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MedjaiDatabase : RoomDatabase() {
    abstract fun medjaiDao(): MedjaiDao

    companion object {
        @Volatile
        private var instance: MedjaiDatabase? = null

        fun getInstance(context: Context): MedjaiDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MedjaiDatabase::class.java,
                    "kingdom_of_medjai.db"
                ).build().also { instance = it }
            }
        }
    }
}
