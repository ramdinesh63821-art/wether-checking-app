package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.FavoriteLocationDao
import com.example.data.local.dao.UserDao
import com.example.data.local.dao.WeatherReportDao
import com.example.data.local.entity.FavoriteLocationEntity
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.WeatherReportEntity

@Database(
    entities = [
        UserEntity::class,
        FavoriteLocationEntity::class,
        WeatherReportEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun favoriteLocationDao(): FavoriteLocationDao
    abstract fun weatherReportDao(): WeatherReportDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "weather_tracking.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
