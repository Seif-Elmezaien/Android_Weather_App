package com.example.weatherapp.datasource.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.weatherapp.model.forecast.Current
import com.example.weatherapp.model.forecast.CurrentResponse
import com.example.weatherapp.model.forecast.WeatherResponse

@Dao
interface WeatherDao {

    //put weather data in the database
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(weatherResponse: WeatherResponse) : Long

    //get the weather data from the database
    @Query("SELECT * FROM weatherdata ")
    fun getAllWeatherData(): LiveData<List<WeatherResponse>>

    @Delete
    suspend fun deleteSaved(weatherResponse: WeatherResponse)
}

@Dao
interface CurrentDao {
    //put weather data in the database
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertcurrent(currentResponse: CurrentResponse) : Long

    //get the weather data from the database
    @Query("SELECT * FROM currentData WHERE latLon = :latLon")
    fun getCurrentData(latLon: String): LiveData<CurrentResponse>
}