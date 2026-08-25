package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrentWeather
import com.example.data.model.DailyForecastItem
import com.example.data.model.HourlyForecastItem
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HeroWeatherBentoCard(
    current: CurrentWeather,
    dailyList: List<DailyForecastItem>,
    isCelsius: Boolean,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayDaily = dailyList.firstOrNull()
    val highTemp = todayDaily?.tempMax ?: current.temperature
    val lowTemp = todayDaily?.tempMin ?: (current.temperature - 5.0)

    val lastUpdatedFormatted = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(current.lastUpdated))

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(32.dp))
            .testTag("hero_weather_card"),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFD3E3FD)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // Top row: Location & Condition Icon & Favorite Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = current.locationName,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B),
                            letterSpacing = (-0.5).sp
                        )
                    }
                    if (current.country.isNotBlank()) {
                        Text(
                            text = current.country,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF475569)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${current.condition} • Feels like ${WeatherIconHelper.formatTempRaw(current.feelsLike, isCelsius)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF334155)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onFavoriteToggle,
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.8f), CircleShape)
                            .testTag("favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Favorite location",
                            tint = if (isFavorite) Color(0xFFFFB300) else Color(0xFF64748B)
                        )
                    }

                    Text(
                        text = WeatherIconHelper.getConditionEmoji(current.conditionCode),
                        fontSize = 44.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Bottom row: Big Temperature & High/Low & Updated Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = WeatherIconHelper.formatTempRaw(current.temperature, isCelsius),
                    fontSize = 62.sp,
                    fontWeight = FontWeight.Light,
                    fontStyle = FontStyle.Italic,
                    color = Color(0xFF0F172A),
                    letterSpacing = (-2).sp
                )

                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        color = Color(0xFF1D4ED8).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "H: ${WeatherIconHelper.formatTempRaw(highTemp, isCelsius)} / L: ${WeatherIconHelper.formatTempRaw(lowTemp, isCelsius)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D4ED8),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onRefresh() }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Refresh weather",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Updated: $lastUpdatedFormatted",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BentoMetricsGrid(
    current: CurrentWeather,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Row 1: Humidity & Wind
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Humidity Box
            BentoSmallMetricBox(
                title = "HUMIDITY",
                value = "${current.humidity}%",
                subtitle = if (current.humidity > 70) "Humid" else if (current.humidity < 30) "Dry" else "Comfortable",
                emoji = "💧",
                backgroundColor = Color(0xFFFEF7FF),
                borderColor = Color(0xFFE9D5FF),
                accentColor = Color(0xFF9333EA),
                progress = (current.humidity / 100f).coerceIn(0f, 1f),
                modifier = Modifier.weight(1f)
            )

            // Wind Box
            BentoSmallMetricBox(
                title = "WIND",
                value = WeatherIconHelper.formatWindSpeed(current.windSpeed),
                subtitle = "Dir: ${WeatherIconHelper.getWindDirectionText(current.windDirection)}",
                emoji = "💨",
                backgroundColor = Color(0xFFFFF8F1),
                borderColor = Color(0xFFFFEDD5),
                accentColor = Color(0xFFEA580C),
                progress = (current.windSpeed / 50.0).toFloat().coerceIn(0f, 1f),
                modifier = Modifier.weight(1f)
            )
        }

        // Row 2: UV Index & Visibility
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val uvPair = WeatherIconHelper.getUvLevel(current.uvIndex)
            // UV Index Box
            BentoSmallMetricBox(
                title = "UV INDEX",
                value = "%.1f".format(current.uvIndex),
                subtitle = uvPair.first,
                emoji = "☀️",
                backgroundColor = Color(0xFFF1F9F1),
                borderColor = Color(0xFFDCFCE7),
                accentColor = Color(0xFF16A34A),
                progress = (current.uvIndex / 11.0).toFloat().coerceIn(0f, 1f),
                modifier = Modifier.weight(1f)
            )

            // Visibility Box
            BentoSmallMetricBox(
                title = "VISIBILITY",
                value = "%.1f km".format(current.visibility),
                subtitle = if (current.visibility >= 10.0) "Clear view" else "Moderate",
                emoji = "👁️",
                backgroundColor = Color(0xFFF7F9FF),
                borderColor = Color(0xFFDBEAFE),
                accentColor = Color(0xFF2563EB),
                progress = (current.visibility / 10.0).toFloat().coerceIn(0f, 1f),
                modifier = Modifier.weight(1f)
            )
        }

        // Row 3: Pressure, Sunrise & Sunset
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pressure Box
            BentoSmallMetricBox(
                title = "PRESSURE",
                value = "${current.pressure.toInt()} hPa",
                subtitle = "Atmospheric",
                emoji = "⏱️",
                backgroundColor = Color(0xFFF8FAFC),
                borderColor = Color(0xFFE2E8F0),
                accentColor = Color(0xFF0284C7),
                progress = ((current.pressure - 950) / 100.0).toFloat().coerceIn(0f, 1f),
                modifier = Modifier.weight(1f)
            )

            // Sunrise & Sunset Box
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(28.dp))
                    .border(1.dp, Color(0xFFFEF08A), RoundedCornerShape(28.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEFCE8))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "🌅", fontSize = 16.sp)
                        Text(
                            text = "SUN TIMES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFCA8A04),
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Rise", fontSize = 10.sp, color = Color(0xFF854D0E))
                            Text(text = current.sunrise.ifBlank { "06:15 AM" }, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "Set", fontSize = 10.sp, color = Color(0xFF854D0E))
                            Text(text = current.sunset.ifBlank { "07:45 PM" }, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BentoSmallMetricBox(
    title: String,
    value: String,
    subtitle: String,
    emoji: String,
    backgroundColor: Color,
    borderColor: Color,
    accentColor: Color,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .border(1.dp, borderColor, RoundedCornerShape(28.dp)),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = emoji, fontSize = 16.sp)
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = Color(0xFF64748B),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Progress meter bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(borderColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = progress.coerceIn(0.05f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(accentColor)
                )
            }
        }
    }
}

@Composable
fun HourlyForecastBentoCard(
    hourly: List<HourlyForecastItem>,
    isCelsius: Boolean,
    onViewAllClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(28.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HOURLY FORECAST",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B),
                    letterSpacing = 1.sp
                )
                Text(
                    text = "24 Hours",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0284C7)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(hourly) { item ->
                    HourlyForecastPill(item = item, isCelsius = isCelsius)
                }
            }
        }
    }
}

@Composable
fun HourlyForecastPill(
    item: HourlyForecastItem,
    isCelsius: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (item.displayHour == "Now") Color(0xFFEFF6FF) else Color.Transparent)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(
            text = item.displayHour,
            fontSize = 12.sp,
            fontWeight = if (item.displayHour == "Now") FontWeight.Bold else FontWeight.Medium,
            color = if (item.displayHour == "Now") Color(0xFF0284C7) else Color(0xFF64748B)
        )

        Text(
            text = WeatherIconHelper.getConditionEmoji(item.conditionCode, item.isDay),
            fontSize = 22.sp
        )

        Text(
            text = WeatherIconHelper.formatTempRaw(item.temperature, isCelsius),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )

        if (item.rainProbability > 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "💧${item.rainProbability}%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0284C7)
                )
            }
        } else {
            Text(
                text = "${item.windSpeed.toInt()}km",
                fontSize = 10.sp,
                color = Color(0xFF94A3B8)
            )
        }
    }
}
