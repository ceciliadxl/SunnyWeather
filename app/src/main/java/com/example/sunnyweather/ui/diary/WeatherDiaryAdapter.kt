package com.example.sunnyweather.ui.diary

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.sunnyweather.R
import com.example.sunnyweather.logic.model.WeatherDiaryEntity
import com.squareup.picasso.Picasso

class WeatherDiaryAdapter(
    private var list: List<WeatherDiaryEntity>,
    private val onDeleteClick: (WeatherDiaryEntity) -> Unit
) : RecyclerView.Adapter<WeatherDiaryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.imgDiary)
        val time: TextView = view.findViewById(R.id.txtTime)
        val delete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_diary, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.time.text = item.time

        Picasso.get()
            .load(item.imageUri)
            .into(holder.img)

        holder.delete.setOnClickListener {
            onDeleteClick(item)
        }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<WeatherDiaryEntity>) {
        list = newList
        notifyDataSetChanged()
    }
}