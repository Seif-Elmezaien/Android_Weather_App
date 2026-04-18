package com.example.weatherapp.model.forecast

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "currentData",
    indices = [Index(value = ["location"], unique = true)]
)
data class CurrentResponse (
    @PrimaryKey
    var latLon : String,
    val current: Current?,
    val forecast: Forecast?,
    val location: Location?
) : Serializable