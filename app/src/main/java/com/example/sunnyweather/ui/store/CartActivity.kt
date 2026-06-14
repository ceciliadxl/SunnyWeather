package com.example.sunnyweather.ui.store

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sunnyweather.R
import com.example.sunnyweather.logic.repository.StoreRepository
import kotlinx.coroutines.launch

class CartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        val recycler = findViewById<RecyclerView>(R.id.cartRecycler)
        val emptyText = findViewById<TextView>(R.id.cartEmptyText)
        val totalPrice = findViewById<TextView>(R.id.totalPrice)
        val placeOrderBtn = findViewById<Button>(R.id.placeOrderBtn)
        recycler.layoutManager = LinearLayoutManager(this)

        fun refresh() {
            lifecycleScope.launch {
                val items = StoreRepository.getCartItems()
                recycler.adapter = CartAdapter(items) { item ->
                    lifecycleScope.launch {
                        StoreRepository.removeItem(item)
                        refresh()
                    }
                }
                emptyText.visibility = if (items.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
                totalPrice.text = "Total: $${"%.2f".format(items.sumOf { item -> item.price * item.quantity })}"
            }
        }

        placeOrderBtn.setOnClickListener {
            lifecycleScope.launch {
                StoreRepository.clearCart()
                refresh()
            }
        }

        refresh()
    }
}