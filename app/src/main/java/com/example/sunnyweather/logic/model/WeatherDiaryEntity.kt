package com.example.sunnyweather.logic.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diary")
data class WeatherDiaryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val imageUri: String,
//    val city: String,
    val time: String
)