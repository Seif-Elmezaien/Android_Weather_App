package com.example.weatherapp.datasource.api

import com.example.weatherapp.model.forecast.WeatherResponse
import com.example.weatherapp.model.search.SearchResponse
import com.example.weatherapp.model.search.SearchResponseItem
import com.example.weatherapp.util.Constants.Companion.API_KEY
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherAPI {

    @GET("v1/forecast.json")
    suspend fun getForecast(
        @Query("q")
        latAndLong: String,
        @Query("days")
        days: Int = 5,
        @Query("aqi")
        aqi: String = "no",
        @Query("alerts")
        alerts: String = "no",
        @Query("key")
        apiKey :String = API_KEY
    ) : Response<WeatherResponse>

    @GET("v1/search.json")
    suspend fun searchCity(
        @Query("q")
        city: String,
        @Query("Key")
        apiKey :String = API_KEY
    ) : Response<SearchResponse>
}