package com.example.weatherapp.repository

import com.example.weatherapp.datasource.api.RetrofitInstance
import com.example.weatherapp.datasource.db.WeatherDatabase
import com.example.weatherapp.model.forecast.CurrentResponse
import com.example.weatherapp.model.forecast.WeatherResponse

//import com.example.weatherapp.db.WeatherDatabase

//Purpose of the repository is to get data from the database and retrofit
class WeatherRepository(
    val db : WeatherDatabase
) {
    suspend fun getWeatherData(latandLong: String) =
        RetrofitInstance.api.getForecast(latandLong)

    suspend fun searchForCountry(city: String) =
        RetrofitInstance.api.searchCity(city)

//    current database
    suspend fun upsert(weatherResponse: WeatherResponse) = db.getWeatherDao().upsert(weatherResponse)

    fun getAllWeatherData() = db.getWeatherDao().getAllWeatherData()

    suspend fun deleteSaved(weatherResponse: WeatherResponse) = db.getWeatherDao().deleteSaved(weatherResponse)

    suspend fun upsertCurrent(currentResponse: CurrentResponse ) = db.getCurrentDao().upsertcurrent(currentResponse)

    fun getCurrentWeather(latandLong: String) = db.getCurrentDao().getCurrentData(latandLong)


}