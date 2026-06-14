package com.example.sunnyweather.logic.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.sunnyweather.logic.dao.CartDao
import com.example.sunnyweather.logic.dao.CityDao
import com.example.sunnyweather.logic.dao.UserDao
import com.example.sunnyweather.logic.dao.WeatherCacheDao
import com.example.sunnyweather.logic.dao.WeatherDao
import com.example.sunnyweather.logic.dao.WeatherDiaryDao
import com.example.sunnyweather.logic.model.AirQualityConverter
import com.example.sunnyweather.logic.model.CartItemEntity
import com.example.sunnyweather.logic.model.CityEntity
import com.example.sunnyweather.logic.model.DateConverter
import com.example.sunnyweather.logic.model.LifeIndexConverter
import com.example.sunnyweather.logic.model.ListConverter
import com.example.sunnyweather.logic.model.UserEntity
import com.example.sunnyweather.logic.model.WeatherCacheEntity
import com.example.sunnyweather.logic.model.WeatherDiaryEntity
import com.example.sunnyweather.logic.model.WeatherEntity

@Database(
    entities = [
        WeatherEntity::class,
        UserEntity::class,
        CityEntity::class,
        WeatherCacheEntity::class,
        CartItemEntity::class,
        WeatherDiaryEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(ListConverter::class, DateConverter::class, AirQualityConverter::class, LifeIndexConverter::class)
abstract class WeatherDatabase : RoomDatabase() {

    abstract fun weatherDao(): WeatherDao
    abstract fun userDao(): UserDao
    abstract fun cityDao(): CityDao
    abstract fun weatherCacheDao(): WeatherCacheDao
    abstract fun cartDao(): CartDao
    abstract fun weatherDiaryDao(): WeatherDiaryDao

    companion object {
        @Volatile
        private var instance: WeatherDatabase? = null

        fun getInstance(context: Context): WeatherDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context).also { instance = it }
            }
        }

        private fun buildDatabase(context: Context): WeatherDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                WeatherDatabase::class.java,
                "weather_database"
            ).fallbackToDestructiveMigration().build()
        }
    }
}
