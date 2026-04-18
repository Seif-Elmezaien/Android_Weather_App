package com.example.weatherapp.ui.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.weatherapp.R
import com.example.weatherapp.model.forecast.Forecastday
import java.text.SimpleDateFormat
import java.util.Date


class DaysAdapter : RecyclerView.Adapter<DaysAdapter.DaysViewHolder>() {

    inner class DaysViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    //we will use differ list because its more accurate : Because it compare between two lists in the background so it wont update the list every time
    private val differCallback = object : DiffUtil.ItemCallback<Forecastday>(){
        override fun areContentsTheSame(oldItem: Forecastday, newItem: Forecastday): Boolean {
            return oldItem == newItem
        }

        override fun areItemsTheSame(oldItem: Forecastday, newItem: Forecastday): Boolean {
            return oldItem.date == newItem.date
        }
    }

    //AsyncListDiffer is a tool that takes two list and compare them and cal the differences
    val differ = AsyncListDiffer(this, differCallback)



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DaysViewHolder {
        return DaysViewHolder(
            LayoutInflater.from(parent.context).inflate(
                R.layout.days_item,
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: DaysViewHolder, position: Int) {
        val forecast = differ.currentList[position]

        holder.itemView.apply {
            val iconUrl = "https:${forecast.day?.condition?.icon.toString()}"

            val format1 = SimpleDateFormat("yyyy-MM-dd")
            val dt1: Date = format1.parse(forecast.date)
            val DateSplitedList = dt1.toString().split(" ")


//            setBackgroundColor(Color.TRANSPARENT)
            findViewById<TextView>(R.id.tvTempDays).text = forecast.day?.avgtemp_c?.toInt().toString() + "°C"
            Glide.with(this).load(iconUrl).into(findViewById(R.id.ivImageDays))
            findViewById<TextView>(R.id.tvDays).text = DateSplitedList[0]

                Log.d("Days", "daysTemp = ${forecast.day?.avgtemp_c.toString() + "°C"} , icon = ${forecast.day?.condition?.icon.toString()} , date = ${DateSplitedList[0]}")
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

}