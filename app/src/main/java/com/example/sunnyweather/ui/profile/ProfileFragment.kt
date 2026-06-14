package com.example.sunnyweather.ui.profile

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.sunnyweather.R
import com.example.sunnyweather.logic.data.PrefManager
import com.example.sunnyweather.logic.database.WeatherDatabase
import com.example.sunnyweather.logic.repository.UserRepository
import com.example.sunnyweather.ui.auth.AuthActivity
import com.example.sunnyweather.ui.main.MainViewModel
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private val mainViewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nicknameText = view.findViewById<TextView>(R.id.profileNickname)
        val usernameText = view.findViewById<TextView>(R.id.profileUsername)
        val cityText = view.findViewById<TextView>(R.id.profileCity)
        val unitText = view.findViewById<TextView>(R.id.profileUnit)
        val unitCelsius = view.findViewById<RadioButton>(R.id.profileUnitCelsius)
        val unitFahrenheit = view.findViewById<RadioButton>(R.id.profileUnitFahrenheit)
        val clearCacheBtn = view.findViewById<Button>(R.id.clearCacheBtn)
        val aboutBtn = view.findViewById<Button>(R.id.aboutBtn)
        val logoutBtn = view.findViewById<Button>(R.id.logoutBtn)

        mainViewModel.currentUser.observe(viewLifecycleOwner) { user ->
            user?.let {
                nicknameText.text = it.nickname
                usernameText.text = it.username
                cityText.text = it.defaultCity
                val unit = PrefManager.getTempUnit()
                unitText.text = if (unit == PrefManager.UNIT_FAHRENHEIT) "Fahrenheit ℉" else "Celsius ℃"
                if (unit == PrefManager.UNIT_FAHRENHEIT) unitFahrenheit.isChecked = true else unitCelsius.isChecked = true
            }
        }

        val unitGroup = view.findViewById<RadioGroup>(R.id.profileUnitGroup)
        unitGroup.setOnCheckedChangeListener { _, checkedId ->
            val unit = if (checkedId == R.id.profileUnitFahrenheit) PrefManager.UNIT_FAHRENHEIT else PrefManager.UNIT_CELSIUS
            lifecycleScope.launch {
                UserRepository.updateTempUnit(unit)
                mainViewModel.refreshWeather()
            }
        }

        clearCacheBtn.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Clear Cache")
                .setMessage("Clear all cached weather data?")
                .setPositiveButton("Confirm") { _, _ ->
                    lifecycleScope.launch {
                        WeatherDatabase.getInstance(requireContext()).weatherCacheDao().clearAll()
                        Toast.makeText(context, "Cache cleared", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        aboutBtn.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("About SunnyWeather")
                .setMessage(
                    "SunnyWeather\n" +
                    "A Smart Weather-Based Life Assistant Android Application\n\n" +
                    "Version: 1.0\n" +
                    "Developed by Group 9"
                )
                .setPositiveButton("OK", null)
                .show()
        }

        logoutBtn.setOnClickListener {
            UserRepository.logout()
            startActivity(Intent(context, AuthActivity::class.java))
            activity?.finish()
        }
    }
}
