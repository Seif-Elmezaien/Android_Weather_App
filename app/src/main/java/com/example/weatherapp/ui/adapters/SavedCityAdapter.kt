package com.example.weatherapp.ui.adapters

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.weatherapp.R
import com.example.weatherapp.model.forecast.Current
import com.example.weatherapp.model.forecast.WeatherResponse
import com.example.weatherapp.model.search.SearchResponseItem

class SavedCityAdapter(
    val context: Context
): RecyclerView.Adapter<SavedCityAdapter.SavedViewHolder>() {

    inner class SavedViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    //we will use differ list because its more accurate : Because it compare between two lists in the background so it wont update the list every time
    private val differCallback = object : DiffUtil.ItemCallback<WeatherResponse>(){
        override fun areContentsTheSame(
            oldItem: WeatherResponse,
            newItem: WeatherResponse
        ): Boolean {
            return  oldItem == newItem
        }

        override fun areItemsTheSame(oldItem: WeatherResponse, newItem: WeatherResponse): Boolean {
            return oldItem.location?.lat == newItem.location?.lat  && oldItem.location?.lon == newItem.location?.lon
        }
    }

    //AsyncListDiffer is a tool that takes two list and compare them and cal the differences
    val differ = AsyncListDiffer(this, differCallback)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedViewHolder {
        return SavedViewHolder(
            LayoutInflater.from(parent.context).inflate(
                R.layout.saved_city_item,
                parent,
                false
            )
        )
    }

    private var onItemClickListener: ((WeatherResponse) -> Unit)? = null

    override fun onBindViewHolder(holder: SavedViewHolder, position: Int) {
        var sharedPref: SharedPreferences = context.getSharedPreferences("Location", Context.MODE_PRIVATE)
        val current = differ.currentList[position].current
        holder.itemView.apply {
            val iconUrl = "https:${current?.condition?.icon.toString()}"

            findViewById<TextView>(R.id.tvCity).text = differ.currentList[position].location?.name
            Glide.with(this).load(iconUrl).into(findViewById(R.id.ivWeatherNow))
            findViewById<TextView>(R.id.tvDegree).text = current?.temp_c?.toInt().toString() + "°"
            findViewById<TextView>(R.id.tvWindSpeed).text = current?.wind_kph?.toInt().toString() +" Km/h"
            findViewById<TextView>(R.id.tvHumidtyPercentage).text = current?.humidity.toString()+" %"

            setOnClickListener {
                onItemClickListener?.let { it(differ.currentList[position]) }
            }
        }
    }

    fun setOnItemClickListener(listener: (WeatherResponse) -> Unit) {
        onItemClickListener = listener
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }
}