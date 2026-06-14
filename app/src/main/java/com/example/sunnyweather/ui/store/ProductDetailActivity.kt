package com.example.sunnyweather.ui.store

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.sunnyweather.R
import com.example.sunnyweather.logic.model.DailyResponse
import com.example.sunnyweather.logic.model.RealtimeResponse
import com.example.sunnyweather.logic.model.Weather
import com.example.sunnyweather.logic.repository.StoreRepository
import com.example.sunnyweather.util.ProductRecommendUtil
import kotlinx.coroutines.launch

class ProductDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_detail)

        val productId = intent.getStringExtra("product_id") ?: return finish()
        val skycon = intent.getStringExtra("weather_skycon") ?: ""
        val temperature = intent.getFloatExtra("weather_temp", 0f)
        val aqi = intent.getFloatExtra("weather_aqi", 0f)
        val weather = Weather(
            RealtimeResponse.Realtime(
                temperature = temperature,
                skycon = skycon,
                airQuality = RealtimeResponse.AirQuality(RealtimeResponse.AQI(aqi))
            ),
            DailyResponse.Daily(emptyList(), emptyList(), DailyResponse.LifeIndex(emptyList(), emptyList(), emptyList(), emptyList()))
        )
        val product = ProductRecommendUtil.getProductById(productId, weather) ?: return finish()

        findViewById<ImageView>(R.id.detailImage).setImageResource(product.imageRes)
        findViewById<TextView>(R.id.detailName).text = product.name
        findViewById<TextView>(R.id.detailPrice).text = "Price: $${"%.2f".format(product.price)}"
        findViewById<TextView>(R.id.detailReason).text = product.reason

        findViewById<Button>(R.id.addToCartBtn).setOnClickListener {
            lifecycleScope.launch {
                StoreRepository.addToCart(product)
                Toast.makeText(this@ProductDetailActivity, "Added to cart", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this@ProductDetailActivity, CartActivity::class.java))
                finish()
            }
        }
    }
}