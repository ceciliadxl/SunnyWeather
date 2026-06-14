package com.example.sunnyweather.logic.model

import com.example.sunnyweather.R

class Sky(val info: String, val icon: Int, val bg: Int)

private val sky = mapOf(
    "CLEAR_DAY" to Sky("Sunny", R.drawable.ic_weather_sunny, R.drawable.bg_weather_sunny),
    "CLEAR_NIGHT" to Sky("Clear", R.drawable.ic_weather_sunny, R.drawable.bg_weather_sunny),
    "PARTLY_CLOUDY_DAY" to Sky("Partly Cloudy", R.drawable.ic_weather_cloudy, R.drawable.bg_weather_cloudy),
    "PARTLY_CLOUDY_NIGHT" to Sky("Partly Cloudy", R.drawable.ic_weather_cloudy, R.drawable.bg_weather_cloudy),
    "CLOUDY" to Sky("Cloudy", R.drawable.ic_weather_cloudy, R.drawable.bg_weather_cloudy),
    "WIND" to Sky("Windy", R.drawable.ic_weather_cloudy, R.drawable.bg_weather_cloudy),
    "LIGHT_RAIN" to Sky("Light Rain", R.drawable.ic_weather_rain, R.drawable.bg_weather_rain),
    "MODERATE_RAIN" to Sky("Rain", R.drawable.ic_weather_rain, R.drawable.bg_weather_rain),
    "HEAVY_RAIN" to Sky("Heavy Rain", R.drawable.ic_weather_rain, R.drawable.bg_weather_rain),
    "STORM_RAIN" to Sky("Storm", R.drawable.ic_weather_rain, R.drawable.bg_weather_rain),
    "THUNDER_SHOWER" to Sky("Thunder", R.drawable.ic_weather_rain, R.drawable.bg_weather_rain),
    "SLEET" to Sky("Sleet", R.drawable.ic_weather_rain, R.drawable.bg_weather_rain),
    "LIGHT_SNOW" to Sky("Light Snow", R.drawable.ic_weather_snow, R.drawable.bg_weather_snow),
    "MODERATE_SNOW" to Sky("Snow", R.drawable.ic_weather_snow, R.drawable.bg_weather_snow),
    "HEAVY_SNOW" to Sky("Heavy Snow", R.drawable.ic_weather_snow, R.drawable.bg_weather_snow),
    "STORM_SNOW" to Sky("Snowstorm", R.drawable.ic_weather_snow, R.drawable.bg_weather_snow),
    "HAIL" to Sky("Hail", R.drawable.ic_weather_snow, R.drawable.bg_weather_snow),
    "LIGHT_HAZE" to Sky("Light Haze", R.drawable.ic_weather_fog, R.drawable.bg_weather_fog),
    "MODERATE_HAZE" to Sky("Haze", R.drawable.ic_weather_fog, R.drawable.bg_weather_fog),
    "HEAVY_HAZE" to Sky("Heavy Haze", R.drawable.ic_weather_fog, R.drawable.bg_weather_fog),
    "FOG" to Sky("Fog", R.drawable.ic_weather_fog, R.drawable.bg_weather_fog),
    "DUST" to Sky("Dust", R.drawable.ic_weather_fog, R.drawable.bg_weather_fog)
)

fun getSky(skycon: String): Sky {
    return sky[skycon] ?: sky["CLEAR_DAY"]!!
}
