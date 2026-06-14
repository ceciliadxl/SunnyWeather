package com.example.sunnyweather.util

import com.example.sunnyweather.logic.model.DailyResponse
import com.example.sunnyweather.logic.model.RealtimeResponse
import com.example.sunnyweather.logic.model.Weather
import com.example.sunnyweather.logic.model.getSky

data class LifeAdvice(
    val title: String,
    val shortDesc: String,
    val detailDesc: String,
    val iconRes: Int
)

object WeatherAdviceUtil {

    fun getGreeting(nickname: String, weather: Weather): String {
        val skycon = weather.realtime.skycon
        val temp = weather.realtime.temperature
        val sky = getSky(skycon)
        val uvDesc = weather.daily.lifeIndex.ultraviolet.firstOrNull()?.desc ?: ""

        return when {
            skycon.contains("HEAVY_RAIN") || skycon == "STORM_RAIN" ->
                "Heavy rain is expected. Please avoid unnecessary outdoor activities."
            skycon.contains("RAIN") || skycon == "THUNDER_SHOWER" ->
                "It may rain today. Remember to take an umbrella."
            skycon.contains("SNOW") ->
                "It may snow today. Please keep warm."
            skycon.contains("CLEAR") && !skycon.contains("NIGHT") ->
                "Good day, $nickname. It is sunny today. Enjoy the sunshine!"
            skycon.contains("CLOUDY") || skycon.contains("PARTLY") ->
                "The weather is cloudy today. Have a comfortable day."
            temp < 5 ->
                "It is cold today. Please wear warm clothes."
            uvDesc.contains("强") || uvDesc.contains("高") || uvDesc.contains("High", ignoreCase = true) ->
                "UV level is high. Remember to use sun protection."
            else -> "Good day, $nickname. ${sky.info} today. Have a great day!"
        }
    }

    fun getLifeAdvices(weather: Weather): List<LifeAdvice> {
        val lifeIndex = weather.daily.lifeIndex
        val skycon = weather.realtime.skycon
        val temp = weather.realtime.temperature
        val aqi = weather.realtime.airQuality.aqi.chn

        val dressing = lifeIndex.dressing.firstOrNull()?.desc
            ?: if (temp < 10) "Wear a warm coat." else if (temp > 28) "Wear light clothing." else "Dress comfortably."

        val uv = lifeIndex.ultraviolet.firstOrNull()?.desc
            ?: if (skycon.contains("CLEAR")) "UV is high. Use sunscreen." else "UV is moderate."

        val carWash = lifeIndex.carWashing.firstOrNull()?.desc
            ?: if (skycon.contains("RAIN")) "Not suitable for car washing." else "Good day to wash your car."

        val coldRisk = lifeIndex.coldRisk.firstOrNull()?.desc
            ?: if (temp < 10) "High risk of catching a cold." else "Low cold risk."

        val travel = when {
            skycon.contains("HEAVY") || skycon == "STORM_RAIN" ->
                "Avoid unnecessary travel due to severe weather."
            skycon.contains("RAIN") -> "Roads may be slippery. Drive carefully."
            skycon.contains("SNOW") -> "Snow may affect travel. Plan ahead."
            else -> "Good conditions for outdoor activities."
        }

        val umbrella = when {
            skycon.contains("RAIN") || skycon == "THUNDER_SHOWER" ->
                "Rain is expected today. It is recommended to carry an umbrella when going out."
            else -> "No rain expected. Umbrella not needed."
        }

        return listOf(
            LifeAdvice("Clothing Advice", dressing, dressing, android.R.drawable.ic_menu_gallery),
            LifeAdvice("UV Protection", uv, uv, android.R.drawable.ic_menu_compass),
            LifeAdvice("Car Washing", carWash, carWash, android.R.drawable.ic_menu_directions),
            LifeAdvice("Cold Risk", coldRisk, coldRisk, android.R.drawable.ic_menu_info_details),
            LifeAdvice("Travel Advice", travel, travel, android.R.drawable.ic_menu_mapmode),
            LifeAdvice("Umbrella Reminder", umbrella, umbrella, android.R.drawable.ic_menu_my_calendar)
        )
    }

    fun generateHourlyForecast(weather: Weather): List<HourlyItem> {
        val baseTemp = weather.realtime.temperature
        val skycon = weather.realtime.skycon
        val calendar = java.util.Calendar.getInstance()
        val items = mutableListOf<HourlyItem>()
        for (i in 0 until 12) {
            calendar.add(java.util.Calendar.HOUR_OF_DAY, if (i == 0) 0 else 1)
            val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)
            val tempVariation = baseTemp + (i % 5) - 2
            items.add(HourlyItem("$hour:00", skycon, tempVariation))
        }
        return items
    }

    data class HourlyItem(val time: String, val skycon: String, val temperature: Float)
}
