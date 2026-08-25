package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entity.FavoriteLocationEntity
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.WeatherReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE isLoggedIn = 1 LIMIT 1")
    fun getActiveUserFlow(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE isLoggedIn = 1 LIMIT 1")
    suspend fun getActiveUser(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET isLoggedIn = 0")
    suspend fun logoutAllUsers()

    @Query("UPDATE users SET isLoggedIn = 1 WHERE id = :userId")
    suspend fun setLoggedIn(userId: Long)
}

@Dao
interface FavoriteLocationDao {
    @Query("SELECT * FROM favorite_locations ORDER BY addedAt DESC")
    fun getAllFavorites(): Flow<List<FavoriteLocationEntity>>

    @Query("SELECT * FROM favorite_locations WHERE locationName = :name LIMIT 1")
    suspend fun getFavoriteByName(name: String): FavoriteLocationEntity?

    @Query("SELECT COUNT(*) FROM favorite_locations WHERE locationName = :name")
    fun isFavoriteFlow(name: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteLocationEntity): Long

    @Query("DELETE FROM favorite_locations WHERE locationName = :name")
    suspend fun deleteFavoriteByName(name: String)

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteLocationEntity)
}

@Dao
interface WeatherReportDao {
    @Query("SELECT * FROM weather_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<WeatherReportEntity>>

    @Query("SELECT * FROM weather_reports WHERE locationName LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchReportsByLocation(query: String): Flow<List<WeatherReportEntity>>

    @Query("SELECT * FROM weather_reports WHERE recordedDate = :date ORDER BY timestamp DESC")
    fun filterReportsByDate(date: String): Flow<List<WeatherReportEntity>>

    @Query("SELECT * FROM weather_reports WHERE locationName = :name ORDER BY timestamp DESC LIMIT 30")
    fun getReportsForLocation(name: String): Flow<List<WeatherReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: WeatherReportEntity): Long

    @Query("DELETE FROM weather_reports WHERE id = :id")
    suspend fun deleteReportById(id: Long)

    @Query("DELETE FROM weather_reports")
    suspend fun clearAllReports()
}
