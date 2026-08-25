package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyForecastItem
import com.example.ui.components.WeatherIconHelper
import com.example.ui.viewmodel.WeatherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForecastScreen(
    weatherViewModel: WeatherViewModel,
    modifier: Modifier = Modifier
) {
    val dashboardState by weatherViewModel.dashboardState.collectAsState()
    val isCelsius by weatherViewModel.isCelsius.collectAsState()
    var expandedDayDate by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "7-Day Forecast",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        dashboardState.current?.let {
                            Text(
                                text = "${it.locationName}, ${it.country}",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF0F4F9)
                )
            )
        },
        containerColor = Color(0xFFF0F4F9),
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        if (dashboardState.daily.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF0284C7))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 90.dp)
            ) {
                // Overview Banner
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFD3E3FD))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Weekly Outlook",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E3A8A)
                                )
                                Text(
                                    text = "Tap any day to expand atmospheric details",
                                    fontSize = 12.sp,
                                    color = Color(0xFF3B82F6)
                                )
                            }
                            Text(text = "📅", fontSize = 28.sp)
                        }
                    }
                }

                items(dashboardState.daily) { dayItem ->
                    val isExpanded = expandedDayDate == dayItem.date
                    DailyForecastBentoCard(
                        dayItem = dayItem,
                        isCelsius = isCelsius,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            expandedDayDate = if (isExpanded) null else dayItem.date
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DailyForecastBentoCard(
    dayItem: DailyForecastItem,
    isCelsius: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(
                1.dp,
                if (dayItem.displayDay == "Today") Color(0xFF93C5FD) else Color(0xFFE2E8F0),
                RoundedCornerShape(24.dp)
            )
            .clickable { onToggleExpand() },
        colors = CardDefaults.cardColors(
            containerColor = if (dayItem.displayDay == "Today") Color(0xFFF0F7FF) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Day & Date
                Column(modifier = Modifier.width(100.dp)) {
                    Text(
                        text = dayItem.displayDay,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (dayItem.displayDay == "Today") Color(0xFF0284C7) else Color(0xFF0F172A)
                    )
                    Text(
                        text = dayItem.date,
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }

                // Emoji & Condition
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = WeatherIconHelper.getConditionEmoji(dayItem.conditionCode),
                        fontSize = 22.sp
                    )
                    Text(
                        text = dayItem.condition,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF475569)
                    )
                }

                // Rain Prob & Temps
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${WeatherIconHelper.formatTempRaw(dayItem.tempMax, isCelsius)} / ${WeatherIconHelper.formatTempRaw(dayItem.tempMin, isCelsius)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    if (dayItem.rainProbability > 0) {
                        Text(
                            text = "💧 ${dayItem.rainProbability}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0284C7)
                        )
                    }
                }
            }

            // Expanded Detail Pane
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                ) {
                    HorizontalDivider(color = Color(0xFFE2E8F0))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        DetailChip(title = "Max Wind", value = WeatherIconHelper.formatWindSpeed(dayItem.windSpeed), emoji = "💨")
                        DetailChip(title = "UV Index", value = "%.1f".format(dayItem.uvIndexMax), emoji = "☀️")
                        DetailChip(title = "Sunrise", value = dayItem.sunrise.ifBlank { "06:15" }, emoji = "🌅")
                        DetailChip(title = "Sunset", value = dayItem.sunset.ifBlank { "19:45" }, emoji = "🌇")
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailChip(title: String, value: String, emoji: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = emoji, fontSize = 14.sp)
        Text(text = title, fontSize = 10.sp, color = Color(0xFF64748B))
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
    }
}
