package com.example.sunnyweather.logic.repository

import com.example.sunnyweather.SunnyWeatherApplication
import com.example.sunnyweather.logic.database.WeatherDatabase
import com.example.sunnyweather.logic.model.CityEntity
import com.example.sunnyweather.logic.model.Place
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object CityRepository {

    private val db by lazy { WeatherDatabase.getInstance(SunnyWeatherApplication.context) }

    suspend fun getAllCities(): List<CityEntity> = withContext(Dispatchers.IO) {
        db.cityDao().getAllCities()
    }

    suspend fun getDefaultCity(): CityEntity? = withContext(Dispatchers.IO) {
        db.cityDao().getDefaultCity()
    }

    suspend fun addCity(place: Place, country: String = ""): CityEntity = withContext(Dispatchers.IO) {
        val existing = db.cityDao().getCityByLocation(place.location.lat, place.location.lng)
        if (existing != null) return@withContext existing
        val city = CityEntity(
            cityName = place.name,
            country = country.ifEmpty { place.address },
            lat = place.location.lat,
            lng = place.location.lng
        )
        val id = db.cityDao().insertCity(city)
        city.copy(id = id)
    }

    suspend fun addCityFromCoords(cityName: String, lat: String, lng: String, country: String = ""): CityEntity =
        withContext(Dispatchers.IO) {
            val existing = db.cityDao().getCityByLocation(lat, lng)
            if (existing != null) return@withContext existing
            val city = CityEntity(cityName = cityName, country = country, lat = lat, lng = lng)
            val id = db.cityDao().insertCity(city)
            city.copy(id = id)
        }

    suspend fun deleteCity(cityId: Long): Boolean = withContext(Dispatchers.IO) {
        val city = db.cityDao().getAllCities().find { it.id == cityId } ?: return@withContext false
        if (city.isDefault) return@withContext false
        db.cityDao().deleteCity(cityId)
        true
    }

    suspend fun setDefaultCity(cityId: Long) = withContext(Dispatchers.IO) {
        db.cityDao().clearDefault()
        db.cityDao().setDefault(cityId)
        val city = db.cityDao().getAllCities().find { it.id == cityId }
        if (city != null) {
            val user = UserRepository.getCurrentUser()
            if (user != null) {
                db.userDao().updateDefaultCity(user.id, city.cityName, city.lng, city.lat)
            }
        }
    }

    suspend fun updateCityWeather(cityId: Long, temp: Float, status: String) = withContext(Dispatchers.IO) {
        db.cityDao().updateWeatherInfo(cityId, temp, status)
    }
}
