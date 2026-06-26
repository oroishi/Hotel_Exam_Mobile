package com.example.hotel_exam.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.hotel_exam.data.AppSettings
import com.example.hotel_exam.data.Trip
import com.example.hotel_exam.data.TripRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TripsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TripRepository(application)

    private val _trips = MutableStateFlow<List<Trip>>(emptyList())
    val trips: StateFlow<List<Trip>> = _trips.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterFromDate = MutableStateFlow("")
    val filterFromDate: StateFlow<String> = _filterFromDate.asStateFlow()

    private val _filterToDate = MutableStateFlow("")
    val filterToDate: StateFlow<String> = _filterToDate.asStateFlow()

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    init {
        _trips.value = repository.loadAll()
        _settings.value = repository.loadSettings(application)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setDateFilter(from: String, to: String) {
        _filterFromDate.value = from
        _filterToDate.value = to
    }

    fun clearFilters() {
        _filterFromDate.value = ""
        _filterToDate.value = ""
    }

    fun getById(id: String): Trip? = _trips.value.find { it.id == id }

    fun addOrUpdate(trip: Trip) {
        val current = _trips.value.toMutableList()
        val idx = current.indexOfFirst { it.id == trip.id }
        if (idx >= 0) current[idx] = trip else current.add(trip)
        _trips.value = current
        repository.saveAll(current)
    }

    fun delete(id: String) {
        val current = _trips.value.filterNot { it.id == id }
        _trips.value = current
        repository.saveAll(current)
    }

    fun updateSettings(settings: AppSettings) {
        _settings.value = settings
        repository.saveSettings(getApplication(), settings)
    }

    fun filteredTrips(): List<Trip> {
        val query = _searchQuery.value.trim().lowercase()
        val from = _filterFromDate.value
        val to = _filterToDate.value
        return _trips.value.filter { trip ->
            val matchesQuery = query.isEmpty() ||
                trip.title.lowercase().contains(query) ||
                trip.hotelName.lowercase().contains(query) ||
                trip.hotelAddress.lowercase().contains(query)
            val matchesFrom = from.isEmpty() || trip.endDate.isEmpty() || trip.endDate >= from
            val matchesTo = to.isEmpty() || trip.startDate.isEmpty() || trip.startDate <= to
            matchesQuery && matchesFrom && matchesTo
        }
    }
}
