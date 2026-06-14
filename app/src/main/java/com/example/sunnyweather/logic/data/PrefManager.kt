package com.example.sunnyweather.logic.data

import android.content.Context
import androidx.core.content.edit
import com.example.sunnyweather.SunnyWeatherApplication

object PrefManager {

    private const val PREF_NAME = "sunny_weather_prefs"

    private const val KEY_FIRST_LAUNCH = "is_first_launch"
    private const val KEY_LOGGED_IN = "is_logged_in"
    private const val KEY_CURRENT_USER_ID = "current_user_id"
    private const val KEY_TEMP_UNIT = "temp_unit"
    private const val KEY_AUTO_LOGIN = "auto_login"
    private const val KEY_ONBOARDING_DONE = "onboarding_done"

    const val UNIT_CELSIUS = "C"
    const val UNIT_FAHRENHEIT = "F"

    private fun prefs() =
        SunnyWeatherApplication.context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun isFirstLaunch(): Boolean = prefs().getBoolean(KEY_FIRST_LAUNCH, true)

    fun setFirstLaunchDone() = prefs().edit { putBoolean(KEY_FIRST_LAUNCH, false) }

    fun isOnboardingDone(): Boolean = prefs().getBoolean(KEY_ONBOARDING_DONE, false)

    fun setOnboardingDone() = prefs().edit { putBoolean(KEY_ONBOARDING_DONE, true) }

    fun isLoggedIn(): Boolean = prefs().getBoolean(KEY_LOGGED_IN, false)

    fun setLoggedIn(loggedIn: Boolean) = prefs().edit { putBoolean(KEY_LOGGED_IN, loggedIn) }

    fun getCurrentUserId(): Long = prefs().getLong(KEY_CURRENT_USER_ID, -1L)

    fun setCurrentUserId(userId: Long) = prefs().edit { putLong(KEY_CURRENT_USER_ID, userId) }

    fun getTempUnit(): String = prefs().getString(KEY_TEMP_UNIT, UNIT_CELSIUS) ?: UNIT_CELSIUS

    fun setTempUnit(unit: String) = prefs().edit { putString(KEY_TEMP_UNIT, unit) }

    fun isAutoLogin(): Boolean = prefs().getBoolean(KEY_AUTO_LOGIN, false)

    fun setAutoLogin(enabled: Boolean) = prefs().edit { putBoolean(KEY_AUTO_LOGIN, enabled) }

    fun logout() = prefs().edit {
        putBoolean(KEY_LOGGED_IN, false)
        remove(KEY_CURRENT_USER_ID)
    }
}
