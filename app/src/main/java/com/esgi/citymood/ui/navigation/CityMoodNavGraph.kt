package com.esgi.citymood.ui.navigation

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.esgi.citymood.data.local.CityMoodDatabase
import com.esgi.citymood.data.local.SessionManager
import com.esgi.citymood.data.repository.AuthRepository
import com.esgi.citymood.ui.screens.auth.AuthScreen
import com.esgi.citymood.ui.screens.auth.AuthViewModel
import com.esgi.citymood.ui.screens.welcome.WelcomeScreen
import kotlinx.coroutines.launch

private const val SESSION_LOADING = -1L

@Composable
fun CityMoodNavGraph() {
    val context = LocalContext.current.applicationContext
    val authRepository = remember {
        AuthRepository(
            userDao = CityMoodDatabase.getInstance(context).userDao(),
            sessionManager = SessionManager(context)
        )
    }

    val loggedInUserId by authRepository.loggedInUserId.collectAsStateWithLifecycle(
        initialValue = SESSION_LOADING
    )

    if (loggedInUserId == SESSION_LOADING) return

    val navController = rememberNavController()
    val startDestination = remember {
        if (loggedInUserId != null) Routes.HOME else Routes.WELCOME
    }
    Log.d("CityMoodAuth", "NavGraph démarré — startDestination=$startDestination (userId=$loggedInUserId)")

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onAuthClick = { navController.navigate(Routes.AUTH) }
            )
        }

        composable(Routes.AUTH) {
            val viewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.provideFactory(authRepository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.isAuthenticated) {
                if (uiState.isAuthenticated) {
                    Log.d("CityMoodAuth", "Redirection vers HOME")
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                }
            }

            AuthScreen(
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onClearError = viewModel::clearError,
                onSubmit = viewModel::submit
            )
        }

        composable(Routes.HOME) {
            val scope = rememberCoroutineScope()
            var userName by remember { mutableStateOf("") }

            LaunchedEffect(loggedInUserId) {
                loggedInUserId?.let { id ->
                    userName = authRepository.getUserById(id)?.name.orEmpty()
                }
            }

            HomePlaceholderScreen(
                userName = userName,
                onLogoutClick = {
                    scope.launch {
                        authRepository.logout()
                        navController.navigate(Routes.WELCOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun HomePlaceholderScreen(
    userName: String,
    onLogoutClick: () -> Unit
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Bienvenue $userName !",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tu es bien connecté(e) ;)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedButton(onClick = onLogoutClick) {
                Text("Se déconnecter")
            }
        }
    }
}
