package com.example.sunnyweather.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sunnyweather.logic.model.UserEntity
import com.example.sunnyweather.logic.repository.UserRepository
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val _authResult = MutableLiveData<Result<UserEntity>>()
    val authResult: LiveData<Result<UserEntity>> = _authResult

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun login(username: String, password: String, rememberMe: Boolean) {
        if (username.isBlank() || password.isBlank()) {
            _errorMessage.value = "Please enter username and password."
            return
        }
        viewModelScope.launch {
            val result = UserRepository.login(username, password, rememberMe)
            if (result.isFailure) {
                _errorMessage.value = result.exceptionOrNull()?.message
            }
            _authResult.value = result
        }
    }

    fun register(
        nickname: String,
        username: String,
        password: String,
        confirmPassword: String,
        defaultCity: String,
        defaultCityLng: String,
        defaultCityLat: String,
        unit: String
    ) {
        when {
            nickname.isBlank() || username.isBlank() || password.isBlank() ->
                _errorMessage.value = "Please fill in all required fields."
            defaultCity.isBlank() ->
                _errorMessage.value = "Please select your default city."
            password != confirmPassword ->
                _errorMessage.value = "Passwords do not match."
            else -> viewModelScope.launch {
                val result = UserRepository.register(
                    nickname, username, password, defaultCity,
                    defaultCityLng, defaultCityLat, unit
                )
                if (result.isFailure) {
                    _errorMessage.value = result.exceptionOrNull()?.message
                }
                _authResult.value = result
            }
        }
    }
}
