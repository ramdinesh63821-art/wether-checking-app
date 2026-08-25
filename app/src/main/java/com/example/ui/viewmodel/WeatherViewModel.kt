package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.FavoriteLocationEntity
import com.example.data.model.GeocodingLocationItem
import com.example.data.model.WeatherDashboardState
import com.example.data.repository.WeatherRepository
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Locale

class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {

    private val _dashboardState = MutableStateFlow(WeatherDashboardState(isLoading = true))
    val dashboardState: StateFlow<WeatherDashboardState> = _dashboardState.asStateFlow()

    private val _searchResults = MutableStateFlow<List<GeocodingLocationItem>>(emptyList())
    val searchResults: StateFlow<List<GeocodingLocationItem>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _isCelsius = MutableStateFlow(true)
    val isCelsius: StateFlow<Boolean> = _isCelsius.asStateFlow()

    val favoriteLocations: StateFlow<List<FavoriteLocationEntity>> = repository.getAllFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Currently selected location info
    private var currentLat: Double = 40.7128
    private var currentLon: Double = -74.0060
    private var currentCityName: String = "New York"
    private var currentCountryName: String = "United States"

    init {
        // Load default city
        loadWeather(currentLat, currentLon, currentCityName, currentCountryName)
    }

    fun toggleUnit() {
        _isCelsius.value = !_isCelsius.value
    }

    fun loadWeather(lat: Double, lon: Double, name: String, country: String, isManualRefresh: Boolean = false) {
        currentLat = lat
        currentLon = lon
        currentCityName = name
        currentCountryName = country

        viewModelScope.launch {
            if (isManualRefresh) {
                _dashboardState.update { it.copy(isRefreshing = true, errorMessage = null) }
            } else {
                _dashboardState.update { it.copy(isLoading = true, errorMessage = null) }
            }

            val result = repository.getWeatherData(lat, lon, name, country)
            result.onSuccess { state ->
                // Check favorite status
                repository.isFavorite(name).collectLatest { count ->
                    _dashboardState.value = state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isFavorite = count > 0
                    )
                }
            }.onFailure { err ->
                _dashboardState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = err.message ?: "Failed to fetch weather data. Please check your network connection."
                    )
                }
            }
        }
    }

    fun refreshCurrentWeather() {
        loadWeather(currentLat, currentLon, currentCityName, currentCountryName, isManualRefresh = true)
    }

    fun searchLocations(query: String) {
        if (query.trim().length < 2) {
            _searchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            _isSearching.value = true
            val results = repository.searchLocations(query.trim())
            _searchResults.value = results
            _isSearching.value = false
        }
    }

    fun clearSearch() {
        _searchResults.value = emptyList()
        _isSearching.value = false
    }

    fun searchByCoordinates(latStr: String, lonStr: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val lat = latStr.toDoubleOrNull()
        val lon = lonStr.toDoubleOrNull()

        if (lat == null || lat < -90.0 || lat > 90.0) {
            onError("Latitude must be a valid number between -90 and 90")
            return
        }
        if (lon == null || lon < -180.0 || lon > 180.0) {
            onError("Longitude must be a valid number between -180 and 180")
            return
        }

        val name = "Coord (%.2f, %.2f)".format(lat, lon)
        loadWeather(lat, lon, name, "Custom Coordinate")
        onSuccess()
    }

    fun toggleCurrentFavorite() {
        val current = _dashboardState.value.current ?: return
        viewModelScope.launch {
            val isNowFav = repository.toggleFavorite(
                locationName = current.locationName,
                country = current.country,
                latitude = current.latitude,
                longitude = current.longitude,
                temp = current.temperature,
                condition = current.condition
            )
            _dashboardState.update { it.copy(isFavorite = isNowFav) }
        }
    }

    fun deleteFavorite(fav: FavoriteLocationEntity) {
        viewModelScope.launch {
            repository.deleteFavorite(fav)
            if (fav.locationName == currentCityName) {
                _dashboardState.update { it.copy(isFavorite = false) }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun detectDeviceLocation(context: Context, onPermissionNeeded: () -> Unit) {
        try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                if (location != null) {
                    val lat = location.latitude
                    val lon = location.longitude
                    var detectedCity = "My Location"
                    var detectedCountry = "GPS"

                    try {
                        val geocoder = Geocoder(context, Locale.getDefault())
                        @Suppress("DEPRECATION")
                        val addresses = geocoder.getFromLocation(lat, lon, 1)
                        if (!addresses.isNullOrEmpty()) {
                            detectedCity = addresses[0].locality ?: addresses[0].subAdminArea ?: "Current Location"
                            detectedCountry = addresses[0].countryName ?: ""
                        }
                    } catch (_: Exception) {}

                    loadWeather(lat, lon, detectedCity, detectedCountry)
                } else {
                    // Fallback to high accuracy default
                    loadWeather(37.7749, -122.4194, "San Francisco", "United States")
                }
            }.addOnFailureListener {
                onPermissionNeeded()
            }
        } catch (e: SecurityException) {
            onPermissionNeeded()
        }
    }
}

class WeatherViewModelFactory(private val repository: WeatherRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WeatherViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
