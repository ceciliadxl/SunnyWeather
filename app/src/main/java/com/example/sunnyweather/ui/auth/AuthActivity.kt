package com.example.sunnyweather.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.sunnyweather.MainActivity
import com.example.sunnyweather.R
import com.example.sunnyweather.logic.data.PrefManager
import com.example.sunnyweather.logic.model.Place
import com.example.sunnyweather.logic.network.Repository
import kotlinx.coroutines.*

class AuthActivity : AppCompatActivity() {

    private lateinit var viewModel: AuthViewModel
    private var selectedPlace: Place? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        viewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        val loginTab = findViewById<TextView>(R.id.loginTab)
        val registerTab = findViewById<TextView>(R.id.registerTab)
        val loginForm = findViewById<LinearLayout>(R.id.loginForm)
        val registerForm = findViewById<LinearLayout>(R.id.registerForm)

        loginTab.setOnClickListener {
            loginTab.setTextColor(getColor(R.color.colorPrimary))
            registerTab.setTextColor(getColor(android.R.color.darker_gray))
            loginForm.visibility = View.VISIBLE
            registerForm.visibility = View.GONE
        }

        registerTab.setOnClickListener {
            registerTab.setTextColor(getColor(R.color.colorPrimary))
            loginTab.setTextColor(getColor(android.R.color.darker_gray))
            loginForm.visibility = View.GONE
            registerForm.visibility = View.VISIBLE
        }

        val loginBtn = findViewById<Button>(R.id.loginBtn)
        val registerBtn = findViewById<Button>(R.id.registerBtn)
        val rememberMe = findViewById<CheckBox>(R.id.rememberMe)
        val loginUsername = findViewById<EditText>(R.id.loginUsername)
        val loginPassword = findViewById<EditText>(R.id.loginPassword)

        val regNickname = findViewById<EditText>(R.id.regNickname)
        val regUsername = findViewById<EditText>(R.id.regUsername)
        val regPassword = findViewById<EditText>(R.id.regPassword)
        val regConfirmPassword = findViewById<EditText>(R.id.regConfirmPassword)
        val regCity = findViewById<AutoCompleteTextView>(R.id.regCity)
        val unitCelsius = findViewById<RadioButton>(R.id.unitCelsius)
        val unitFahrenheit = findViewById<RadioButton>(R.id.unitFahrenheit)
        val registerErrorHint = findViewById<TextView>(R.id.registerErrorHint)

        setupCitySearch(regCity)

        loginBtn.setOnClickListener {
            viewModel.login(loginUsername.text.toString(), loginPassword.text.toString(), rememberMe.isChecked)
        }

        registerBtn.setOnClickListener {
            val place = selectedPlace
            val unit = if (unitFahrenheit.isChecked) PrefManager.UNIT_FAHRENHEIT else PrefManager.UNIT_CELSIUS
            if (place == null) {
                registerErrorHint.visibility = View.VISIBLE
                registerErrorHint.text = "Please choose a city from suggestions."
                return@setOnClickListener
            }
            registerErrorHint.visibility = View.GONE
            viewModel.register(
                regNickname.text.toString(),
                regUsername.text.toString(),
                regPassword.text.toString(),
                regConfirmPassword.text.toString(),
                place.name,
                place.location.lng,
                place.location.lat,
                unit
            )
        }

        viewModel.errorMessage.observe(this) { msg ->
            msg?.let { Toast.makeText(this, it, Toast.LENGTH_SHORT).show() }
        }

        viewModel.authResult.observe(this) { result ->
            result.getOrNull()?.let {
                PrefManager.setFirstLaunchDone()
                PrefManager.setOnboardingDone()
                PrefManager.setLoggedIn(true)
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }

        // 每次进来都默认先回到登录页，用户可以手动切注册
        loginTab.performClick()
    }

    private fun setupCitySearch(cityInput: AutoCompleteTextView) {
        cityInput.threshold = 1
        cityInput.addTextChangedListener(object : android.text.TextWatcher {
            private var searchJob: Job? = null
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                searchJob?.cancel()
                val query = s?.toString() ?: return
                if (query.length < 2) return
                searchJob = scope.launch {
                    delay(300)
                    Repository.searchPlaces(query).observe(this@AuthActivity) { result ->
                        val places = result.getOrNull() ?: return@observe
                        val names = places.map { it.name }
                        val adapter = ArrayAdapter(this@AuthActivity, android.R.layout.simple_dropdown_item_1line, names)
                        cityInput.setAdapter(adapter)
                        cityInput.setOnItemClickListener { _, _, position, _ ->
                            selectedPlace = places[position]
                        }
                    }
                }
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
