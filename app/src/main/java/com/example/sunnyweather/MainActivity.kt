package com.example.sunnyweather

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.sunnyweather.ui.city.CityFragment
import com.example.sunnyweather.ui.diary.DiaryFragment
import com.example.sunnyweather.ui.home.HomeFragment
import com.example.sunnyweather.ui.life.LifeFragment
import com.example.sunnyweather.ui.main.MainViewModel
import com.example.sunnyweather.ui.map.MapFragment
import com.example.sunnyweather.ui.store.StoreFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    lateinit var mainViewModel: MainViewModel
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        mainViewModel = ViewModelProvider(this)[MainViewModel::class.java]

        lifecycleScope.launch {
            mainViewModel.loadCurrentUser()
            mainViewModel.initDefaultCity()
            mainViewModel.refreshWeather()
        }

        val topBar = findViewById<MaterialToolbar>(R.id.topBar)
        topBar.title = "Sunny Weather"

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    topBar.title = "Home"
                    switchFragment(HomeFragment())
                }
                R.id.nav_city -> {
                    topBar.title = "City"
                    switchFragment(CityFragment())
                }
                R.id.nav_map -> {
                    topBar.title = "Map"
                    switchFragment(MapFragment())
                }
                R.id.nav_life -> {
                    topBar.title = "Life"
                    switchFragment(LifeFragment())
                }
                R.id.nav_diary -> {
                    topBar.title = "Diary"
                    switchFragment(DiaryFragment())
                }
            }
            true
        }

        if (savedInstanceState == null) {
            bottomNav.selectedItemId = R.id.nav_home
        }
    }

    private fun switchFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    fun switchToHome() {
        findViewById<BottomNavigationView>(R.id.bottomNavigation).selectedItemId = R.id.nav_home
    }
}
