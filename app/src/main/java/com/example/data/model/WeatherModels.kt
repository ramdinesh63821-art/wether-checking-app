package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// UI Presentation Models
data class CurrentWeather(
    val locationName: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val temperature: Double,
    val feelsLike: Double,
    val condition: String,
    val conditionCode: Int,
    val humidity: Int,
    val pressure: Double,
    val windSpeed: Double,
    val windDirection: Double,
    val visibility: Double,
    val uvIndex: Double,
    val sunrise: String,
    val sunset: String,
    val lastUpdated: Long = System.currentTimeMillis()
)

data class HourlyForecastItem(
    val time: String,
    val displayHour: String,
    val temperature: Double,
    val condition: String,
    val conditionCode: Int,
    val rainProbability: Int,
    val windSpeed: Double,
    val isDay: Boolean = true
)

data class DailyForecastItem(
    val date: String,
    val displayDay: String,
    val condition: String,
    val conditionCode: Int,
    val tempMin: Double,
    val tempMax: Double,
    val rainProbability: Int,
    val humidity: Int,
    val windSpeed: Double,
    val uvIndexMax: Double,
    val sunrise: String,
    val sunset: String
)

data class WeatherDashboardState(
    val current: CurrentWeather? = null,
    val hourly: List<HourlyForecastItem> = emptyList(),
    val daily: List<DailyForecastItem> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val isFavorite: Boolean = false
)

// Open-Meteo Geocoding Models
@JsonClass(generateAdapter = true)
data class GeocodingResponse(
    @Json(name = "results") val results: List<GeocodingLocationItem>? = null
)

@JsonClass(generateAdapter = true)
data class GeocodingLocationItem(
    @Json(name = "id") val id: Long? = null,
    @Json(name = "name") val name: String,
    @Json(name = "latitude") val latitude: Double,
    @Json(name = "longitude") val longitude: Double,
    @Json(name = "country") val country: String? = null,
    @Json(name = "country_code") val countryCode: String? = null,
    @Json(name = "admin1") val admin1: String? = null,
    @Json(name = "timezone") val timezone: String? = null
)

// Open-Meteo Weather Response DTO
@JsonClass(generateAdapter = true)
data class OpenMeteoWeatherResponse(
    @Json(name = "latitude") val latitude: Double,
    @Json(name = "longitude") val longitude: Double,
    @Json(name = "timezone") val timezone: String? = null,
    @Json(name = "current") val current: OpenMeteoCurrentWeather? = null,
    @Json(name = "hourly") val hourly: OpenMeteoHourlyWeather? = null,
    @Json(name = "daily") val daily: OpenMeteoDailyWeather? = null
)

@JsonClass(generateAdapter = true)
data class OpenMeteoCurrentWeather(
    @Json(name = "time") val time: String,
    @Json(name = "temperature_2m") val temperature2m: Double,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Double? = null,
    @Json(name = "apparent_temperature") val apparentTemperature: Double? = null,
    @Json(name = "is_day") val isDay: Int? = null,
    @Json(name = "weather_code") val weatherCode: Int,
    @Json(name = "surface_pressure") val surfacePressure: Double? = null,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double? = null,
    @Json(name = "wind_direction_10m") val windDirection10m: Double? = null,
    @Json(name = "uv_index") val uvIndex: Double? = null,
    @Json(name = "visibility") val visibility: Double? = null
)

@JsonClass(generateAdapter = true)
data class OpenMeteoHourlyWeather(
    @Json(name = "time") val time: List<String>,
    @Json(name = "temperature_2m") val temperature2m: List<Double>,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: List<Double>? = null,
    @Json(name = "weather_code") val weatherCode: List<Int>,
    @Json(name = "precipitation_probability") val precipitationProbability: List<Int>? = null,
    @Json(name = "wind_speed_10m") val windSpeed10m: List<Double>? = null,
    @Json(name = "is_day") val isDay: List<Int>? = null
)

@JsonClass(generateAdapter = true)
data class OpenMeteoDailyWeather(
    @Json(name = "time") val time: List<String>,
    @Json(name = "weather_code") val weatherCode: List<Int>,
    @Json(name = "temperature_2m_max") val temperature2mMax: List<Double>,
    @Json(name = "temperature_2m_min") val temperature2mMin: List<Double>,
    @Json(name = "precipitation_probability_max") val precipitationProbabilityMax: List<Int>? = null,
    @Json(name = "wind_speed_10m_max") val windSpeed10mMax: List<Double>? = null,
    @Json(name = "uv_index_max") val uvIndexMax: List<Double>? = null,
    @Json(name = "sunrise") val sunrise: List<String>? = null,
    @Json(name = "sunset") val sunset: List<String>? = null
)
