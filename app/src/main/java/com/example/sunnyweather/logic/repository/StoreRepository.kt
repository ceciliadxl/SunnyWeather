package com.example.sunnyweather.logic.repository

import com.example.sunnyweather.SunnyWeatherApplication
import com.example.sunnyweather.logic.database.WeatherDatabase
import com.example.sunnyweather.logic.model.CartItemEntity
import com.example.sunnyweather.logic.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object StoreRepository {

    private val db by lazy { WeatherDatabase.getInstance(SunnyWeatherApplication.context) }

    suspend fun getCartItems(): List<CartItemEntity> = withContext(Dispatchers.IO) {
        db.cartDao().getAllItems()
    }

    suspend fun addToCart(product: Product) = withContext(Dispatchers.IO) {
        val existing = db.cartDao().getItemByProductId(product.id)
        if (existing != null) {
            db.cartDao().updateItem(existing.copy(quantity = existing.quantity + 1))
        } else {
            db.cartDao().insertItem(
                CartItemEntity(
                    productId = product.id,
                    name = product.name,
                    price = product.price,
                    reason = product.reason,
                    imageRes = product.imageRes
                )
            )
        }
    }

    suspend fun updateQuantity(item: CartItemEntity, quantity: Int) = withContext(Dispatchers.IO) {
        if (quantity <= 0) {
            db.cartDao().deleteItem(item)
        } else {
            db.cartDao().updateItem(item.copy(quantity = quantity))
        }
    }

    suspend fun removeItem(item: CartItemEntity) = withContext(Dispatchers.IO) {
        db.cartDao().deleteItem(item)
    }

    suspend fun clearCart() = withContext(Dispatchers.IO) {
        db.cartDao().clearCart()
    }

    suspend fun getCartTotal(): Double = withContext(Dispatchers.IO) {
        db.cartDao().getAllItems().sumOf { it.price * it.quantity }
    }
}
