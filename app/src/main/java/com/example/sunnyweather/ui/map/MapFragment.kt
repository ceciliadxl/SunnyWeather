package com.example.sunnyweather.ui.map

import android.Manifest
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.sunnyweather.R
import com.example.sunnyweather.logic.model.getSky
import com.example.sunnyweather.logic.repository.CityRepository
import com.example.sunnyweather.ui.main.MainViewModel
import com.example.sunnyweather.util.LocationUtil
import com.example.sunnyweather.util.TemperatureUnitUtil
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlinx.coroutines.launch

class MapFragment : Fragment() {

    private val mainViewModel: MainViewModel by activityViewModels()

    private lateinit var googleMap: GoogleMap
    private var mapInfoText: TextView? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted =
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (granted) useCurrentLocation()
        else Toast.makeText(context, "Location permission denied", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_map, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mapInfoText = view.findViewById(R.id.mapInfoText)

        val mapFragment =
            childFragmentManager.findFragmentById(R.id.mapFragment)
                    as SupportMapFragment

        mapFragment.getMapAsync { map ->
            googleMap = map

            setupMap()

            updateMapMarker()

            mainViewModel.weatherLiveData.observe(viewLifecycleOwner) {
                updateMapMarker()
            }
        }

        view.findViewById<Button>(R.id.useLocationBtn)
            .setOnClickListener { requestLocationPermission() }
    }

    private fun setupMap() {
        googleMap.setOnMapClickListener { latLng ->
            loadWeatherForPoint(latLng)
        }
    }

    private fun requestLocationPermission() {
        if (LocationUtil.hasLocationPermission(requireContext())) {
            useCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun useCurrentLocation() {
        lifecycleScope.launch {
            val location = LocationUtil.getCurrentLocation(requireContext())

            if (location == null) {
                Toast.makeText(context, "Unable to get location", Toast.LENGTH_SHORT).show()
                return@launch
            }

            loadWeatherForPoint(
                LatLng(location.latitude, location.longitude),
                cityName = "Current Location"
            )
        }
    }

    private fun loadWeatherForPoint(point: LatLng, cityName: String = "Selected Point") {

        val lng = point.longitude.toString()
        val lat = point.latitude.toString()

        mapInfoText?.text =
            "Loading weather for ${"%.4f".format(point.latitude)}, ${"%.4f".format(point.longitude)}"

        lifecycleScope.launch {
            CityRepository.addCityFromCoords(cityName, lat, lng)
            mainViewModel.switchCity(lng, lat, cityName)
            updateMapMarker(point, cityName)
        }
    }

    private fun updateMapMarker(
        forcePoint: LatLng? = null,
        forceTitle: String? = null
    ) {
        val lat = forcePoint?.latitude ?: mainViewModel.locationLat.toDoubleOrNull() ?: return
        val lng = forcePoint?.longitude ?: mainViewModel.locationLng.toDoubleOrNull() ?: return

        val position = LatLng(lat, lng)

        googleMap.clear()

        val weather = mainViewModel.currentWeather.value

        val snippet = if (weather != null) {
            "${TemperatureUnitUtil.format(weather.realtime.temperature)} | " +
                    "${getSky(weather.realtime.skycon).info}"
        } else {
            "Weather loading..."
        }

        googleMap.addMarker(
            MarkerOptions()
                .position(position)
                .title(forceTitle ?: mainViewModel.placeName.ifEmpty { "Selected City" })
                .snippet(snippet)
        )

        googleMap.moveCamera(
            CameraUpdateFactory.newLatLngZoom(position, 10f)
        )

        mapInfoText?.text =
            forceTitle ?: mainViewModel.placeName.ifEmpty { "Selected City" }
    }
}