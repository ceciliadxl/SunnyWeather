package com.example.sunnyweather.ui.store

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sunnyweather.R
import com.example.sunnyweather.logic.model.Product
import com.example.sunnyweather.ui.main.MainViewModel
import com.example.sunnyweather.util.ProductRecommendUtil
import com.google.android.material.floatingactionbutton.FloatingActionButton

class StoreFragment : Fragment() {

    private val mainViewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_store, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val recycler = view.findViewById<RecyclerView>(R.id.productRecycler)
        val cartFab = view.findViewById<FloatingActionButton>(R.id.cartFab)
        recycler.layoutManager = LinearLayoutManager(context)

        fun updateProducts() {
            val weather = mainViewModel.currentWeather.value
            val products = ProductRecommendUtil.getRecommendedProducts(weather)
            recycler.adapter = ProductAdapter(products) { product ->
                val intent = Intent(context, ProductDetailActivity::class.java).apply {
                    putExtra("product_id", product.id)
                    putExtra("weather_skycon", weather?.realtime?.skycon ?: "")
                    putExtra("weather_temp", weather?.realtime?.temperature ?: 0f)
                    putExtra("weather_aqi", weather?.realtime?.airQuality?.aqi?.chn ?: 0f)
                }
                startActivity(intent)
            }
        }

        updateProducts()
        mainViewModel.currentWeather.observe(viewLifecycleOwner) { updateProducts() }

        cartFab.setOnClickListener {
            startActivity(Intent(context, CartActivity::class.java))
        }
    }
}

class ProductAdapter(
    private val products: List<Product>,
    private val onClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: android.widget.TextView = view.findViewById(R.id.productName)
        val price: android.widget.TextView = view.findViewById(R.id.productPrice)
        val reason: android.widget.TextView = view.findViewById(R.id.productReason)
        val image: android.widget.ImageView = view.findViewById(R.id.productImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = products[position]
        holder.name.text = product.name
        holder.price.text = "$${"%.2f".format(product.price)}"
        holder.reason.text = product.reason
        holder.image.setImageResource(product.imageRes)
        holder.itemView.setOnClickListener { onClick(product) }
    }

    override fun getItemCount() = products.size
}
