package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhpBackendDocScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("MySQL Schema", "PHP REST API", "XAMPP Setup")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Full-Stack PHP & MySQL Architecture",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF0F172A))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF0F4F9))
            )
        },
        containerColor = Color(0xFFF0F4F9),
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // Tab Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFE2E8F0))
                    .padding(4.dp)
            ) {
                tabs.forEachIndexed { index, tabName ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selectedTab == index) Color.White else Color.Transparent)
                            .clickable { selectedTab = index }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tabName,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTab == index) Color(0xFF0284C7) else Color(0xFF64748B)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 30.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        item {
                            CodeDisplayCard(
                                title = "database/weather_tracking.sql",
                                subtitle = "Complete MySQL relational schema with indexes & constraints",
                                code = """
-- ========================================================
-- Database: weather_tracking
-- Created for Real-Time Weather Tracking Web Application
-- ========================================================

CREATE DATABASE IF NOT EXISTS weather_tracking CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE weather_tracking;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) DEFAULT '',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Favorite Locations Table
CREATE TABLE IF NOT EXISTS favorite_locations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    location_name VARCHAR(100) NOT NULL,
    country VARCHAR(100) DEFAULT '',
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    last_temp DECIMAL(5, 2) DEFAULT 0.0,
    last_condition VARCHAR(100) DEFAULT '',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_fav (user_id, location_name)
) ENGINE=InnoDB;

-- 3. Weather Reports & History Table
CREATE TABLE IF NOT EXISTS weather_reports (
    id INT AUTO_INCREMENT PRIMARY KEY,
    location_name VARCHAR(100) NOT NULL,
    country VARCHAR(100) DEFAULT '',
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    temperature DECIMAL(5, 2) NOT NULL,
    feels_like DECIMAL(5, 2) NOT NULL,
    weather_condition VARCHAR(100) NOT NULL,
    weather_code INT DEFAULT 0,
    humidity INT NOT NULL,
    pressure DECIMAL(6, 2) NOT NULL,
    wind_speed DECIMAL(5, 2) NOT NULL,
    uv_index DECIMAL(4, 2) DEFAULT 0.0,
    rainfall DECIMAL(5, 2) DEFAULT 0.0,
    recorded_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_location (location_name),
    INDEX idx_date (recorded_date)
) ENGINE=InnoDB;
                                """.trimIndent()
                            )
                        }
                    }
                    1 -> {
                        val phpCode = """
<?php
// backend/config/database.php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization");
header("Content-Type: application/json; charset=UTF-8");

class Database {
    private ${'$'}host = "localhost";
    private ${'$'}db_name = "weather_tracking";
    private ${'$'}username = "root";
    private ${'$'}password = "";
    public ${'$'}conn;

    public function getConnection() {
        ${'$'}this->conn = null;
        try {
            ${'$'}this->conn = new PDO(
                "mysql:host=" . ${'$'}this->host . ";dbname=" . ${'$'}this->db_name,
                ${'$'}this->username,
                ${'$'}this->password
            );
            ${'$'}this->conn->exec("set names utf8mb4");
            ${'$'}this->conn->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
        } catch(PDOException ${'$'}exception) {
            echo json_encode(["status" => "error", "message" => "DB Error: " . ${'$'}exception->getMessage()]);
            exit;
        }
        return ${'$'}this->conn;
    }
}
?>

<?php
// backend/api/weather.php
require_once "../config/database.php";

${'$'}lat = isset(${'$'}_GET['lat']) ? floatval(${'$'}_GET['lat']) : 40.7128;
${'$'}lon = isset(${'$'}_GET['lon']) ? floatval(${'$'}_GET['lon']) : -74.0060;

${'$'}apiUrl = "https://api.open-meteo.com/v1/forecast?latitude=" . ${'$'}lat . "&longitude=" . ${'$'}lon . "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,surface_pressure,wind_speed_10m,wind_direction_10m,uv_index,visibility&hourly=temperature_2m,relative_humidity_2m,weather_code,precipitation_probability,wind_speed_10m&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,wind_speed_10m_max,uv_index_max,sunrise,sunset&timezone=auto";

${'$'}ch = curl_init();
curl_setopt(${'$'}ch, CURLOPT_URL, ${'$'}apiUrl);
curl_setopt(${'$'}ch, CURLOPT_RETURNTRANSFER, true);
curl_setopt(${'$'}ch, CURLOPT_TIMEOUT, 10);
${'$'}response = curl_exec(${'$'}ch);
curl_close(${'$'}ch);

echo ${'$'}response;
?>
                        """.trimIndent()

                        item {
                            CodeDisplayCard(
                                title = "backend/config/database.php & api/weather.php",
                                subtitle = "PDO MySQL Connection & Weather REST API",
                                code = phpCode
                            )
                        }
                    }
                    2 -> {
                        item {
                            CodeDisplayCard(
                                title = "XAMPP Setup & API Configuration Guide",
                                subtitle = "Step-by-step instructions to run locally in XAMPP",
                                code = """
1. INSTALL & START XAMPP:
   - Download and install XAMPP (Apache + MySQL + PHP 8.x).
   - Open XAMPP Control Panel.
   - Click 'Start' on Apache and 'Start' on MySQL.

2. CREATE DATABASE:
   - Navigate to http://localhost/phpmyadmin/ in your browser.
   - Click 'Databases' tab -> Create database named 'weather_tracking'.
   - Click 'Import' tab -> Select 'weather_tracking.sql' -> Click 'Go'.

3. DEPLOY BACKEND FILES:
   - Copy the 'backend' folder to your XAMPP htdocs directory:
     C:/xampp/htdocs/weather-tracking/backend/

4. CONFIGURE WEATHER API:
   - The weather service uses the high-precision Open-Meteo REST API (https://open-meteo.com) which requires no private keys for non-commercial educational use and provides global coverage.

5. TEST REST ENDPOINTS:
   - http://localhost/weather-tracking/backend/api/weather.php?lat=40.7128&lon=-74.0060
   - http://localhost/weather-tracking/backend/api/history.php
                                """.trimIndent()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeDisplayCard(
    title: String,
    subtitle: String,
    code: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(22.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0F172A))
                    .padding(12.dp)
            ) {
                Text(
                    text = code,
                    color = Color(0xFF7DD3FC),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                )
            }
        }
    }
}
