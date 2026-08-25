package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.WeatherReportEntity

enum class ChartMetricType {
    TEMPERATURE, HUMIDITY, RAINFALL
}

@Composable
fun WeatherHistoryChartCard(
    reports: List<WeatherReportEntity>,
    isCelsius: Boolean,
    modifier: Modifier = Modifier
) {
    var selectedMetric by remember { mutableStateOf(ChartMetricType.TEMPERATURE) }

    val validReports = remember(reports) {
        reports.take(12).reversed()
    }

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
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HISTORICAL TRENDS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B),
                    letterSpacing = 1.sp
                )

                // Metric Switcher Pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(3.dp)
                ) {
                    ChartMetricPill(
                        label = "Temp",
                        isSelected = selectedMetric == ChartMetricType.TEMPERATURE,
                        onClick = { selectedMetric = ChartMetricType.TEMPERATURE }
                    )
                    ChartMetricPill(
                        label = "Humidity",
                        isSelected = selectedMetric == ChartMetricType.HUMIDITY,
                        onClick = { selectedMetric = ChartMetricType.HUMIDITY }
                    )
                    ChartMetricPill(
                        label = "Rain",
                        isSelected = selectedMetric == ChartMetricType.RAINFALL,
                        onClick = { selectedMetric = ChartMetricType.RAINFALL }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (validReports.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No historical logs yet. Search or refresh weather to record data points.",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            } else {
                val dataPoints = remember(validReports, selectedMetric, isCelsius) {
                    validReports.map { report ->
                        when (selectedMetric) {
                            ChartMetricType.TEMPERATURE -> {
                                if (isCelsius) report.temperature.toFloat()
                                else ((report.temperature * 9.0 / 5.0) + 32.0).toFloat()
                            }
                            ChartMetricType.HUMIDITY -> report.humidity.toFloat()
                            ChartMetricType.RAINFALL -> report.rainfall.toFloat()
                        }
                    }
                }

                val labels = remember(validReports) {
                    validReports.map { report ->
                        report.locationName.take(4)
                    }
                }

                val chartColor = when (selectedMetric) {
                    ChartMetricType.TEMPERATURE -> Color(0xFFEA580C)
                    ChartMetricType.HUMIDITY -> Color(0xFF9333EA)
                    ChartMetricType.RAINFALL -> Color(0xFF0284C7)
                }

                // Custom Line Chart
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    if (dataPoints.isEmpty()) return@Canvas

                    val maxVal = (dataPoints.maxOrNull() ?: 100f).coerceAtLeast(10f)
                    val minVal = (dataPoints.minOrNull() ?: 0f).coerceAtMost(0f)
                    val range = if (maxVal - minVal == 0f) 1f else (maxVal - minVal)

                    val width = size.width
                    val height = size.height
                    val paddingBottom = 24.dp.toPx()
                    val chartHeight = height - paddingBottom

                    val stepX = if (dataPoints.size > 1) width / (dataPoints.size - 1) else width / 2

                    val points = dataPoints.mapIndexed { index, value ->
                        val x = index * stepX
                        val normalized = (value - minVal) / range
                        val y = chartHeight - (normalized * (chartHeight - 30.dp.toPx())) - 15.dp.toPx()
                        Offset(x, y)
                    }

                    // Draw gradient fill area
                    val path = Path().apply {
                        if (points.isNotEmpty()) {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                            lineTo(points.last().x, chartHeight)
                            lineTo(points.first().x, chartHeight)
                            close()
                        }
                    }

                    drawPath(
                        path = path,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                chartColor.copy(alpha = 0.25f),
                                chartColor.copy(alpha = 0.0f)
                            ),
                            startY = 0f,
                            endY = chartHeight
                        )
                    )

                    // Draw connection line
                    val linePath = Path().apply {
                        if (points.isNotEmpty()) {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                        }
                    }

                    drawPath(
                        path = linePath,
                        color = chartColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // Draw data point circles
                    points.forEach { point ->
                        drawCircle(
                            color = Color.White,
                            radius = 5.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = chartColor,
                            radius = 3.dp.toPx(),
                            center = point
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Bottom Labels Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    labels.forEach { label ->
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChartMetricPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) Color.White else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color(0xFF0F172A) else Color(0xFF64748B)
        )
    }
}
