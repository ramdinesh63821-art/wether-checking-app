package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppDatabase
import com.example.data.repository.UserRepository
import com.example.data.repository.WeatherRepository
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.*

enum class AppScreen {
    HOME, FORECAST, FAVORITES, HISTORY, PROFILE, PHP_DOCS
}

class MainActivity : ComponentActivity() {

    private val db by lazy { AppDatabase.getInstance(applicationContext) }
    private val weatherRepository by lazy { WeatherRepository(db) }
    private val userRepository by lazy { UserRepository(db) }

    private val weatherViewModel: WeatherViewModel by viewModels {
        WeatherViewModelFactory(weatherRepository)
    }

    private val historyViewModel: HistoryViewModel by viewModels {
        HistoryViewModelFactory(weatherRepository)
    }

    private val authViewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(userRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainWeatherApp(
                    weatherViewModel = weatherViewModel,
                    historyViewModel = historyViewModel,
                    authViewModel = authViewModel
                )
            }
        }
    }
}

@Composable
fun MainWeatherApp(
    weatherViewModel: WeatherViewModel,
    historyViewModel: HistoryViewModel,
    authViewModel: AuthViewModel
) {
    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F4F9))
    ) {
        // Main Screen Content
        when (currentScreen) {
            AppScreen.HOME -> HomeScreen(
                weatherViewModel = weatherViewModel,
                historyViewModel = historyViewModel,
                authViewModel = authViewModel,
                onNavigateToForecast = { currentScreen = AppScreen.FORECAST },
                onNavigateToFavorites = { currentScreen = AppScreen.FAVORITES },
                onNavigateToHistory = { currentScreen = AppScreen.HISTORY },
                onOpenProfile = { currentScreen = AppScreen.PROFILE },
                onOpenPhpDoc = { currentScreen = AppScreen.PHP_DOCS }
            )
            AppScreen.FORECAST -> ForecastScreen(
                weatherViewModel = weatherViewModel
            )
            AppScreen.FAVORITES -> FavoritesScreen(
                weatherViewModel = weatherViewModel,
                onSelectLocation = { fav ->
                    weatherViewModel.loadWeather(
                        lat = fav.latitude,
                        lon = fav.longitude,
                        name = fav.locationName,
                        country = fav.country
                    )
                    currentScreen = AppScreen.HOME
                }
            )
            AppScreen.HISTORY -> HistoryScreen(
                historyViewModel = historyViewModel,
                weatherViewModel = weatherViewModel
            )
            AppScreen.PROFILE -> ProfileScreen(
                authViewModel = authViewModel,
                onBack = { currentScreen = AppScreen.HOME }
            )
            AppScreen.PHP_DOCS -> PhpBackendDocScreen(
                onBack = { currentScreen = AppScreen.HOME }
            )
        }

        // Floating Bento Pill Navigation Bar (visible on primary tabs)
        if (currentScreen != AppScreen.PROFILE && currentScreen != AppScreen.PHP_DOCS) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 18.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .border(1.dp, Color(0xFFDEE2E6), RoundedCornerShape(32.dp)),
                    color = Color.White.copy(alpha = 0.95f),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BentoNavItem(
                            emoji = "☁️",
                            label = "HOME",
                            isSelected = currentScreen == AppScreen.HOME,
                            onClick = { currentScreen = AppScreen.HOME },
                            testTag = "nav_home"
                        )
                        BentoNavItem(
                            emoji = "📅",
                            label = "FORECAST",
                            isSelected = currentScreen == AppScreen.FORECAST,
                            onClick = { currentScreen = AppScreen.FORECAST },
                            testTag = "nav_forecast"
                        )
                        BentoNavItem(
                            emoji = "⭐",
                            label = "SAVED",
                            isSelected = currentScreen == AppScreen.FAVORITES,
                            onClick = { currentScreen = AppScreen.FAVORITES },
                            testTag = "nav_favorites"
                        )
                        BentoNavItem(
                            emoji = "📜",
                            label = "HISTORY",
                            isSelected = currentScreen == AppScreen.HISTORY,
                            onClick = { currentScreen = AppScreen.HISTORY },
                            testTag = "nav_history"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BentoNavItem(
    emoji: String,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Text(
            text = emoji,
            fontSize = if (isSelected) 20.sp else 18.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color(0xFF0284C7) else Color(0xFF94A3B8),
            letterSpacing = 0.5.sp
        )
    }
}
