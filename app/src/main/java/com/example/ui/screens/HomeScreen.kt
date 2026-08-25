package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.FavoriteLocationEntity
import com.example.data.model.GeocodingLocationItem
import com.example.ui.components.BentoMetricsGrid
import com.example.ui.components.HeroWeatherBentoCard
import com.example.ui.components.HourlyForecastBentoCard
import com.example.ui.components.WeatherHistoryChartCard
import com.example.ui.components.WeatherIconHelper
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.HistoryViewModel
import com.example.ui.viewmodel.WeatherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    weatherViewModel: WeatherViewModel,
    historyViewModel: HistoryViewModel,
    authViewModel: AuthViewModel,
    onNavigateToForecast: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenPhpDoc: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dashboardState by weatherViewModel.dashboardState.collectAsState()
    val searchResults by weatherViewModel.searchResults.collectAsState()
    val isSearching by weatherViewModel.isSearching.collectAsState()
    val isCelsius by weatherViewModel.isCelsius.collectAsState()
    val favorites by weatherViewModel.favoriteLocations.collectAsState()
    val historyReports by historyViewModel.reports.collectAsState()
    val activeUser by authViewModel.activeUser.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showCoordDialog by remember { mutableStateOf(false) }
    var latInput by remember { mutableStateOf("") }
    var lonInput by remember { mutableStateOf("") }
    var coordError by remember { mutableStateOf<String?>(null) }

    // GPS location permission launcher
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            weatherViewModel.detectDeviceLocation(context) {}
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF0F4F9)),
        containerColor = Color(0xFFF0F4F9)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp)
        ) {
            // 1. Top Header: Search Bar + GPS Location + Unit Switch + Profile Avatar
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Rounded pill Search Bar
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .border(1.dp, Color(0xFFDEE2E6), RoundedCornerShape(26.dp)),
                            color = Color.White,
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search icon",
                                    tint = Color(0xFF64748B),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                androidx.compose.foundation.text.BasicTextField(
                                    value = searchQuery,
                                    onValueChange = {
                                        searchQuery = it
                                        weatherViewModel.searchLocations(it)
                                    },
                                    singleLine = true,
                                    textStyle = androidx.compose.ui.text.TextStyle(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF1E293B)
                                    ),
                                    decorationBox = { innerTextField ->
                                        if (searchQuery.isEmpty()) {
                                            Text(
                                                text = "Search city or country...",
                                                fontSize = 14.sp,
                                                color = Color(0xFF94A3B8)
                                            )
                                        }
                                        innerTextField()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("search_input_field")
                                )

                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            searchQuery = ""
                                            weatherViewModel.clearSearch()
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear search",
                                            tint = Color(0xFF94A3B8),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // GPS button
                        IconButton(
                            onClick = {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.dp, Color(0xFFDEE2E6), CircleShape)
                                .testTag("gps_location_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "Use GPS Location",
                                tint = Color(0xFF0284C7),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Custom Lat/Lon Dialog Trigger
                        IconButton(
                            onClick = { showCoordDialog = true },
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.dp, Color(0xFFDEE2E6), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = "Search by coordinates",
                                tint = Color(0xFF0D9488),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // °C / °F Unit Toggle Button
                        Surface(
                            modifier = Modifier
                                .height(50.dp)
                                .clip(RoundedCornerShape(25.dp))
                                .border(1.dp, Color(0xFFDEE2E6), RoundedCornerShape(25.dp))
                                .clickable { weatherViewModel.toggleUnit() }
                                .testTag("unit_toggle_button"),
                            color = Color.White
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = if (isCelsius) "°C" else "°F",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF0284C7)
                                )
                            }
                        }

                        // User Profile & Documentation
                        IconButton(
                            onClick = onOpenProfile,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(if (activeUser != null) Color(0xFFD3E3FD) else Color.White)
                                .border(1.dp, Color(0xFFDEE2E6), CircleShape)
                                .testTag("profile_button")
                        ) {
                            Icon(
                                imageVector = if (activeUser != null) Icons.Default.AccountCircle else Icons.Outlined.Person,
                                contentDescription = "User Profile",
                                tint = if (activeUser != null) Color(0xFF1D4ED8) else Color(0xFF64748B),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Autocomplete Search Results Dropdown
                    AnimatedVisibility(
                        visible = searchResults.isNotEmpty() || isSearching,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(20.dp)),
                            color = Color.White,
                            shadowElevation = 4.dp
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                if (isSearching) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                            color = Color(0xFF0284C7)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "Searching worldwide...", fontSize = 13.sp, color = Color(0xFF64748B))
                                    }
                                }

                                searchResults.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                searchQuery = ""
                                                weatherViewModel.clearSearch()
                                                weatherViewModel.loadWeather(
                                                    lat = item.latitude,
                                                    lon = item.longitude,
                                                    name = item.name,
                                                    country = listOfNotNull(item.admin1, item.country).joinToString(", ")
                                                )
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = item.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = Color(0xFF0F172A)
                                            )
                                            Text(
                                                text = listOfNotNull(item.admin1, item.country).joinToString(", "),
                                                fontSize = 12.sp,
                                                color = Color(0xFF64748B)
                                            )
                                        }
                                        Text(
                                            text = "%.2f, %.2f".format(item.latitude, item.longitude),
                                            fontSize = 11.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Favorite Location Quick Chips
            if (favorites.isNotEmpty()) {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(favorites) { fav ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
                                    .clickable {
                                        weatherViewModel.loadWeather(
                                            lat = fav.latitude,
                                            lon = fav.longitude,
                                            name = fav.locationName,
                                            country = fav.country
                                        )
                                    },
                                color = Color.White
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(text = "⭐", fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = fav.locationName,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF1E293B)
                                    )
                                    if (fav.lastTemp != 0.0) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = WeatherIconHelper.formatTemp(fav.lastTemp, isCelsius),
                                            fontSize = 11.sp,
                                            color = Color(0xFF0284C7),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Error Banner if any
            if (dashboardState.errorMessage != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Error",
                                tint = Color(0xFFD32F2F)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Unable to load weather",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFFD32F2F)
                                )
                                Text(
                                    text = dashboardState.errorMessage ?: "",
                                    fontSize = 12.sp,
                                    color = Color(0xFF5A1A1A)
                                )
                            }
                            Button(
                                onClick = { weatherViewModel.refreshCurrentWeather() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(text = "Retry", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // 4. Loading indicator or Hero Weather Bento Card
            item {
                if (dashboardState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .background(Color(0xFFD3E3FD)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color(0xFF1D4ED8))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Fetching real-time atmospheric data...",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1E293B)
                            )
                        }
                    }
                } else if (dashboardState.current != null) {
                    HeroWeatherBentoCard(
                        current = dashboardState.current!!,
                        dailyList = dashboardState.daily,
                        isCelsius = isCelsius,
                        isFavorite = dashboardState.isFavorite,
                        onFavoriteToggle = { weatherViewModel.toggleCurrentFavorite() },
                        onRefresh = { weatherViewModel.refreshCurrentWeather() }
                    )
                }
            }

            // 5. Bento Metrics Grid (Humidity, Wind, UV, Visibility, Pressure, Sun)
            if (dashboardState.current != null) {
                item {
                    BentoMetricsGrid(current = dashboardState.current!!)
                }
            }

            // 6. 24-Hour Hourly Forecast Bento Card
            if (dashboardState.hourly.isNotEmpty()) {
                item {
                    HourlyForecastBentoCard(
                        hourly = dashboardState.hourly,
                        isCelsius = isCelsius,
                        onViewAllClick = onNavigateToForecast
                    )
                }
            }

            // 7. Mini 7-Day Forecast Teaser Card
            if (dashboardState.daily.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(28.dp))
                            .clickable { onNavigateToForecast() },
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
                                    text = "7-DAY EXTENDED FORECAST",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF64748B),
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "View All →",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0284C7)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Show first 3 days as summary preview
                            dashboardState.daily.take(3).forEach { dayItem ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = dayItem.displayDay,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF1E293B),
                                        modifier = Modifier.width(85.dp)
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = WeatherIconHelper.getConditionEmoji(dayItem.conditionCode),
                                            fontSize = 18.sp
                                        )
                                        Text(
                                            text = dayItem.condition,
                                            fontSize = 12.sp,
                                            color = Color(0xFF64748B),
                                            modifier = Modifier.width(100.dp)
                                        )
                                    }

                                    Text(
                                        text = "${WeatherIconHelper.formatTempRaw(dayItem.tempMax, isCelsius)} / ${WeatherIconHelper.formatTempRaw(dayItem.tempMin, isCelsius)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF0F172A)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 8. Historical Weather Trend Chart (Bento Card)
            item {
                WeatherHistoryChartCard(
                    reports = historyReports,
                    isCelsius = isCelsius
                )
            }

            // 9. Full-Stack PHP & MySQL Architecture Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(24.dp))
                        .clickable { onOpenPhpDoc() },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Text(text = "🐘", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "PHP REST API & MySQL Backend",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E40AF)
                                )
                                Text(
                                    text = "View complete .sql schema & REST endpoints",
                                    fontSize = 11.sp,
                                    color = Color(0xFF3B82F6)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.Code,
                            contentDescription = "View code",
                            tint = Color(0xFF1E40AF)
                        )
                    }
                }
            }
        }
    }

    // Latitude & Longitude Input Dialog
    if (showCoordDialog) {
        AlertDialog(
            onDismissRequest = { showCoordDialog = false },
            title = { Text(text = "Search by Coordinates", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter precise decimal latitude and longitude (e.g. 51.5074, -0.1278 for London).",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                    OutlinedTextField(
                        value = latInput,
                        onValueChange = { latInput = it },
                        label = { Text("Latitude (-90 to 90)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = lonInput,
                        onValueChange = { lonInput = it },
                        label = { Text("Longitude (-180 to 180)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (coordError != null) {
                        Text(text = coordError!!, color = Color.Red, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        weatherViewModel.searchByCoordinates(
                            latStr = latInput,
                            lonStr = lonInput,
                            onSuccess = {
                                showCoordDialog = false
                                coordError = null
                                latInput = ""
                                lonInput = ""
                            },
                            onError = { coordError = it }
                        )
                    }
                ) {
                    Text("Search")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCoordDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
