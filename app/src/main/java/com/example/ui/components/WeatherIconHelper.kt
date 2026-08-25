package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

object WeatherIconHelper {
    fun getConditionEmoji(code: Int, isDay: Boolean = true): String {
        return when (code) {
            0 -> if (isDay) "☀️" else "🌙"
            1, 2 -> if (isDay) "🌤️" else "☁️"
            3 -> "☁️"
            45, 48 -> "🌫️"
            51, 53, 55 -> "🌦️"
            56, 57 -> "🌧️"
            61, 62, 63 -> "🌧️"
            65, 66, 67 -> "⛈️"
            71, 73, 75, 77 -> "❄️"
            80, 81, 82 -> "🌧️"
            85, 86 -> "🌨️"
            95, 96, 99 -> "⛈️"
            else -> "⛅"
        }
    }

    fun getConditionVector(code: Int): ImageVector {
        return when (code) {
            0 -> Icons.Filled.WbSunny
            1, 2 -> Icons.Filled.CloudQueue
            3 -> Icons.Filled.Cloud
            45, 48 -> Icons.Filled.BlurOn
            51, 53, 55, 61, 62, 63, 80, 81, 82 -> Icons.Filled.WaterDrop
            65, 66, 67, 95, 96, 99 -> Icons.Filled.Thunderstorm
            71, 73, 75, 77, 85, 86 -> Icons.Filled.AcUnit
            else -> Icons.Filled.WbCloudy
        }
    }

    fun getUvLevel(uv: Double): Pair<String, Color> {
        return when {
            uv <= 2.9 -> "Low (${uv.toInt()})" to Color(0xFF4CAF50)
            uv <= 5.9 -> "Moderate (${uv.toInt()})" to Color(0xFFFBC02D)
            uv <= 7.9 -> "High (${uv.toInt()})" to Color(0xFFFF9800)
            uv <= 10.9 -> "Very High (${uv.toInt()})" to Color(0xFFF44336)
            else -> "Extreme (${uv.toInt()})" to Color(0xFF9C27B0)
        }
    }

    fun formatTemp(celsius: Double, isCelsius: Boolean): String {
        return if (isCelsius) {
            "${celsius.toInt()}°C"
        } else {
            val fahrenheit = (celsius * 9.0 / 5.0) + 32.0
            "${fahrenheit.toInt()}°F"
        }
    }

    fun formatTempRaw(celsius: Double, isCelsius: Boolean): String {
        return if (isCelsius) {
            "${celsius.toInt()}°"
        } else {
            val fahrenheit = (celsius * 9.0 / 5.0) + 32.0
            "${fahrenheit.toInt()}°"
        }
    }

    fun formatWindSpeed(kmh: Double): String {
        return "%.1f km/h".format(kmh)
    }

    fun getWindDirectionText(degrees: Double): String {
        val directions = arrayOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW")
        val index = (((degrees % 360) / 22.5) + 0.5).toInt() % 16
        return directions[index]
    }
}
