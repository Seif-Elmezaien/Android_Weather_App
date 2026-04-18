package com.example.weatherapp.ui.fragment

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.bumptech.glide.Glide
import com.example.weatherapp.R
import com.example.weatherapp.ui.adapters.DaysAdapter
import com.example.weatherapp.ui.adapters.HoursAdapter
import com.example.weatherapp.model.forecast.CurrentResponse
import com.example.weatherapp.model.forecast.WeatherResponse
import com.example.weatherapp.ui.WeatherViewModel
import com.example.weatherapp.ui.activity.WeatherActivity
import com.example.weatherapp.util.Resource
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.text.SimpleDateFormat
import java.util.Date

class HomeFragment : Fragment() {

    lateinit var viewModel: WeatherViewModel
    lateinit var daysAdapter: DaysAdapter
    lateinit var hoursAdapter: HoursAdapter
    lateinit var rvHours: RecyclerView
    lateinit var rvDays: RecyclerView
    lateinit var refresh: SwipeRefreshLayout
    lateinit var tvTodaysDate: TextView
    lateinit var ivWeatherNow: ImageView
    lateinit var tvDegreeNow: TextView
    lateinit var tvWindSpeed: TextView
    lateinit var tvHumidtyPercentage: TextView
    lateinit var tvMonthDay: TextView
    lateinit var ibSave : ImageButton
    lateinit var tvLocation: TextView
    var sharedPref: SharedPreferences? = null
    var editor : SharedPreferences.Editor?= null
    lateinit var latandLong : String

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initialization(view)
        setUpHoursRecyclerView()
        setUpDaysRecyclerView()
        theFunctionThatDoesAllTheHardWork()

        ibSave.setOnClickListener {
            findNavController().navigate(
                R.id.action_homeFragment_to_savedCitiesFragment
            )
        }

        refresh.setOnRefreshListener {
            initialization(view)
            setUpHoursRecyclerView()
            setUpDaysRecyclerView()
            theFunctionThatDoesAllTheHardWork()

            refresh.isRefreshing = false
        }
    }

    fun initialization(view: View){
        viewModel = (requireActivity() as WeatherActivity).viewModel
        daysAdapter = DaysAdapter()
        hoursAdapter = HoursAdapter()
        rvHours = view.findViewById(R.id.rvHours)
        rvDays = view.findViewById(R.id.rvDays)
        refresh = view.findViewById(R.id.refresh)
        tvTodaysDate = view.findViewById(R.id.tvTodaysDate)
        ivWeatherNow = view.findViewById(R.id.ivWeatherNow)
        tvDegreeNow = view.findViewById(R.id.tvDegreeNow)
        tvWindSpeed = view.findViewById(R.id.tvWindSpeed)
        tvHumidtyPercentage = view.findViewById(R.id.tvHumidtyPercentage)
        ibSave = view.findViewById(R.id.ibSave)
        ibSave.setBackgroundColor(Color.TRANSPARENT)
        tvLocation = view.findViewById(R.id.tvLocation)
        tvMonthDay = view.findViewById(R.id.tvMonthDay)
        sharedPref = activity?.getSharedPreferences("Location", Context.MODE_PRIVATE)
        editor = sharedPref?.edit()
        latandLong = sharedPref?.getString("Lat/Long" , "42.98,-81.25").toString()
    }

    private fun setUpHoursRecyclerView(){
        rvHours.apply {
            adapter = hoursAdapter
            layoutManager = LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        }
    }
    private fun setUpDaysRecyclerView(){
        rvDays.apply {
            adapter = daysAdapter
            layoutManager = LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        }
    }

    private fun theFunctionThatDoesAllTheHardWork(){
        viewModel.getWeatherData(latandLong)
        viewModel.weatherData.observe(viewLifecycleOwner, Observer { response ->
            when(response){
                is Resource.Success -> {
                    response.data?.let { weatherResponse ->
                        viewModel.upsertCurrent(CurrentResponse(latandLong,weatherResponse.current,weatherResponse.forecast, weatherResponse.location))
                        setDataIntoTheView(weatherResponse)
                    }
                }
                is Resource.Error ->{
                    response.message?.let { message ->
                        viewModel.getCurrentWeather(latandLong).observe(viewLifecycleOwner, Observer { saved ->
                            tvDegreeNow.text = saved.current?.temp_c.toString()
                            setDataIntoTheViewFromDatabase(saved)

                        })
                    }
                }
            }
        })
    }

    private fun setDataIntoTheView(weatherResponse: WeatherResponse){
        daysAdapter.differ.submitList(weatherResponse.forecast?.forecastday)
        hoursAdapter.differ.submitList(weatherResponse.forecast?.forecastday?.get(0)?.hour)
        tvTodaysDate.text = convertStringIntoDate(weatherResponse.current?.last_updated.toString().split(" "))
        Glide.with(this).load(Url(weatherResponse.current?.condition?.icon.toString())).into(ivWeatherNow)
        tvDegreeNow.text = weatherResponse.current?.temp_c?.toInt().toString() + "°"
        tvWindSpeed.text = weatherResponse.current?.wind_kph?.toInt().toString() + " km/h"
        tvHumidtyPercentage.text = weatherResponse.current?.humidity.toString() + " %"
        tvMonthDay.text = convertStringIntoMonthDay(weatherResponse.current?.last_updated.toString().split(" "))
        tvLocation.text = "   ${weatherResponse.location?.name}"
    }
    private fun setDataIntoTheViewFromDatabase(weatherResponse: CurrentResponse){
        daysAdapter.differ.submitList(weatherResponse.forecast?.forecastday)
        hoursAdapter.differ.submitList(weatherResponse.forecast?.forecastday?.get(0)?.hour)
        tvTodaysDate.text = convertStringIntoDate(weatherResponse.current?.last_updated.toString().split(" "))
        Glide.with(this).load(Url(weatherResponse.current?.condition?.icon.toString())).into(ivWeatherNow)
        tvDegreeNow.text = weatherResponse.current?.temp_c?.toInt().toString() + "°"
        tvWindSpeed.text = weatherResponse.current?.wind_kph?.toInt().toString() + " km/h"
        tvHumidtyPercentage.text = weatherResponse.current?.humidity.toString() + " %"
        tvMonthDay.text = convertStringIntoMonthDay(weatherResponse.current?.last_updated.toString().split(" "))
        tvLocation.text = "   ${weatherResponse.location?.name}"
    }

    private fun convertStringIntoDate(dataStringList: List<String>): String{
        val format1 = SimpleDateFormat("yyyy-MM-dd")
        val dt1: Date? = format1.parse(dataStringList[0])
        val dateList = dt1.toString().split(" ")
        val date = "Today, ${dateList[2]} ${dateList[1]}"
        editor?.putString("TDate", date)?.apply()
        return date
    }

    private fun convertStringIntoMonthDay(dataStringList: List<String>): String{
        val format1 = SimpleDateFormat("yyyy-MM-dd")
        val dt1: Date = format1.parse(dataStringList[0])
        val dateList = dt1.toString().split(" ")
        val monthDay = "${dateList[1]} ${dateList[2]}"
        return monthDay
    }

    private fun Url(weatherResponse: String): String{
        val iconUrl = "https:$weatherResponse"
        return iconUrl
    }

}