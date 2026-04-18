package com.example.weatherapp.datasource.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.weatherapp.model.forecast.CurrentResponse
import com.example.weatherapp.model.forecast.WeatherResponse

@Database(
    entities = [WeatherResponse :: class , CurrentResponse::class],
    version = 3,
)
@TypeConverters(Converters :: class)
abstract class WeatherDatabase : RoomDatabase() {

    abstract fun getWeatherDao(): WeatherDao
    abstract fun getCurrentDao(): CurrentDao

    companion object{
        @Volatile
        private var instance: WeatherDatabase? = null
        private val LOCK = Any()

        operator fun invoke(context: Context) = instance ?: synchronized(LOCK){
            instance ?: createDatabase(context).also { instance = it }
        }

        private fun createDatabase(context: Context) =
            Room.databaseBuilder(
                context.applicationContext,
                WeatherDatabase :: class.java,
                "weather_db.db"
            ).build()
    }
}