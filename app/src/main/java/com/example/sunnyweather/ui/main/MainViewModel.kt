package com.example.sunnyweather.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sunnyweather.logic.model.CityEntity
import com.example.sunnyweather.logic.model.UserEntity
import com.example.sunnyweather.logic.model.Weather
import com.example.sunnyweather.logic.repository.CityRepository
import com.example.sunnyweather.logic.repository.UserRepository
import com.example.sunnyweather.ui.weather.WeatherViewModel
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    val weatherViewModel = WeatherViewModel()

    var locationLng = ""
    var locationLat = ""
    var placeName = ""

    private val _currentUser = MutableLiveData<UserEntity?>()
    val currentUser: LiveData<UserEntity?> = _currentUser

    private val _currentWeather = MutableLiveData<Weather?>()
    val currentWeather: LiveData<Weather?> = _currentWeather

    val weatherLiveData = weatherViewModel.weatherLiveData

    init {
        weatherLiveData.observeForever { result ->
            result.getOrNull()?.let { _currentWeather.postValue(it) }
        }
    }

    fun loadCurrentUser() {
        viewModelScope.launch {
            _currentUser.value = UserRepository.getCurrentUser()
        }
    }

    fun refreshWeather() {
        if (locationLng.isNotEmpty() && locationLat.isNotEmpty()) {
            weatherViewModel.refreshWeather(locationLng, locationLat, placeName)
        }
    }

    fun getCurrentWeather(): Weather? = currentWeather.value

    fun switchCity(city: CityEntity) {
        locationLng = city.lng
        locationLat = city.lat
        placeName = city.cityName
        refreshWeather()
    }

    fun switchCity(lng: String, lat: String, name: String) {
        locationLng = lng
        locationLat = lat
        placeName = name
        refreshWeather()
    }

    fun onWeatherLoaded(weather: Weather) {
        _currentWeather.value = weather
        viewModelScope.launch {
            val cities = CityRepository.getAllCities()
            val city = cities.find { it.lat == locationLat && it.lng == locationLng }
            if (city != null) {
                CityRepository.updateCityWeather(
                    city.id,
                    weather.realtime.temperature,
                    weather.realtime.skycon
                )
            }
        }
    }

    suspend fun initDefaultCity() {
        val defaultCity = CityRepository.getDefaultCity()
        val user = UserRepository.getCurrentUser()
        if (defaultCity != null) {
            locationLng = defaultCity.lng
            locationLat = defaultCity.lat
            placeName = defaultCity.cityName
        } else if (user != null && user.defaultCityLng.isNotEmpty()) {
            locationLng = user.defaultCityLng
            locationLat = user.defaultCityLat
            placeName = user.defaultCity
        }
    }
}
