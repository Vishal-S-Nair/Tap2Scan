package com.example.emergencyqr

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import java.text.SimpleDateFormat
import java.util.*

class SearchFragment : Fragment() {

private lateinit var searchBar: EditText
private lateinit var searchButton: Button
private lateinit var previousSearchRecyclerView: RecyclerView
private lateinit var searchResultsRecyclerView: RecyclerView
private lateinit var clearHistoryButton: Button

private lateinit var previousSearchAdapter: PreviousSearchAdapter
private lateinit var searchResultsAdapter: SearchResultsAdapter

private var resultLastUpdatedTextView: TextView? = null

private val sharedPrefName = "search_pref"
private val previousSearchKey = "previous_searches"

private var previousSearches = mutableListOf<String>()
private var searchResults = mutableListOf<MedicalRecord>()

override fun onCreateView(
    inflater: LayoutInflater, container: ViewGroup?,
    savedInstanceState: Bundle?
): View {
    val view = inflater.inflate(R.layout.fragment_search, container, false)

    searchBar = view.findViewById(R.id.etSystemId)
    searchButton = view.findViewById(R.id.btnSearch)
    clearHistoryButton = view.findViewById(R.id.btnClear)
    previousSearchRecyclerView = view.findViewById(R.id.previousSearchRecyclerView)
    searchResultsRecyclerView = view.findViewById(R.id.searchResultsRecyclerView)
    resultLastUpdatedTextView = view.findViewById(R.id.resultLastUpdatedTextView)

    setupPreviousSearches()
    setupSearchResults()
    setupSearchBarListener()

    clearHistoryButton.setOnClickListener {
        previousSearches.clear()
        previousSearchAdapter.notifyDataSetChanged()

        searchResults.clear()
        searchResultsAdapter.notifyDataSetChanged()

        val sharedPref = requireContext().getSharedPreferences(sharedPrefName, Context.MODE_PRIVATE)
        sharedPref.edit().remove(previousSearchKey).remove("previous_search_map").apply()

        val emptyView = view.findViewById<View>(R.id.emptyStateLayout)
        emptyView?.visibility = View.VISIBLE

        resultLastUpdatedTextView?.visibility = View.GONE
        searchResultsRecyclerView?.visibility = View.GONE

        Toast.makeText(requireContext(), "Previous searches cleared", Toast.LENGTH_SHORT).show()
    }

    searchButton.setOnClickListener {
        val query = searchBar.text.toString()
        if (query.isNotEmpty()) {
            performSearch(query)
            saveQueryAsRecord(query)
            hideKeyboard()
        } else {
            Toast.makeText(requireContext(), "Enter something to search", Toast.LENGTH_SHORT).show()
        }
    }

    return view
}

private fun setupPreviousSearches() {
    val sharedPref = requireContext().getSharedPreferences(sharedPrefName, Context.MODE_PRIVATE)
    val savedSet = sharedPref.getStringSet(previousSearchKey, null)
    previousSearches = savedSet?.toMutableList() ?: mutableListOf()

    previousSearchAdapter = PreviousSearchAdapter(previousSearches) { selected ->
        searchBar.setText(selected)
        performSearch(selected)
    }

    previousSearchRecyclerView.layoutManager =
        LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
    previousSearchRecyclerView.adapter = previousSearchAdapter
    previousSearchAdapter.notifyDataSetChanged()
}

private fun setupSearchResults() {
    searchResultsAdapter = SearchResultsAdapter(searchResults)
    searchResultsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    searchResultsRecyclerView.adapter = searchResultsAdapter
}

private fun setupSearchBarListener() {
    searchBar.setOnEditorActionListener { _, _, _ ->
        val query = searchBar.text.toString()
        if (query.isNotEmpty()) {
            performSearch(query)
            saveQueryAsRecord(query)
            hideKeyboard()
        }
        true
    }
}

private fun performSearch(query: String) {
    searchResults.clear()
    var isFound = false

    val sharedPref = requireContext().getSharedPreferences("medical_data", Context.MODE_PRIVATE)
    val allKeys = sharedPref.all.keys

    val foundRecords = allKeys.mapNotNull { key ->
        val json = sharedPref.getString(key, null)
        val record = json?.let { Gson().fromJson(it, MedicalRecord::class.java) }

        if (record != null &&
            (record.name.contains(query, true) || record.patientId.contains(query, true))
        ) {
            isFound = true
            record
        } else null
    }.toMutableList()

    searchResults.addAll(foundRecords)

    if (isFound) {
        foundRecords.forEach { saveToPreviousSearches(it) }
    } else {
        Toast.makeText(requireContext(), "No record found", Toast.LENGTH_SHORT).show()
    }

    searchResultsAdapter.notifyDataSetChanged()

    val emptyView = view?.findViewById<View>(R.id.emptyStateLayout)
    if (searchResults.isEmpty()) {
        emptyView?.visibility = View.VISIBLE
        searchResultsRecyclerView?.visibility = View.GONE
        resultLastUpdatedTextView?.visibility = View.GONE
    } else {
        emptyView?.visibility = View.GONE
        searchResultsRecyclerView?.visibility = View.VISIBLE

        // Show last updated for first record inside the same rectangle
        val record = searchResults[0]
        val time = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            .format(Date(record.lastUpdated))
        resultLastUpdatedTextView?.text = "Last Updated: $time"
        resultLastUpdatedTextView?.visibility = View.VISIBLE
    }
}

private fun saveToPreviousSearches(record: MedicalRecord) {
    val sharedPref = requireContext().getSharedPreferences(sharedPrefName, Context.MODE_PRIVATE)
    val editor = sharedPref.edit()

    val previousMapJson = sharedPref.getString("previous_search_map", "{}")
    val type = object : com.google.gson.reflect.TypeToken<MutableMap<String, String>>() {}.type
    val previousMap: MutableMap<String, String> = Gson().fromJson(previousMapJson, type) ?: mutableMapOf()

    previousMap[record.patientId] = Gson().toJson(record)
    editor.putString("previous_search_map", Gson().toJson(previousMap))
    editor.apply()

    if (!previousSearches.contains(record.patientId)) {
        previousSearches.add(0, record.patientId)
        previousSearchAdapter.notifyDataSetChanged()
        editor.putStringSet(previousSearchKey, previousSearches.toSet())
        editor.apply()
    }
}

private fun saveQueryAsRecord(query: String) {
    val sharedPref = requireContext().getSharedPreferences(sharedPrefName, Context.MODE_PRIVATE)
    val editor = sharedPref.edit()

    if (!previousSearches.contains(query)) {
        previousSearches.add(0, query)
        previousSearchAdapter.notifyDataSetChanged()
        editor.putStringSet(previousSearchKey, previousSearches.toSet())
        editor.apply()
    }
}

private fun hideKeyboard() {
    val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.hideSoftInputFromWindow(searchBar.windowToken, 0)
}
}