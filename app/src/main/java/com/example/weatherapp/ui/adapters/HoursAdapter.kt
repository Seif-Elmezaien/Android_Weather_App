package com.example.weatherapp.ui.adapters

import android.graphics.Color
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
import com.example.weatherapp.model.forecast.Hour

class HoursAdapter: RecyclerView.Adapter<HoursAdapter.HoursViewHolder>() {
    inner class HoursViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    //we will use differ list because its more accurate : Because it compare between two lists in the background so it wont update the list every time
    private val differCallback = object : DiffUtil.ItemCallback<Hour>(){

        override fun areContentsTheSame(oldItem: Hour, newItem: Hour): Boolean {
            return oldItem == newItem
        }

        override fun areItemsTheSame(oldItem: Hour, newItem: Hour): Boolean {
            return oldItem.time == newItem.time
        }
    }

    //AsyncListDiffer is a tool that takes two list and compare them and cal the differences
    val differ = AsyncListDiffer(this, differCallback)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HoursViewHolder {
        return HoursViewHolder(
            LayoutInflater.from(parent.context).inflate(
                R.layout.hours_item,
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: HoursViewHolder, position: Int) {
        val hour = differ.currentList[position]

        holder.itemView.apply {
            val iconUrl = "https:${hour.condition?.icon.toString()}"
            val hourSplitedList = hour.time.toString().split(" ")

            setBackgroundColor(Color.TRANSPARENT)
            findViewById<TextView>(R.id.tvTemphours).text = hour.temp_c?.toInt().toString() + "°C"
            Glide.with(this).load(iconUrl).into(findViewById(R.id.ivImagehours))
            findViewById<TextView>(R.id.tvHours).text = hourSplitedList[1]

            Log.d("Hours", "HoursTemp = ${hour.temp_c.toString() + "°C"} , icon = ${hour.condition?.icon} , hour = ${hour.time.toString()}")
        }
    }

    override fun getItemCount(): Int {
       return differ.currentList.size
    }
}