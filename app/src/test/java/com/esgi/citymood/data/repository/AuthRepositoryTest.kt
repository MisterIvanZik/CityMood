package com.esgi.citymood.data.repository

import com.esgi.citymood.data.local.SessionManager
import com.esgi.citymood.data.local.dao.UserDao
import com.esgi.citymood.data.local.entity.UserEntity
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class AuthRepositoryTest {

    private lateinit var userDao: UserDao
    private lateinit var sessionManager: SessionManager
    private lateinit var repository: AuthRepository

    @Before
    fun setUp() {
        userDao = mock()
        sessionManager = mock()
        repository = AuthRepository(userDao, sessionManager)
    }

    @Test
    fun signUp_savesHashedPasswordAndSession() = runTest {
        whenever(userDao.findByEmail("clara@esgi.fr")).thenReturn(null)
        whenever(userDao.insert(any())).thenReturn(1L)

        val result = repository.signUp("Clara", "Clara@ESGI.fr", "secret123")

        assertTrue(result.isSuccess)
        val userCaptor = argumentCaptor<UserEntity>()
        verify(userDao).insert(userCaptor.capture())
        assertEquals("clara@esgi.fr", userCaptor.firstValue.email)
        assertNotEquals("secret123", userCaptor.firstValue.passwordHash)
        verify(sessionManager).saveSession(1L)
    }

    @Test
    fun signUp_failsWhenEmailAlreadyExists() = runTest {
        val existing = UserEntity(id = 1L, name = "Clara", email = "clara@esgi.fr", passwordHash = "hash")
        whenever(userDao.findByEmail("clara@esgi.fr")).thenReturn(existing)

        val result = repository.signUp("Clara", "clara@esgi.fr", "secret123")

        assertTrue(result.isFailure)
    }

    @Test
    fun login_failsWhenPasswordIsWrong() = runTest {
        val user = UserEntity(id = 1L, name = "Clara", email = "clara@esgi.fr", passwordHash = "mauvais_hash")
        whenever(userDao.findByEmail("clara@esgi.fr")).thenReturn(user)

        val result = repository.login("clara@esgi.fr", "secret123")

        assertTrue(result.isFailure)
    }

    @Test
    fun logout_clearsSession() = runTest {
        repository.logout()

        verify(sessionManager).clearSession()
    }
}
