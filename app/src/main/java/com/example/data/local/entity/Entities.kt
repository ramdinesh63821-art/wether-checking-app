package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val email: String,
    val passwordHash: String,
    val fullName: String = "",
    val isLoggedIn: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_locations")
data class FavoriteLocationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long = 1,
    val locationName: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val lastTemp: Double = 0.0,
    val lastCondition: String = "",
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "weather_reports")
data class WeatherReportEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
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
    val uvIndex: Double,
    val rainfall: Double,
    val recordedDate: String, // YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis()
)
