package com.example.sunnyweather.logic.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nickname: String,
    val username: String,
    val password: String,
    val defaultCity: String,
    val defaultCityLng: String = "",
    val defaultCityLat: String = "",
    val unit: String = "C"
)
