package com.example.sunnyweather.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.sunnyweather.MainActivity
import com.example.sunnyweather.R
import com.example.sunnyweather.logic.model.getSky
import com.example.sunnyweather.ui.main.MainViewModel
import com.example.sunnyweather.util.TemperatureUnitUtil
import com.example.sunnyweather.util.WeatherAdviceUtil
import kotlinx.coroutines.*

class HomeFragment : Fragment() {

    private val mainViewModel: MainViewModel by activityViewModels()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val swipeRefresh = view.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh)
        val greetingText = view.findViewById<TextView>(R.id.greetingText)
        val placeName = view.findViewById<TextView>(R.id.placeName)
        val currentTemp = view.findViewById<TextView>(R.id.currentTemp)
        val currentSky = view.findViewById<TextView>(R.id.currentSky)
        val currentAQI = view.findViewById<TextView>(R.id.currentAQI)
        val nowLayout = view.findViewById<RelativeLayout>(R.id.nowLayout)
        val forecastLayout = view.findViewById<LinearLayout>(R.id.forecastLayout)
        val hourlyRecycler = view.findViewById<RecyclerView>(R.id.hourlyRecycler)
        val weatherLayout = view.findViewById<ScrollView>(R.id.weatherLayout)
        val lifePreview = view.findViewById<TextView>(R.id.lifePreview)

        hourlyRecycler.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        swipeRefresh.setColorSchemeResources(R.color.colorPrimary)
        swipeRefresh.setOnRefreshListener {
            if (mainViewModel.locationLng.isNotEmpty()) {
                mainViewModel.refreshWeather()
            } else {
                Toast.makeText(context, "No city selected", Toast.LENGTH_SHORT).show()
                swipeRefresh.isRefreshing = false
            }
        }

        greetingText.text = "Loading weather..."
        placeName.text = "--"
        currentTemp.text = "--"
        currentSky.text = "--"
        currentAQI.text = "AQI: --"
        lifePreview.text = "Waiting for weather data"
        weatherLayout.visibility = View.VISIBLE

        mainViewModel.currentUser.observe(viewLifecycleOwner) { user ->
            val weather = mainViewModel.currentWeather.value
            if (weather == null) {
                greetingText.text = user?.let { "Hello, ${it.nickname}!" } ?: "Welcome back"
            }
        }

        mainViewModel.weatherLiveData.observe(viewLifecycleOwner) { result ->
            swipeRefresh.isRefreshing = false
            val weather = result.getOrNull()
            if (weather != null) {
                mainViewModel.onWeatherLoaded(weather)
                weatherLayout.visibility = View.VISIBLE

                val user = mainViewModel.currentUser.value
                greetingText.text = WeatherAdviceUtil.getGreeting(user?.nickname ?: "User", weather)
                placeName.text = mainViewModel.placeName.ifEmpty { "Unknown city" }

                val realtime = weather.realtime
                currentTemp.text = TemperatureUnitUtil.format(realtime.temperature)
                currentSky.text = getSky(realtime.skycon).info
                currentAQI.text = "AQI: ${realtime.airQuality.aqi.chn.toInt()}"
                nowLayout.setBackgroundResource(getSky(realtime.skycon).bg)

                val hourlyAdapter = HourlyAdapter(WeatherAdviceUtil.generateHourlyForecast(weather))
                hourlyRecycler.adapter = hourlyAdapter

                forecastLayout.removeAllViews()
                val daily = weather.daily
                for (i in 0 until minOf(daily.skycon.size, 7)) {
                    val itemView = LayoutInflater.from(context).inflate(R.layout.forecast_item, forecastLayout, false)
                    val skycon = daily.skycon[i]
                    val temperature = daily.temperature[i]
                    itemView.findViewById<TextView>(R.id.dateInfo).text =
                        java.text.SimpleDateFormat("MM-dd", java.util.Locale.getDefault()).format(skycon.date)
                    val sky = getSky(skycon.value)
                    itemView.findViewById<ImageView>(R.id.skyIcon).setImageResource(sky.icon)
                    itemView.findViewById<TextView>(R.id.skyInfo).text = sky.info
                    itemView.findViewById<TextView>(R.id.temperatureInfo).text =
                        TemperatureUnitUtil.formatRange(temperature.min, temperature.max)
                    forecastLayout.addView(itemView)
                }

                val advices = WeatherAdviceUtil.getLifeAdvices(weather)
                lifePreview.text = advices.firstOrNull()?.shortDesc ?: "No life advice available"
            } else {
                greetingText.text = "Weather failed to load"
                currentTemp.text = "--"
                currentSky.text = "--"
                currentAQI.text = "AQI: --"
                lifePreview.text = "Please check your city selection or API token"
                Toast.makeText(context, "Failed to load weather", Toast.LENGTH_SHORT).show()
            }
        }

        val currentWeather = mainViewModel.currentWeather.value
        if (currentWeather != null) {
            weatherLayout.visibility = View.VISIBLE
        }
        if (mainViewModel.locationLng.isNotEmpty()) {
            swipeRefresh.isRefreshing = true
            mainViewModel.refreshWeather()
        } else {
            greetingText.text = "No default city selected"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        scope.cancel()
    }
}

class HourlyAdapter(private val items: List<WeatherAdviceUtil.HourlyItem>) :
    RecyclerView.Adapter<HourlyAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val time: TextView = view.findViewById(R.id.hourlyTime)
        val icon: ImageView = view.findViewById(R.id.hourlyIcon)
        val temp: TextView = view.findViewById(R.id.hourlyTemp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_hourly, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.time.text = item.time
        holder.icon.setImageResource(getSky(item.skycon).icon)
        holder.temp.text = TemperatureUnitUtil.format(item.temperature)
    }

    override fun getItemCount() = items.size
}
