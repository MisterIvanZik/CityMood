package com.esgi.citymood.ui.navigation

import android.util.Log
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.esgi.citymood.data.local.CityMoodDatabase
import com.esgi.citymood.data.local.SessionManager
import com.esgi.citymood.data.repository.AuthRepository
import com.esgi.citymood.data.repository.PlaceRepository
import com.esgi.citymood.ui.components.BottomNavItem
import com.esgi.citymood.ui.components.CityMoodBottomBar
import com.esgi.citymood.ui.screens.auth.AuthScreen
import com.esgi.citymood.ui.screens.auth.AuthViewModel
import com.esgi.citymood.ui.screens.declic.DeclicScreen
import com.esgi.citymood.ui.screens.map.MapScreen
import com.esgi.citymood.ui.screens.map.MapViewModel
import com.esgi.citymood.ui.screens.notebooks.NotebooksScreen
import com.esgi.citymood.ui.screens.planner.PlannerScreen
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
    val placeRepository = remember { PlaceRepository() }

    val loggedInUserId by authRepository.loggedInUserId.collectAsStateWithLifecycle(
        initialValue = SESSION_LOADING
    )

    if (loggedInUserId == SESSION_LOADING) return

    val navController = rememberNavController()
    val startDestination = remember {
        if (loggedInUserId != null) Routes.MAP else Routes.WELCOME
    }
    Log.d("CityMoodAuth", "NavGraph démarré — startDestination=$startDestination (userId=$loggedInUserId)")

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = BottomNavItem.entries.any { it.route == currentRoute }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                CityMoodBottomBar(
                    currentRoute = currentRoute,
                    onItemSelected = { route ->
                        navController.navigate(route) {
                            popUpTo(Routes.MAP) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = if (showBottomBar) Modifier.padding(innerPadding) else Modifier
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
                        Log.d("CityMoodAuth", "Redirection vers MAP")
                        navController.navigate(Routes.MAP) {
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

            composable(Routes.MAP) {
                val scope = rememberCoroutineScope()
                var userName by remember { mutableStateOf("") }
                val mapViewModel: MapViewModel = viewModel(
                    factory = MapViewModel.provideFactory(placeRepository)
                )
                val mapUiState by mapViewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(loggedInUserId) {
                    loggedInUserId?.let { id ->
                        userName = authRepository.getUserById(id)?.name.orEmpty()
                    }
                }

                MapScreen(
                    uiState = mapUiState,
                    userName = userName,
                    onMoodSelected = mapViewModel::onMoodSelected,
                    onBudgetSelected = mapViewModel::onBudgetSelected,
                    onPlaceSelected = mapViewModel::onPlaceSelected,
                    onLocationPermissionResult = mapViewModel::onLocationPermissionResult,
                    onLocationUpdated = mapViewModel::onLocationUpdated,
                    onCameraIdle = mapViewModel::onCameraIdle,
                    onSearchInArea = mapViewModel::onSearchInArea,
                    onRetryClick = mapViewModel::retry,
                    onLogoutClick = {
                        scope.launch {
                            authRepository.logout()
                            navController.navigate(Routes.WELCOME) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(Routes.NOTEBOOKS) {
                NotebooksScreen()
            }

            composable(Routes.DECLIC) {
                DeclicScreen()
            }

            composable(Routes.PLANNER) {
                PlannerScreen()
            }
        }
    }
}
