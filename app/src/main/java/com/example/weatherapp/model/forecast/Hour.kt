package com.example.weatherapp.model.forecast

data class Hour(
    val condition: Condition?,
    val temp_c: Double?,
    val time: String?,
)