package com.esgi.citymood.ui.screens.auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.esgi.citymood.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "CityMoodAuth"

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isAuthenticated: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun submit(isSignUp: Boolean, name: String, email: String, password: String) {
        val mode = if (isSignUp) "INSCRIPTION" else "CONNEXION"
        Log.d(TAG, "Bouton cliqué ($mode) — email='$email'")

        val validationError = validateInputs(isSignUp, name, email, password)
        if (validationError != null) {
            Log.w(TAG, "Validation refusée : $validationError")
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = runCatching {
                if (isSignUp) {
                    authRepository.signUp(name, email, password).getOrThrow()
                } else {
                    authRepository.login(email, password).getOrThrow()
                }
            }

            result.fold(
                onSuccess = { user ->
                    Log.d(TAG, "$mode réussie : userId=${user.id}, name=${user.name}")
                    _uiState.update { it.copy(isLoading = false, isAuthenticated = true) }
                },
                onFailure = { error ->
                    Log.e(TAG, "Échec $mode : ${error.message}", error)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Une erreur est survenue."
                        )
                    }
                }
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun validateInputs(
        isSignUp: Boolean,
        name: String,
        email: String,
        password: String
    ): String? {
        if (isSignUp && name.isBlank()) {
            return "Merci de renseigner ton prénom."
        }
        if (email.isBlank() || !email.contains("@")) {
            return "Merci de renseigner une adresse email valide."
        }
        if (password.length < 6) {
            return "Le mot de passe doit contenir au moins 6 caractères."
        }
        return null
    }

    companion object {
        fun provideFactory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(authRepository) as T
                }
            }
    }
}
