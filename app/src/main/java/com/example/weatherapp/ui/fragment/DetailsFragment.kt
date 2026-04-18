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
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.bumptech.glide.Glide
import com.example.weatherapp.R
import com.example.weatherapp.ui.adapters.DaysAdapter
import com.example.weatherapp.ui.adapters.HoursAdapter
import com.example.weatherapp.model.forecast.WeatherResponse
import com.example.weatherapp.ui.WeatherViewModel
import com.example.weatherapp.ui.activity.WeatherActivity
import com.example.weatherapp.ui.fragment.DetailsFragmentArgs
import com.example.weatherapp.util.Resource
import java.text.SimpleDateFormat
import java.util.Date

class DetailsFragment : Fragment() {

    val args: DetailsFragmentArgs by navArgs()
    lateinit var viewModel: WeatherViewModel
    lateinit var daysAdapter: DaysAdapter
    lateinit var hoursAdapter: HoursAdapter
    lateinit var rvHours: RecyclerView
    lateinit var rvDays: RecyclerView
    lateinit var tvTodaysDate: TextView
    lateinit var ivWeatherNow: ImageView
    lateinit var tvDegreeNow: TextView
    lateinit var tvWindSpeed: TextView
    lateinit var tvHumidtyPercentage: TextView
    lateinit var tvMonthDay: TextView
    lateinit var ibSave : ImageButton
    lateinit var ibHome: ImageButton
    lateinit var tvLocation: TextView
    var sharedPref: SharedPreferences? = null
    var editor : SharedPreferences.Editor?= null
    lateinit var latandLong : String

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val weatherResponse = args.Weather
        initialization(view)
        setUpHoursRecyclerView()
        setUpDaysRecyclerView()
        setDataIntoTheView(weatherResponse)


        ibSave.setOnClickListener {
            findNavController().navigate(
                R.id.action_detailsFragment2_to_savedCitiesFragment
            )
        }
        ibHome.setOnClickListener{
            findNavController().navigate(
                R.id.action_detailsFragment2_to_homeFragment
            )
        }
    }

    fun initialization(view: View){
        viewModel = (requireActivity() as WeatherActivity).viewModel
        daysAdapter = DaysAdapter()
        hoursAdapter = HoursAdapter()
        rvHours = view.findViewById(R.id.rvHours)
        rvDays = view.findViewById(R.id.rvDays)
        tvTodaysDate = view.findViewById(R.id.tvTodaysDate)
        ivWeatherNow = view.findViewById(R.id.ivWeatherNow)
        tvDegreeNow = view.findViewById(R.id.tvDegreeNow)
        tvWindSpeed = view.findViewById(R.id.tvWindSpeed)
        tvHumidtyPercentage = view.findViewById(R.id.tvHumidtyPercentage)
        ibSave = view.findViewById(R.id.ibSave)
        ibSave.setBackgroundColor(Color.TRANSPARENT)
        ibHome = view.findViewById(R.id.ibHome)
        ibHome.setBackgroundColor(Color.TRANSPARENT)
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

    private fun setDataIntoTheView(weatherResponse: WeatherResponse){
        daysAdapter.differ.submitList(weatherResponse.forecast?.forecastday)
        hoursAdapter.differ.submitList(weatherResponse.forecast?.forecastday?.get(0)?.hour)
        tvTodaysDate.text = convertStringIntoDate(weatherResponse)
        Glide.with(this).load(Url(weatherResponse)).into(ivWeatherNow)
        tvDegreeNow.text = weatherResponse.current?.temp_c?.toInt().toString() + "°"
        tvWindSpeed.text = weatherResponse.current?.wind_kph?.toInt().toString() + " km/h"
        tvHumidtyPercentage.text = weatherResponse.current?.humidity.toString() + " %"
        tvMonthDay.text = convertStringIntoMonthDay(weatherResponse)
        tvLocation.text = "${weatherResponse.location?.name}-${weatherResponse.location?.country}"
    }

    private fun convertStringIntoDate(weatherResponse: WeatherResponse): String{
        val dateStringList = weatherResponse.current?.last_updated.toString().split(" ")
        val format1 = SimpleDateFormat("yyyy-MM-dd")
        val dt1: Date? = format1.parse(dateStringList[0])
        val dateList = dt1.toString().split(" ")
        val date = "Today, ${dateList[2]} ${dateList[1]}"
        editor?.putString("TDate", date)?.apply()
        return date
    }

    private fun convertStringIntoMonthDay(weatherResponse: WeatherResponse): String{
        val dateStringList = weatherResponse.current?.last_updated.toString().split(" ")
        val format1 = SimpleDateFormat("yyyy-MM-dd")
        val dt1: Date = format1.parse(dateStringList[0])
        val dateList = dt1.toString().split(" ")
        val monthDay = "${dateList[1]} ${dateList[2]}"
        return monthDay
    }

    private fun Url(weatherResponse: WeatherResponse): String{
        val iconUrl = "https:${weatherResponse.current?.condition?.icon.toString()}"
        return iconUrl
    }

}