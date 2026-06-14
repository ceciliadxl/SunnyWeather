package com.example.sunnyweather.ui.diary

import android.content.ContentValues
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sunnyweather.R
import com.example.sunnyweather.logic.database.WeatherDatabase
import com.example.sunnyweather.logic.model.WeatherDiaryEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DiaryFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: WeatherDiaryAdapter
    private lateinit var btnCamera: Button

    private val database by lazy {
        WeatherDatabase.getInstance(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.fragment_diary, container, false)

        recyclerView = view.findViewById(R.id.recyclerDiary)
        btnCamera = view.findViewById(R.id.btnCamera)

        adapter = WeatherDiaryAdapter(emptyList()) { item ->

            lifecycleScope.launch {
                database.weatherDiaryDao().delete(item)
            }
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        database.weatherDiaryDao().getAll().observe(viewLifecycleOwner) {
            adapter.updateData(it)
        }

        btnCamera.setOnClickListener {
            requestPermission.launch(android.Manifest.permission.CAMERA)
        }

        return view
    }

    private val requestPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) openCamera()
        }

    private val takePicture =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {

                lifecycleScope.launch {
                    val diary = WeatherDiaryEntity(
                        imageUri = imageUri.toString(),
                        time = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                            .format(Date())
                    )

                    database.weatherDiaryDao().insert(diary)
                }
            }
        }

    private var imageUri: Uri? = null

    private fun openCamera() {
        imageUri = createImageUri()
        takePicture.launch(imageUri)
    }

    private fun createImageUri(): Uri {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "IMG_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        }

        return requireContext().contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )!!
    }

    private fun getCityFromLocation(lat: Double, lng: Double, callback: (String) -> Unit) {
        val geocoder = Geocoder(requireContext(), Locale.getDefault())

        val list = geocoder.getFromLocation(lat, lng, 1)
        val city = list?.firstOrNull()?.locality ?: "Unknown"

        callback(city)
    }
}