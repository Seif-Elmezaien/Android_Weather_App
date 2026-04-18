package com.example.weatherapp.ui.fragment

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherapp.R
import com.example.weatherapp.ui.adapters.SavedCityAdapter
import com.example.weatherapp.ui.adapters.SearchCityAdapter
import com.example.weatherapp.model.search.SearchResponse
import com.example.weatherapp.model.search.SearchResponseItem
import com.example.weatherapp.ui.WeatherViewModel
import com.example.weatherapp.ui.activity.WeatherActivity
import com.example.weatherapp.util.Resource
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class SavedCitiesFragment : Fragment() {

    lateinit var viewModel: WeatherViewModel
    var sharedPref: SharedPreferences? = null
    lateinit var searchCityAdapter: SearchCityAdapter
    lateinit var savedCityAdapter: SavedCityAdapter
    lateinit var tvTDate: TextView
    lateinit var rvFav: RecyclerView
    lateinit var rvSearch: RecyclerView
    lateinit var ibAdd: ImageButton
    lateinit var etSearchBar: EditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_saved_cities, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initialization(view)
        setUpSavedRecyclerView()
        ibAdd.setOnClickListener {
            setUpButtonSheet(view)
            setUpSearchRecyclerView()
            getSearchResponse()
        }
        getCityDatabase(view)

        savedCityAdapter.setOnItemClickListener{
            val bundle = Bundle().apply {
                putSerializable("Weather", it )
            }
            findNavController().navigate(
                R.id.action_savedCitiesFragment_to_detailsFragment2,
                bundle
            )
        }
    }

    fun initialization(view: View) {
        viewModel = (requireActivity() as WeatherActivity).viewModel
        sharedPref = activity?.getSharedPreferences("Location", Context.MODE_PRIVATE)
        searchCityAdapter = SearchCityAdapter(requireContext())
        savedCityAdapter = SavedCityAdapter(requireContext())
        tvTDate = view.findViewById(R.id.tvTDate)
        tvTDate.text = sharedPref?.getString("TDate", "null").toString()
        rvFav = view.findViewById(R.id.rvFav)
        ibAdd = view.findViewById(R.id.ibAdd)
    }

    private fun setUpSavedRecyclerView() {
        rvFav.apply {
            adapter = savedCityAdapter
            layoutManager = LinearLayoutManager(activity)
        }
    }

    private fun setUpSearchRecyclerView() {
        rvSearch.apply {
            adapter = searchCityAdapter
            layoutManager = LinearLayoutManager(activity)
        }
    }

    private fun getSearchResponse() {
        var job: Job? = null
        etSearchBar.addTextChangedListener { editable ->
            job?.cancel()
            job = MainScope().launch {
                delay(500L)
                editable?.let {
                    if (editable.toString().isNotEmpty()) {
                        viewModel.searchForCountry(editable.toString())
                    }
                }
            }
        }
        viewModel.searchCity.observe(viewLifecycleOwner, Observer { response ->
            when (response) {
                is Resource.Success -> {
                    response.data?.let { searchResponse ->
                        searchCityAdapter.differ.submitList(searchResponse)
                    }
                }

                is Resource.Error -> {
                    response.message?.let { message ->
                        Toast.makeText(activity, "Please connect to the network" , Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }

    private fun setUpButtonSheet(view1: View) {
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val view =
            LayoutInflater.from(requireContext()).inflate(R.layout.bottom_sheet_layout, null)
        bottomSheetDialog.setContentView(view)
        bottomSheetDialog.show()
        var etSearchBar = view.findViewById<EditText>(R.id.etSearchBar)
        var rvSearch = view.findViewById<RecyclerView>(R.id.rvSearch)
        this.etSearchBar = etSearchBar
        this.rvSearch = rvSearch

        searchCityAdapter.setOnItemClickListener {
            getCityDataResponse(view1)
            bottomSheetDialog.dismiss()
        }
    }

    private fun getCityDataResponse(view: View) {
        viewModel.getSavedCitiesFromApi(sharedPref?.getString("SearchLatLon", "null").toString())
        viewModel.savedCities.observe(viewLifecycleOwner, Observer { response ->
            when (response) {
                is Resource.Success -> {
                    response.data?.let { searchResponse ->
                        viewModel.upsert(searchResponse)
                        Snackbar.make(view, "Saved Successfully", Snackbar.LENGTH_SHORT).show()
                    }
                }
                is Resource.Error -> {
                    response.message?.let { message ->
                        Snackbar.make(view, "An error occured: $message", Snackbar.LENGTH_SHORT)
                            .show()

                    }
                }
            }
        })
    }

    private fun getCityDatabase(view: View) {
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ){
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val saved = savedCityAdapter.differ.currentList[position]
                viewModel.deleteSaved(saved)
                Snackbar.make(view, "deleted", Snackbar.LENGTH_LONG).apply {
                    setAction("Undo"){
                        viewModel.upsert(saved)
                    }
                    show()
                }
            }
        }

        ItemTouchHelper(itemTouchHelperCallback).apply {
            attachToRecyclerView(view.findViewById(R.id.rvFav))
        }
        viewModel.getAllWeatherData().observe(viewLifecycleOwner, Observer { saved ->
            savedCityAdapter.differ.submitList(saved)
            Log.i("seeef", "${saved}")
        })
    }
}