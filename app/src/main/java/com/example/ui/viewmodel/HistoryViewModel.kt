package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.WeatherReportEntity
import com.example.data.repository.WeatherRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HistoryViewModel(private val repository: WeatherRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedDateFilter = MutableStateFlow<String?>(null)
    val selectedDateFilter: StateFlow<String?> = _selectedDateFilter.asStateFlow()

    val historyReports: StateFlow<List<WeatherReportEntity>> = combine(
        repository.getAllHistoryReports(),
        _searchQuery,
        _selectedDateFilter
    ) { reports, query, dateFilter ->
        reports.filter { report ->
            val matchesQuery = query.isBlank() ||
                    report.locationName.contains(query, ignoreCase = true) ||
                    report.country.contains(query, ignoreCase = true)
            val matchesDate = dateFilter.isNullOrBlank() || report.recordedDate == dateFilter
            matchesQuery && matchesDate
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setDateFilter(date: String?) {
        _selectedDateFilter.value = date
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedDateFilter.value = null
    }

    fun deleteReport(id: Long) {
        viewModelScope.launch {
            repository.deleteHistoryReport(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}

class HistoryViewModelFactory(private val repository: WeatherRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HistoryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
