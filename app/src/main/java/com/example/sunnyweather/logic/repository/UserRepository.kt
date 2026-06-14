package com.example.sunnyweather.logic.repository

import com.example.sunnyweather.SunnyWeatherApplication
import com.example.sunnyweather.logic.data.PrefManager
import com.example.sunnyweather.logic.database.WeatherDatabase
import com.example.sunnyweather.logic.model.CityEntity
import com.example.sunnyweather.logic.model.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object UserRepository {

    private val db by lazy { WeatherDatabase.getInstance(SunnyWeatherApplication.context) }

    suspend fun register(
        nickname: String,
        username: String,
        password: String,
        defaultCity: String,
        defaultCityLng: String,
        defaultCityLat: String,
        unit: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        val existing = db.userDao().getUserByUsername(username)
        if (existing != null) {
            return@withContext Result.failure(Exception("Username already exists"))
        }
        val user = UserEntity(
            nickname = nickname,
            username = username,
            password = password,
            defaultCity = defaultCity,
            defaultCityLng = defaultCityLng,
            defaultCityLat = defaultCityLat,
            unit = unit
        )
        val userId = db.userDao().insertUser(user)
        val savedUser = user.copy(id = userId)

        db.cityDao().clearDefault()
        db.cityDao().insertCity(
            CityEntity(
                cityName = defaultCity,
                lat = defaultCityLat,
                lng = defaultCityLng,
                isDefault = true
            )
        )

        PrefManager.setCurrentUserId(userId)
        PrefManager.setLoggedIn(true)
        PrefManager.setTempUnit(unit)
        Result.success(savedUser)
    }

    suspend fun login(username: String, password: String, rememberMe: Boolean): Result<UserEntity> =
        withContext(Dispatchers.IO) {
            val user = db.userDao().getUserByUsername(username)
            if (user == null || user.password != password) {
                return@withContext Result.failure(Exception("Incorrect username or password."))
            }
            PrefManager.setCurrentUserId(user.id)
            PrefManager.setLoggedIn(true)
            PrefManager.setAutoLogin(rememberMe)
            PrefManager.setTempUnit(user.unit)
            Result.success(user)
        }

    suspend fun getCurrentUser(): UserEntity? = withContext(Dispatchers.IO) {
        val userId = PrefManager.getCurrentUserId()
        if (userId < 0) return@withContext null
        db.userDao().getUserById(userId)
    }

    suspend fun updateTempUnit(unit: String) = withContext(Dispatchers.IO) {
        val userId = PrefManager.getCurrentUserId()
        if (userId >= 0) {
            db.userDao().updateUnit(userId, unit)
        }
        PrefManager.setTempUnit(unit)
    }

    fun logout() {
        PrefManager.logout()
    }
}
