package com.esgi.citymood.data.repository

import com.esgi.citymood.data.local.SessionManager
import com.esgi.citymood.data.local.dao.UserDao
import com.esgi.citymood.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest

class AuthRepository(
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) {

    val loggedInUserId: Flow<Long?> = sessionManager.loggedInUserId

    suspend fun signUp(name: String, email: String, password: String): Result<UserEntity> {
        val normalizedEmail = email.trim().lowercase()
        val existingUser = userDao.findByEmail(normalizedEmail)
        if (existingUser != null) {
            return Result.failure(IllegalStateException("Un compte existe déjà avec cet email."))
        }

        val newUser = UserEntity(
            name = name.trim(),
            email = normalizedEmail,
            passwordHash = hashPassword(password)
        )
        val userId = userDao.insert(newUser)
        sessionManager.saveSession(userId)

        return Result.success(newUser.copy(id = userId))
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val normalizedEmail = email.trim().lowercase()
        val user = userDao.findByEmail(normalizedEmail)
            ?: return Result.failure(IllegalArgumentException("Email ou mot de passe incorrect."))

        if (user.passwordHash != hashPassword(password)) {
            return Result.failure(IllegalArgumentException("Email ou mot de passe incorrect."))
        }

        sessionManager.saveSession(user.id)
        return Result.success(user)
    }

    suspend fun getUserById(userId: Long): UserEntity? {
        return userDao.findById(userId)
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }

    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
