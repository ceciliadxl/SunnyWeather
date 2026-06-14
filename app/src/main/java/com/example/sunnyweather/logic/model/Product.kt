package com.example.sunnyweather.logic.model

data class Product(
    val id: String,
    val name: String,
    val price: Double,
    val reason: String,
    val imageRes: Int,
    val category: String = ""
)
