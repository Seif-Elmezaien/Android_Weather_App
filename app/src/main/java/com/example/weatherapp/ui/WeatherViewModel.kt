package com.example.weatherapp.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.ConnectivityManager.TYPE_ETHERNET
import android.net.ConnectivityManager.TYPE_MOBILE
import android.net.ConnectivityManager.TYPE_WIFI
import android.net.NetworkCapabilities.TRANSPORT_CELLULAR
import android.net.NetworkCapabilities.TRANSPORT_ETHERNET
import android.net.NetworkCapabilities.TRANSPORT_WIFI
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.WeatherApplication
import com.example.weatherapp.model.forecast.CurrentResponse
import com.example.weatherapp.model.forecast.WeatherResponse
import com.example.weatherapp.model.search.SearchResponse
import com.example.weatherapp.model.search.SearchResponseItem
import com.example.weatherapp.repository.WeatherRepository
import com.example.weatherapp.util.Resource
import kotlinx.coroutines.launch
import retrofit2.Response
import java.io.IOException

class WeatherViewModel(
    app: Application,
    val weatherRepository: WeatherRepository
): AndroidViewModel(app) {
    val weatherData : MutableLiveData<Resource<WeatherResponse>> = MutableLiveData()
    var searchCity: MutableLiveData<Resource<SearchResponse>> = MutableLiveData()
    var savedCities: MutableLiveData<Resource<WeatherResponse>> = MutableLiveData()

    //to get the api response             //to create the courtiners
    fun getWeatherData(latandLong: String) = viewModelScope.launch {
        safeWeatherDataCall(latandLong)
    }

    //this function is to handle the response
    private fun handleWeatherDataResponse(response: Response<WeatherResponse>) : Resource<WeatherResponse>{
        if(response.isSuccessful){
            response.body()?.let { resultResponse ->
                return Resource.Success(resultResponse)
            }
        }
        return Resource.Error(response.message())
    }

    fun searchForCountry(city: String) = viewModelScope.launch {
        safeSearchDataCall(city)
    }

    fun handleSearchResponse(response: Response<SearchResponse>): Resource<SearchResponse> {
        if (response.isSuccessful) {
            response.body()?.let { resultResponse ->
                return Resource.Success(resultResponse)
            }
        }
        return Resource.Error(response.message())
    }


    fun getSavedCitiesFromApi(latandLong: String) = viewModelScope.launch {
        val response = weatherRepository.getWeatherData(latandLong)
        savedCities.postValue(handleWeatherDataResponse(response))
    }

    fun upsert(weatherResponse: WeatherResponse) = viewModelScope.launch {
        weatherRepository.upsert(weatherResponse)
    }

    fun getAllWeatherData() = weatherRepository.getAllWeatherData()

    fun deleteSaved(weatherResponse: WeatherResponse) = viewModelScope.launch {
        weatherRepository.deleteSaved(weatherResponse)
    }

    fun upsertCurrent(currentResponse: CurrentResponse) = viewModelScope.launch {
        weatherRepository.upsertCurrent(currentResponse)
    }

    fun getCurrentWeather(latandLong: String) = weatherRepository.getCurrentWeather(latandLong)

    private suspend fun safeWeatherDataCall(latandLong: String) {
        try {
            if(hasInternetConnection()){
                val response = weatherRepository.getWeatherData(latandLong)
                weatherData.postValue(handleWeatherDataResponse(response))
            } else{
                weatherData.postValue(Resource.Error("No internet connection"))
            }
        }catch (t: Throwable){
            when(t){
                is IOException -> weatherData.postValue(Resource.Error("Network Failure"))
                else -> weatherData.postValue(Resource.Error("Conversion error"))
            }
        }
    }

    private suspend fun safeSearchDataCall(city: String) {
        try {
            if(hasInternetConnection()){
                val response = weatherRepository.searchForCountry(city)
                searchCity.postValue(handleSearchResponse(response))
            } else{
                searchCity.postValue(Resource.Error("No internet connection"))
            }
        }catch (t: Throwable){
            when(t){
                is IOException -> searchCity.postValue(Resource.Error("Network Failure"))
                else -> searchCity.postValue(Resource.Error("Conversion error"))
            }
        }
    }

    private fun hasInternetConnection():Boolean {
        val connectivityManager = getApplication<WeatherApplication>().getSystemService(
            Context.CONNECTIVITY_SERVICE
        ) as ConnectivityManager
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
            val activeNetwork = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
            return when{
                capabilities.hasTransport(TRANSPORT_WIFI)-> true
                capabilities.hasTransport(TRANSPORT_CELLULAR)-> true
                capabilities.hasTransport(TRANSPORT_ETHERNET)-> true
                else -> false
            }
        } else{
            connectivityManager.activeNetworkInfo?.run {
                return when(type){
                    TYPE_WIFI -> true
                    TYPE_MOBILE -> true
                    TYPE_ETHERNET -> true
                    else -> false
                }
            }
        }
        return false
    }
}