package com.example.sunnyweather.ui.store

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.sunnyweather.R
import com.example.sunnyweather.logic.model.CartItemEntity

class CartAdapter(
    private val items: List<CartItemEntity>,
    private val onRemoveClick: (CartItemEntity) -> Unit
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.cartItemName)
        val price: TextView = view.findViewById(R.id.cartItemPrice)
        val qty: TextView = view.findViewById(R.id.cartItemQty)
        val removeBtn: ImageButton = view.findViewById(R.id.cartItemRemove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.name.text = item.name
        holder.price.text = "$${"%.2f".format(item.price)}"
        holder.qty.text = "x${item.quantity}"
        holder.removeBtn.setOnClickListener { onRemoveClick(item) }
    }

    override fun getItemCount() = items.size
}