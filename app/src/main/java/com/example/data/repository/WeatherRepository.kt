package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.entity.FavoriteLocationEntity
import com.example.data.local.entity.WeatherReportEntity
import com.example.data.model.*
import com.example.data.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

class WeatherRepository(private val db: AppDatabase) {
    private val weatherApi = RetrofitClient.weatherApi
    private val geocodingApi = RetrofitClient.geocodingApi
    private val favoriteDao = db.favoriteLocationDao()
    private val reportDao = db.weatherReportDao()

    suspend fun getWeatherData(
        latitude: Double,
        longitude: Double,
        locationName: String,
        country: String
    ): Result<WeatherDashboardState> {
        return try {
            val response = weatherApi.getForecast(latitude, longitude)
            val currentDto = response.current
                ?: return Result.failure(Exception("No current weather data available"))

            val conditionDesc = WeatherCodeHelper.getWeatherDescription(currentDto.weatherCode)

            // Parse Sunrise/Sunset from daily if available
            val sunriseRaw = response.daily?.sunrise?.firstOrNull() ?: ""
            val sunsetRaw = response.daily?.sunset?.firstOrNull() ?: ""
            val sunriseFormatted = formatTime(sunriseRaw)
            val sunsetFormatted = formatTime(sunsetRaw)

            val currentWeather = CurrentWeather(
                locationName = locationName,
                country = country,
                latitude = latitude,
                longitude = longitude,
                temperature = currentDto.temperature2m,
                feelsLike = currentDto.apparentTemperature ?: currentDto.temperature2m,
                condition = conditionDesc,
                conditionCode = currentDto.weatherCode,
                humidity = currentDto.relativeHumidity2m?.toInt() ?: 0,
                pressure = currentDto.surfacePressure ?: 1013.25,
                windSpeed = currentDto.windSpeed10m ?: 0.0,
                windDirection = currentDto.windDirection10m ?: 0.0,
                visibility = (currentDto.visibility ?: 10000.0) / 1000.0, // in km
                uvIndex = currentDto.uvIndex ?: 0.0,
                sunrise = sunriseFormatted,
                sunset = sunsetFormatted,
                lastUpdated = System.currentTimeMillis()
            )

            // Hourly items (next 24 hours)
            val hourlyItems = mutableListOf<HourlyForecastItem>()
            val hourlyDto = response.hourly
            if (hourlyDto != null && hourlyDto.time.isNotEmpty()) {
                val nowIso = SimpleDateFormat("yyyy-MM-dd'T'HH", Locale.US).format(Date())
                var startIndex = hourlyDto.time.indexOfFirst { it.startsWith(nowIso) }
                if (startIndex < 0) startIndex = 0

                val count = minOf(24, hourlyDto.time.size - startIndex)
                for (i in 0 until count) {
                    val idx = startIndex + i
                    val timeStr = hourlyDto.time[idx]
                    val displayHour = if (i == 0) "Now" else formatHour(timeStr)
                    val code = hourlyDto.weatherCode.getOrElse(idx) { 0 }
                    val isDay = hourlyDto.isDay?.getOrElse(idx) { 1 } == 1

                    hourlyItems.add(
                        HourlyForecastItem(
                            time = timeStr,
                            displayHour = displayHour,
                            temperature = hourlyDto.temperature2m.getOrElse(idx) { 0.0 },
                            condition = WeatherCodeHelper.getWeatherDescription(code),
                            conditionCode = code,
                            rainProbability = hourlyDto.precipitationProbability?.getOrElse(idx) { 0 } ?: 0,
                            windSpeed = hourlyDto.windSpeed10m?.getOrElse(idx) { 0.0 } ?: 0.0,
                            isDay = isDay
                        )
                    )
                }
            }

            // Daily items (7 days)
            val dailyItems = mutableListOf<DailyForecastItem>()
            val dailyDto = response.daily
            if (dailyDto != null) {
                for (i in dailyDto.time.indices) {
                    val dateStr = dailyDto.time[i]
                    val displayDay = if (i == 0) "Today" else formatDayOfWeek(dateStr)
                    val code = dailyDto.weatherCode.getOrElse(i) { 0 }

                    dailyItems.add(
                        DailyForecastItem(
                            date = dateStr,
                            displayDay = displayDay,
                            condition = WeatherCodeHelper.getWeatherDescription(code),
                            conditionCode = code,
                            tempMin = dailyDto.temperature2mMin.getOrElse(i) { 0.0 },
                            tempMax = dailyDto.temperature2mMax.getOrElse(i) { 0.0 },
                            rainProbability = dailyDto.precipitationProbabilityMax?.getOrElse(i) { 0 } ?: 0,
                            humidity = currentDto.relativeHumidity2m?.toInt() ?: 50,
                            windSpeed = dailyDto.windSpeed10mMax?.getOrElse(i) { 0.0 } ?: 0.0,
                            uvIndexMax = dailyDto.uvIndexMax?.getOrElse(i) { 0.0 } ?: 0.0,
                            sunrise = formatTime(dailyDto.sunrise?.getOrElse(i) { "" } ?: ""),
                            sunset = formatTime(dailyDto.sunset?.getOrElse(i) { "" } ?: "")
                        )
                    )
                }
            }

            // Automatically record snapshot to weather history database
            val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            reportDao.insertReport(
                WeatherReportEntity(
                    locationName = locationName,
                    country = country,
                    latitude = latitude,
                    longitude = longitude,
                    temperature = currentDto.temperature2m,
                    feelsLike = currentDto.apparentTemperature ?: currentDto.temperature2m,
                    condition = conditionDesc,
                    conditionCode = currentDto.weatherCode,
                    humidity = currentDto.relativeHumidity2m?.toInt() ?: 0,
                    pressure = currentDto.surfacePressure ?: 1013.25,
                    windSpeed = currentDto.windSpeed10m ?: 0.0,
                    uvIndex = currentDto.uvIndex ?: 0.0,
                    rainfall = (hourlyDto?.precipitationProbability?.firstOrNull() ?: 0).toDouble(),
                    recordedDate = todayDate
                )
            )

            // Update favorite location cache if present
            val existingFav = favoriteDao.getFavoriteByName(locationName)
            if (existingFav != null) {
                favoriteDao.insertFavorite(
                    existingFav.copy(
                        lastTemp = currentDto.temperature2m,
                        lastCondition = conditionDesc
                    )
                )
            }

            Result.success(
                WeatherDashboardState(
                    current = currentWeather,
                    hourly = hourlyItems,
                    daily = dailyItems,
                    isLoading = false,
                    isRefreshing = false
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun searchLocations(query: String): List<GeocodingLocationItem> {
        return try {
            val response = geocodingApi.searchLocation(name = query)
            response.results ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getAllFavorites(): Flow<List<FavoriteLocationEntity>> = favoriteDao.getAllFavorites()

    fun isFavorite(locationName: String): Flow<Int> = favoriteDao.isFavoriteFlow(locationName)

    suspend fun toggleFavorite(
        locationName: String,
        country: String,
        latitude: Double,
        longitude: Double,
        temp: Double = 0.0,
        condition: String = ""
    ): Boolean {
        val existing = favoriteDao.getFavoriteByName(locationName)
        return if (existing != null) {
            favoriteDao.deleteFavoriteByName(locationName)
            false
        } else {
            favoriteDao.insertFavorite(
                FavoriteLocationEntity(
                    locationName = locationName,
                    country = country,
                    latitude = latitude,
                    longitude = longitude,
                    lastTemp = temp,
                    lastCondition = condition
                )
            )
            true
        }
    }

    suspend fun deleteFavorite(favorite: FavoriteLocationEntity) {
        favoriteDao.deleteFavorite(favorite)
    }

    fun getAllHistoryReports(): Flow<List<WeatherReportEntity>> = reportDao.getAllReports()

    fun searchHistoryReports(query: String): Flow<List<WeatherReportEntity>> =
        if (query.isBlank()) reportDao.getAllReports() else reportDao.searchReportsByLocation(query)

    fun filterHistoryReportsByDate(date: String): Flow<List<WeatherReportEntity>> =
        reportDao.filterReportsByDate(date)

    suspend fun clearHistory() {
        reportDao.clearAllReports()
    }

    suspend fun deleteHistoryReport(id: Long) {
        reportDao.deleteReportById(id)
    }

    private fun formatTime(isoTime: String): String {
        return try {
            if (isoTime.isBlank()) return "--:--"
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
            val outputFormat = SimpleDateFormat("hh:mm a", Locale.US)
            val date = inputFormat.parse(isoTime)
            if (date != null) outputFormat.format(date) else isoTime
        } catch (e: Exception) {
            isoTime
        }
    }

    private fun formatHour(isoTime: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
            val outputFormat = SimpleDateFormat("h a", Locale.US)
            val date = inputFormat.parse(isoTime)
            if (date != null) outputFormat.format(date) else isoTime
        } catch (e: Exception) {
            isoTime
        }
    }

    private fun formatDayOfWeek(isoDate: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outputFormat = SimpleDateFormat("EEE, MMM d", Locale.US)
            val date = inputFormat.parse(isoDate)
            if (date != null) outputFormat.format(date) else isoDate
        } catch (e: Exception) {
            isoDate
        }
    }
}
