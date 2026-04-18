package com.example.weatherapp.model.forecast

data class Forecastday(
    val date: String?,
    val day: Day?,
    val hour: List<Hour>?
)