package com.example.data.model

object WeatherCodeHelper {
    fun getWeatherDescription(code: Int): String {
        return when (code) {
            0 -> "Clear Sky"
            1 -> "Mainly Clear"
            2 -> "Partly Cloudy"
            3 -> "Overcast"
            45, 48 -> "Foggy & Rime"
            51, 53, 55 -> "Drizzle"
            56, 57 -> "Freezing Drizzle"
            61 -> "Slight Rain"
            62, 63 -> "Moderate Rain"
            65 -> "Heavy Rain"
            66, 67 -> "Freezing Rain"
            71 -> "Slight Snow"
            73, 75 -> "Snow Fall"
            77 -> "Snow Grains"
            80, 81 -> "Rain Showers"
            82 -> "Violent Rain Showers"
            85, 86 -> "Snow Showers"
            95 -> "Thunderstorm"
            96, 99 -> "Thunderstorm with Hail"
            else -> "Partly Cloudy"
        }
    }

    fun isRainy(code: Int): Boolean {
        return code in 51..67 || code in 80..82 || code in 95..99
    }

    fun isSnowy(code: Int): Boolean {
        return code in 71..77 || code in 85..86
    }

    fun isCloudy(code: Int): Boolean {
        return code in 1..3 || code in 45..48
    }

    fun isSunny(code: Int): Boolean {
        return code == 0
    }
}
