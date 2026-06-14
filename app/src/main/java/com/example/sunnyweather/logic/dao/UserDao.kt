package com.example.sunnyweather.logic.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.sunnyweather.logic.model.UserEntity

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserEntity?

    @Query("UPDATE users SET unit = :unit WHERE id = :userId")
    suspend fun updateUnit(userId: Long, unit: String)

    @Query("UPDATE users SET defaultCity = :city, defaultCityLng = :lng, defaultCityLat = :lat WHERE id = :userId")
    suspend fun updateDefaultCity(userId: Long, city: String, lng: String, lat: String)
}
