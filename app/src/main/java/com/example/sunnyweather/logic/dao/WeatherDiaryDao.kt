package com.example.sunnyweather.logic.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.sunnyweather.logic.model.WeatherDiaryEntity

@Dao
interface WeatherDiaryDao {
    @Insert
    suspend fun insert(diary: WeatherDiaryEntity)

    @Query("SELECT * FROM diary ORDER BY id DESC")
    fun getAll(): LiveData<List<WeatherDiaryEntity>>
    @Delete
    suspend fun delete(diary: WeatherDiaryEntity)
}