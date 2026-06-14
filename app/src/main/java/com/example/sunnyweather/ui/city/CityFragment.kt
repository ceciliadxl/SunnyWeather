package com.example.sunnyweather.ui.city

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sunnyweather.MainActivity
import com.example.sunnyweather.R
import com.example.sunnyweather.logic.model.CityEntity
import com.example.sunnyweather.logic.model.Place
import com.example.sunnyweather.logic.network.Repository
import com.example.sunnyweather.logic.repository.CityRepository
import com.example.sunnyweather.ui.main.MainViewModel
import com.example.sunnyweather.util.TemperatureUnitUtil
import com.example.sunnyweather.logic.model.getSky
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CityFragment : Fragment() {

    private val mainViewModel: MainViewModel by activityViewModels()
    private lateinit var searchAdapter: CitySearchAdapter
    private lateinit var savedAdapter: SavedCityListAdapter
    private val searchResults = mutableListOf<Place>()
    private var searchJob: Job? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_city, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val searchEdit = view.findViewById<EditText>(R.id.searchPlaceEdit)
        val searchRecycler = view.findViewById<RecyclerView>(R.id.searchRecycler)
        val savedRecycler = view.findViewById<RecyclerView>(R.id.savedCityList)

        searchRecycler.layoutManager = LinearLayoutManager(context)
        savedRecycler.layoutManager = LinearLayoutManager(context)

        searchAdapter = CitySearchAdapter(searchResults) { place ->
            lifecycleScope.launch {
                CityRepository.addCity(place)
                mainViewModel.switchCity(place.location.lng, place.location.lat, place.name)
                (activity as? MainActivity)?.switchToHome()
                loadSavedCities()
                Toast.makeText(context, "City added", Toast.LENGTH_SHORT).show()
            }
        }
        searchRecycler.adapter = searchAdapter

        savedAdapter = SavedCityListAdapter(
            onCityClick = { city ->
                mainViewModel.switchCity(city)
                (activity as? MainActivity)?.switchToHome()
            },
            onDeleteClick = { city ->
                lifecycleScope.launch {
                    val deleted = CityRepository.deleteCity(city.id)
                    if (!deleted) Toast.makeText(context, "Cannot delete default city", Toast.LENGTH_SHORT).show()
                    loadSavedCities()
                }
            },
            onSetDefault = { city ->
                lifecycleScope.launch {
                    CityRepository.setDefaultCity(city.id)
                    mainViewModel.switchCity(city)
                    (activity as? MainActivity)?.switchToHome()
                    loadSavedCities()
                    Toast.makeText(context, "Default city updated", Toast.LENGTH_SHORT).show()
                }
            }
        )
        savedRecycler.adapter = savedAdapter

        searchEdit.addTextChangedListener { editable ->
            val content = editable?.toString()?.trim().orEmpty()
            searchJob?.cancel()
            if (content.length < 2) {
                searchRecycler.visibility = View.GONE
                searchResults.clear()
                searchAdapter.notifyDataSetChanged()
                return@addTextChangedListener
            }
            searchJob = viewLifecycleOwner.lifecycleScope.launch {
                delay(400)
                Repository.searchPlaces(content).observe(viewLifecycleOwner) { result ->
                    val places = result.getOrNull().orEmpty()
                    searchResults.clear()
                    searchResults.addAll(places)
                    searchAdapter.notifyDataSetChanged()
                    searchRecycler.visibility = if (places.isEmpty()) View.GONE else View.VISIBLE
                }
            }
        }

        loadSavedCities()
    }

    private fun loadSavedCities() {
        lifecycleScope.launch {
            val cities = CityRepository.getAllCities()
            savedAdapter.setCities(cities)
        }
    }
}

class CitySearchAdapter(
    private val places: List<Place>,
    private val onClick: (Place) -> Unit
) : RecyclerView.Adapter<CitySearchAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: android.widget.TextView = view.findViewById(R.id.placeName)
        val address: android.widget.TextView = view.findViewById(R.id.placeAddress)
        val saveBtn: android.widget.Button = view.findViewById(R.id.saveBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.place_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val place = places[position]
        holder.name.text = place.name
        holder.address.text = "${place.address} (${place.location.lat}, ${place.location.lng})"
        holder.saveBtn.text = "Add"
        holder.itemView.setOnClickListener { onClick(place) }
        holder.saveBtn.setOnClickListener { onClick(place) }
    }

    override fun getItemCount() = places.size
}

class SavedCityListAdapter(
    private val onCityClick: (CityEntity) -> Unit,
    private val onDeleteClick: (CityEntity) -> Unit,
    private val onSetDefault: (CityEntity) -> Unit
) : RecyclerView.Adapter<SavedCityListAdapter.ViewHolder>() {

    private var cities = listOf<CityEntity>()

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cityName: android.widget.TextView = view.findViewById(R.id.cityName)
        val cityTemp: android.widget.TextView = view.findViewById(R.id.cityTemp)
        val cityStatus: android.widget.TextView = view.findViewById(R.id.cityStatus)
        val deleteBtn: android.widget.ImageButton = view.findViewById(R.id.deleteBtn)
        val defaultBtn: android.widget.Button = view.findViewById(R.id.defaultBtn)
    }

    fun setCities(list: List<CityEntity>) {
        cities = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_saved_city, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val city = cities[position]
        holder.cityName.text = if (city.isDefault) "${city.cityName} ★" else city.cityName
        holder.cityTemp.text = if (city.currentTemp > 0) TemperatureUnitUtil.format(city.currentTemp) else "--"
        holder.cityStatus.text = if (city.weatherStatus.isNotEmpty()) getSky(city.weatherStatus).info else "--"
        holder.itemView.setOnClickListener { onCityClick(city) }
        holder.deleteBtn.setOnClickListener { onDeleteClick(city) }
        holder.defaultBtn.setOnClickListener { onSetDefault(city) }
    }

    override fun getItemCount() = cities.size
}