package com.example.sunnyweather.logic.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: String,
    val name: String,
    val price: Double,
    val quantity: Int = 1,
    val reason: String = "",
    val imageRes: Int = 0
)
