package com.example.weatherapp.datasource.db

import androidx.room.TypeConverter
import com.example.weatherapp.model.forecast.Current
import com.example.weatherapp.model.forecast.Forecast
import com.example.weatherapp.model.forecast.Location
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

//to make put objects into the database
class Converters {
    @TypeConverter
    fun fromCurrent(current: Current?): String? {
        return Gson().toJson(current)
    }

    @TypeConverter
    fun toCurrent(currentString: String?): Current? {
        return Gson().fromJson(currentString, object : TypeToken<Current>() {}.type)
    }

    @TypeConverter
    fun fromForecast(forecast: Forecast?): String? {
        return Gson().toJson(forecast)
    }

    @TypeConverter
    fun toForecast(forecastString: String?): Forecast? {
        return Gson().fromJson(forecastString, object : TypeToken<Forecast>() {}.type)
    }

    @TypeConverter
    fun fromLocation(location: Location?): String? {
        return Gson().toJson(location)
    }

    @TypeConverter
    fun toLocation(locationString: String?): Location? {
        return Gson().fromJson(locationString, object : TypeToken<Location>() {}.type)
    }
}