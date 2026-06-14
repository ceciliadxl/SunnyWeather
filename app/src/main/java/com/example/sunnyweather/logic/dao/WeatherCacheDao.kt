package com.example.sunnyweather.logic.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.sunnyweather.logic.model.WeatherCacheEntity

@Dao
interface WeatherCacheDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCache(cache: WeatherCacheEntity)

    @Query("SELECT * FROM weather_cache WHERE cityName = :cityName ORDER BY updateTime DESC LIMIT 1")
    suspend fun getCacheByCity(cityName: String): WeatherCacheEntity?

    @Query("DELETE FROM weather_cache")
    suspend fun clearAll()
}
