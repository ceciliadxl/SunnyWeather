package com.example.sunnyweather.util

import com.example.sunnyweather.logic.data.PrefManager

object TemperatureUnitUtil {

    fun format(tempCelsius: Float): String {
        val unit = PrefManager.getTempUnit()
        return if (unit == PrefManager.UNIT_FAHRENHEIT) {
            "${celsiusToFahrenheit(tempCelsius).toInt()} ℉"
        } else {
            "${tempCelsius.toInt()} ℃"
        }
    }

    fun formatRange(minC: Float, maxC: Float): String {
        val unit = PrefManager.getTempUnit()
        return if (unit == PrefManager.UNIT_FAHRENHEIT) {
            "${celsiusToFahrenheit(minC).toInt()} ~ ${celsiusToFahrenheit(maxC).toInt()} ℉"
        } else {
            "${minC.toInt()} ~ ${maxC.toInt()} ℃"
        }
    }

    fun celsiusToFahrenheit(celsius: Float): Float = celsius * 9f / 5f + 32f

    fun unitSymbol(): String =
        if (PrefManager.getTempUnit() == PrefManager.UNIT_FAHRENHEIT) "℉" else "℃"
}
