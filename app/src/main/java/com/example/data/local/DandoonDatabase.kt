package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StageProgressEntity::class,
        StickerEntity::class,
        DailyBrushLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DandoonDatabase : RoomDatabase() {
    abstract fun dentalDao(): DentalDao

    companion object {
        @Volatile
        private var instance: DandoonDatabase? = null

        fun getInstance(context: Context): DandoonDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DandoonDatabase::class.java,
                    "dandoon_shad.db"
                ).build().also { instance = it }
            }
        }
    }
}
