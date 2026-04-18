package com.example.weatherapp.ui.adapters

import android.content.Context
import android.content.SharedPreferences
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
import com.example.weatherapp.model.search.SearchResponse
import com.example.weatherapp.model.search.SearchResponseItem
import java.text.SimpleDateFormat
import java.util.Date
import kotlin.math.log

class SearchCityAdapter(
    context: Context
): RecyclerView.Adapter<SearchCityAdapter.SearchViewHolder>(
) {

    inner class SearchViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    //we will use differ list because its more accurate : Because it compare between two lists in the background so it wont update the list every time
    private val differCallback = object : DiffUtil.ItemCallback<SearchResponseItem>(){

        override fun areContentsTheSame(oldItem: SearchResponseItem, newItem: SearchResponseItem): Boolean {
            return oldItem == newItem
        }

        override fun areItemsTheSame(oldItem: SearchResponseItem, newItem: SearchResponseItem): Boolean {
            return oldItem.lat == newItem.lat || oldItem.lon == newItem.lon
        }
    }

    //AsyncListDiffer is a tool that takes two list and compare them and cal the differences
    val differ = AsyncListDiffer(this, differCallback)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchViewHolder {
        return SearchViewHolder(
            LayoutInflater.from(parent.context).inflate(
                R.layout.search_city_items,
                parent,
                false
            )
        )
    }

    private var onItemClickListener: ((SearchResponseItem) -> Unit)? = null

    override fun onBindViewHolder(holder: SearchViewHolder, position: Int) {
        holder.itemView.apply {
            findViewById<TextView>(R.id.tvCity).text = "${differ.currentList[position].name} - ${differ.currentList[position].country}"

            setOnClickListener {
                var sharedPref: SharedPreferences = context.getSharedPreferences("Location", Context.MODE_PRIVATE)
                var editor : SharedPreferences.Editor?= sharedPref.edit()

                editor?.putString("SearchLatLon", "${differ.currentList[position].lat},${differ.currentList[position].lon}")?.apply()

                onItemClickListener?.let { it(differ.currentList[position]) }
            }
        }
    }

    fun setOnItemClickListener(listener: (SearchResponseItem) -> Unit) {
        onItemClickListener = listener
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }
}

