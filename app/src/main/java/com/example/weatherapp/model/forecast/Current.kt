package com.example.weatherapp.model.forecast

data class Current(
    val condition: Condition?,
    val humidity: Int?,
    val last_updated: String?,
    val temp_c: Double?,
    val wind_kph: Double?
)