package com.example.sunnyweather.logic.model

import com.google.gson.annotations.SerializedName

/**
 * @Description:地点数据
 */
data class PlaceResponse(val status: String, val places: List<Place>)

//经纬度
data class Location(val lng: String, val lat: String)