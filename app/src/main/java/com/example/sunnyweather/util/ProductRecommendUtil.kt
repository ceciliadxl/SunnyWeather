package com.example.sunnyweather.util

import com.example.sunnyweather.R
import com.example.sunnyweather.logic.model.Product
import com.example.sunnyweather.logic.model.Weather

object ProductRecommendUtil {

    fun getRecommendedProducts(weather: Weather?): List<Product> {
        if (weather == null) return defaultProducts()
        val skycon = weather.realtime.skycon
        val temp = weather.realtime.temperature
        val aqi = weather.realtime.airQuality.aqi.chn

        val products = mutableListOf<Product>()

        when {
            skycon.contains("RAIN") -> {
                products.add(Product("umbrella", "Umbrella", 9.99, "Light rain is expected today.", R.drawable.ic_product_umbrella, "rain"))
                products.add(Product("raincoat", "Raincoat", 29.99, "Stay dry in rainy weather.", R.drawable.ic_product_raincoat, "rain"))
                products.add(Product("waterproof_shoes", "Waterproof Shoes", 49.99, "Keep your feet dry.", R.drawable.ic_product_shoes, "rain"))
                products.add(Product("towel", "Quick Dry Towel", 11.99, "Useful for wet weather.", R.drawable.ic_product_towel, "rain"))
            }
            skycon.contains("CLEAR") && temp > 25 -> {
                products.add(Product("sunscreen", "Sunscreen", 12.99, "High UV protection needed.", R.drawable.ic_product_sunscreen, "uv"))
                products.add(Product("sunglasses", "Sunglasses", 19.99, "Protect your eyes from UV.", R.drawable.ic_product_sunglasses, "uv"))
                products.add(Product("sun_hat", "Sun Hat", 14.99, "Stay cool under the sun.", R.drawable.ic_product_hat, "hot"))
                products.add(Product("fan", "Mini Fan", 24.99, "Keep cool outdoors.", R.drawable.ic_product_towel, "hot"))
            }
            temp < 10 -> {
                products.add(Product("scarf", "Scarf", 15.99, "Keep warm in cold weather.", R.drawable.ic_product_scarf, "cold"))
                products.add(Product("gloves", "Gloves", 11.99, "Protect your hands from cold.", R.drawable.ic_product_gloves, "cold"))
                products.add(Product("warm_coat", "Warm Coat", 79.99, "Essential for cold days.", R.drawable.ic_product_coat, "cold"))
                products.add(Product("thermal", "Thermal Underwear", 39.99, "Extra warmth for winter.", R.drawable.ic_product_coat, "cold"))
            }
            temp > 30 -> {
                products.add(Product("water_bottle", "Water Bottle", 8.99, "Stay hydrated in hot weather.", R.drawable.ic_product_bottle, "hot"))
                products.add(Product("cooling_towel", "Cooling Towel", 6.99, "Cool down on hot days.", R.drawable.ic_product_towel, "hot"))
                products.add(Product("sun_hat", "Sun Hat", 14.99, "Block the sun.", R.drawable.ic_product_hat, "hot"))
                products.add(Product("portable_fan", "Portable Fan", 32.99, "Beat the heat on the go.", R.drawable.ic_product_towel, "hot"))
            }
            else -> products.addAll(defaultProducts())
        }

        if (aqi > 100) {
            products.add(Product("mask", "Air Filter Mask", 5.99, "Poor air quality today.", R.drawable.ic_product_mask, "aqi"))
            products.add(Product("purifier", "Air Purifier", 129.99, "Improve indoor air quality.", R.drawable.ic_product_purifier, "aqi"))
        }

        return products.distinctBy { it.id }
    }

    private fun defaultProducts() = listOf(
        Product("umbrella", "Umbrella", 9.99, "Handy for unexpected rain.", R.drawable.ic_product_umbrella),
        Product("sunscreen", "Sunscreen", 12.99, "Daily UV protection.", R.drawable.ic_product_sunscreen),
        Product("water_bottle", "Water Bottle", 8.99, "Stay hydrated.", R.drawable.ic_product_bottle),
        Product("towel", "Quick Dry Towel", 11.99, "A practical everyday choice.", R.drawable.ic_product_towel),
        Product("mask", "Air Filter Mask", 5.99, "Useful for dusty days.", R.drawable.ic_product_mask)
    )

    fun getProductById(id: String, weather: Weather?): Product? =
        getRecommendedProducts(weather).find { it.id == id }
            ?: defaultProducts().find { it.id == id }
}