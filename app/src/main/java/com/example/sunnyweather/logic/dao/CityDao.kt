package com.example.sunnyweather.logic.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.sunnyweather.logic.model.CityEntity

@Dao
interface CityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCity(city: CityEntity): Long

    @Query("SELECT * FROM cities ORDER BY isDefault DESC, cityName ASC")
    suspend fun getAllCities(): List<CityEntity>

    @Query("SELECT * FROM cities WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefaultCity(): CityEntity?

    @Query("SELECT * FROM cities WHERE lat = :lat AND lng = :lng LIMIT 1")
    suspend fun getCityByLocation(lat: String, lng: String): CityEntity?

    @Query("UPDATE cities SET isDefault = 0")
    suspend fun clearDefault()

    @Query("UPDATE cities SET isDefault = 1 WHERE id = :cityId")
    suspend fun setDefault(cityId: Long)

    @Query("UPDATE cities SET currentTemp = :temp, weatherStatus = :status WHERE id = :cityId")
    suspend fun updateWeatherInfo(cityId: Long, temp: Float, status: String)

    @Query("DELETE FROM cities WHERE id = :cityId")
    suspend fun deleteCity(cityId: Long)

    @Delete
    suspend fun delete(city: CityEntity)
}
