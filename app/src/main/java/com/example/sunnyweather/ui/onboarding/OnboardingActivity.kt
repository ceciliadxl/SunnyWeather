package com.example.sunnyweather.ui.onboarding

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.sunnyweather.R
import com.example.sunnyweather.logic.data.PrefManager
import com.example.sunnyweather.ui.auth.AuthActivity
import com.google.android.material.tabs.TabLayoutMediator

class OnboardingActivity : AppCompatActivity() {

    private val pages = listOf(
        OnboardingPage("Real-time Weather", "Get accurate weather information anytime."),
        OnboardingPage("Smart Life Advice", "Receive clothing, UV, travel, and health suggestions."),
        OnboardingPage("Weather Store", "Get useful product recommendations based on today's weather.")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        val viewPager = findViewById<ViewPager2>(R.id.onboardingViewPager)
        val getStartedBtn = findViewById<Button>(R.id.getStartedBtn)
        val tabLayout = findViewById<com.google.android.material.tabs.TabLayout>(R.id.tabLayout)

        viewPager.adapter = OnboardingAdapter(pages)
        TabLayoutMediator(tabLayout, viewPager) { _, _ -> }.attach()

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                getStartedBtn.visibility =
                    if (position == pages.size - 1) android.view.View.VISIBLE
                    else android.view.View.GONE
            }
        })

        getStartedBtn.setOnClickListener {
            PrefManager.setOnboardingDone()
            PrefManager.setFirstLaunchDone()
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
        }
    }
}

data class OnboardingPage(val title: String, val description: String)
