package com.example.sunnyweather.ui.life

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sunnyweather.R
import com.example.sunnyweather.ui.main.MainViewModel
import com.example.sunnyweather.util.LifeAdvice
import com.example.sunnyweather.util.WeatherAdviceUtil

class LifeFragment : Fragment() {

    private val mainViewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_life, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val recycler = view.findViewById<RecyclerView>(R.id.lifeRecycler)
        recycler.layoutManager = GridLayoutManager(context, 2)

        fun updateAdapter() {
            val weather = mainViewModel.currentWeather.value
            val advices = if (weather != null) WeatherAdviceUtil.getLifeAdvices(weather) else emptyList()
            recycler.adapter = LifeAdapter(advices) { advice ->
                AlertDialog.Builder(requireContext())
                    .setTitle(advice.title)
                    .setMessage(advice.detailDesc)
                    .setPositiveButton("OK", null)
                    .show()
            }
        }

        updateAdapter()
        mainViewModel.weatherLiveData.observe(viewLifecycleOwner) {
            updateAdapter()
        }
    }
}

class LifeAdapter(
    private val advices: List<LifeAdvice>,
    private val onClick: (LifeAdvice) -> Unit
) : RecyclerView.Adapter<LifeAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: android.widget.TextView = view.findViewById(R.id.lifeCardTitle)
        val desc: android.widget.TextView = view.findViewById(R.id.lifeCardDesc)
        val icon: android.widget.ImageView = view.findViewById(R.id.lifeCardIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_life_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val advice = advices[position]
        holder.title.text = advice.title
        holder.desc.text = advice.shortDesc
        holder.icon.setImageResource(advice.iconRes)
        holder.itemView.setOnClickListener { onClick(advice) }
    }

    override fun getItemCount() = advices.size
}
