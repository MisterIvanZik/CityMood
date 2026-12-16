package com.esgi.citymood.ui.screens.auth

import com.esgi.citymood.MainDispatcherRule
import com.esgi.citymood.data.local.entity.UserEntity
import com.esgi.citymood.data.repository.AuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        authRepository = mock()
        viewModel = AuthViewModel(authRepository)
    }

    @Test
    fun submit_showsErrorWhenEmailIsInvalid() {
        viewModel.submit(isSignUp = false, name = "", email = "pas-un-email", password = "secret123")

        assertNotNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isAuthenticated)
    }

    @Test
    fun submit_showsErrorWhenPasswordIsTooShort() {
        viewModel.submit(isSignUp = false, name = "", email = "clara@esgi.fr", password = "123")

        assertNotNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isAuthenticated)
    }

    @Test
    fun submit_setsAuthenticatedOnLoginSuccess() = runTest {
        val user = UserEntity(id = 1L, name = "Clara", email = "clara@esgi.fr", passwordHash = "hash")
        whenever(authRepository.login("clara@esgi.fr", "secret123")).thenReturn(Result.success(user))

        viewModel.submit(isSignUp = false, name = "", email = "clara@esgi.fr", password = "secret123")

        assertTrue(viewModel.uiState.value.isAuthenticated)
    }
}
