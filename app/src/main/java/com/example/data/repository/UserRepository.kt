package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest

class UserRepository(private val db: AppDatabase) {
    private val userDao = db.userDao()

    val activeUserFlow: Flow<UserEntity?> = userDao.getActiveUserFlow()

    suspend fun getActiveUser(): UserEntity? = userDao.getActiveUser()

    suspend fun register(username: String, email: String, password: String, fullName: String): Result<UserEntity> {
        return try {
            if (username.isBlank() || email.isBlank() || password.length < 4) {
                return Result.failure(Exception("Username, valid email and 4+ char password are required"))
            }

            val existingEmail = userDao.getUserByEmail(email.trim().lowercase())
            if (existingEmail != null) {
                return Result.failure(Exception("An account with this email already exists"))
            }

            val existingUser = userDao.getUserByUsername(username.trim())
            if (existingUser != null) {
                return Result.failure(Exception("This username is already taken"))
            }

            val passwordHash = hashPassword(password)
            // Log out previous session
            userDao.logoutAllUsers()

            val newUser = UserEntity(
                username = username.trim(),
                email = email.trim().lowercase(),
                passwordHash = passwordHash,
                fullName = fullName.trim().ifBlank { username.trim() },
                isLoggedIn = true
            )
            val newId = userDao.insertUser(newUser)
            Result.success(newUser.copy(id = newId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(identifier: String, password: String): Result<UserEntity> {
        return try {
            val user = userDao.getUserByEmail(identifier.trim().lowercase())
                ?: userDao.getUserByUsername(identifier.trim())
                ?: return Result.failure(Exception("No account found with this email/username"))

            val enteredHash = hashPassword(password)
            if (user.passwordHash != enteredHash) {
                return Result.failure(Exception("Incorrect password. Please try again."))
            }

            userDao.logoutAllUsers()
            userDao.setLoggedIn(user.id)
            Result.success(user.copy(isLoggedIn = true))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        userDao.logoutAllUsers()
    }

    suspend fun updateProfile(fullName: String): Result<Unit> {
        val active = userDao.getActiveUser() ?: return Result.failure(Exception("No active user"))
        userDao.updateUser(active.copy(fullName = fullName))
        return Result.success(Unit)
    }

    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(password.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }
}
