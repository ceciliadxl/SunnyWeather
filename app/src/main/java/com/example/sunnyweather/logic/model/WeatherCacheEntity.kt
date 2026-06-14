package com.example.sunnyweather.logic.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cityName: String,
    val weatherJson: String,
    val updateTime: Long = System.currentTimeMillis()
)
