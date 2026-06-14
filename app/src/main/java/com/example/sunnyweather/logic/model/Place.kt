package com.example.sunnyweather.logic.model

import com.google.gson.annotations.SerializedName

/**
 * @Description:地点数据
 */
data class Place(
    val name: String,
    val location: Location,
    @SerializedName("formatted_address") val address: String
)
