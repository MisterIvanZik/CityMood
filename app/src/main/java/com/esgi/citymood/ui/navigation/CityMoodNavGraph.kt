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
import com.esgi.citymood.data.repository.NotebookRepository
import com.esgi.citymood.data.repository.PlaceRepository
import com.esgi.citymood.data.repository.PlannerRepository
import com.esgi.citymood.model.Place
import com.esgi.citymood.ui.components.BottomNavItem
import com.esgi.citymood.ui.components.CityMoodBottomBar
import com.esgi.citymood.ui.screens.auth.AuthScreen
import com.esgi.citymood.ui.screens.auth.AuthViewModel
import com.esgi.citymood.ui.screens.declic.DeclicScreen
import com.esgi.citymood.ui.screens.declic.DeclicViewModel
import com.esgi.citymood.ui.screens.detail.PlaceDetailScreen
import com.esgi.citymood.ui.screens.detail.PlaceDetailViewModel
import com.esgi.citymood.ui.screens.map.MapScreen
import com.esgi.citymood.ui.screens.map.MapViewModel
import com.esgi.citymood.ui.screens.notebooks.NotebooksScreen
import com.esgi.citymood.ui.screens.notebooks.NotebooksViewModel
import com.esgi.citymood.ui.screens.planner.PlannerScreen
import com.esgi.citymood.ui.screens.planner.PlannerViewModel
import com.esgi.citymood.ui.screens.welcome.WelcomeScreen
import kotlinx.coroutines.launch

private const val SESSION_LOADING = -1L

@Composable
fun CityMoodNavGraph() {
    val context = LocalContext.current.applicationContext
    val database = remember { CityMoodDatabase.getInstance(context) }
    val authRepository = remember {
        AuthRepository(
            userDao = database.userDao(),
            sessionManager = SessionManager(context)
        )
    }
    val placeRepository = remember { PlaceRepository() }
    val notebookRepository = remember {
        NotebookRepository(
            notebookDao = database.notebookDao(),
            savedPlaceDao = database.savedPlaceDao()
        )
    }
    val plannerRepository = remember {
        PlannerRepository(eveningPlanDao = database.eveningPlanDao())
    }
    var selectedDetailPlace by remember { mutableStateOf<Place?>(null) }

    val loggedInUserId by authRepository.loggedInUserId.collectAsStateWithLifecycle(
        initialValue = SESSION_LOADING
    )
    var isSessionChecked by remember { mutableStateOf(false) }

    LaunchedEffect(loggedInUserId) {
        if (loggedInUserId == SESSION_LOADING) return@LaunchedEffect
        val id = loggedInUserId
        if (id != null && authRepository.getUserById(id) == null) {
            Log.w("CityMoodAuth", "Session obsolète (userId=$id absent de Room) — réinitialisation")
            authRepository.logout()
        } else {
            isSessionChecked = true
        }
    }

    if (!isSessionChecked) return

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
                    onPlaceDetailClick = { place ->
                        selectedDetailPlace = place
                        navController.navigate(Routes.PLACE_DETAIL)
                    },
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
                val userId = loggedInUserId
                if (userId != null && userId != SESSION_LOADING) {
                    val notebooksViewModel: NotebooksViewModel = viewModel(
                        key = "notebooks_$userId",
                        factory = NotebooksViewModel.provideFactory(
                            userId = userId,
                            notebookRepository = notebookRepository
                        )
                    )
                    val notebooksUiState by notebooksViewModel.uiState.collectAsStateWithLifecycle()

                    NotebooksScreen(
                        uiState = notebooksUiState,
                        onSelectNotebook = notebooksViewModel::selectNotebook,
                        onCreateNotebook = notebooksViewModel::createNotebook,
                        onDeleteNotebook = notebooksViewModel::deleteNotebook,
                        onPlaceClick = { place ->
                            selectedDetailPlace = place
                            navController.navigate(Routes.PLACE_DETAIL)
                        },
                        onRemovePlace = notebooksViewModel::removePlace
                    )
                }
            }

            composable(Routes.DECLIC) {
                val declicViewModel: DeclicViewModel = viewModel(
                    factory = DeclicViewModel.provideFactory(placeRepository)
                )
                val declicUiState by declicViewModel.uiState.collectAsStateWithLifecycle()

                DeclicScreen(
                    uiState = declicUiState,
                    onMoodSelected = declicViewModel::selectMood,
                    onBudgetSelected = declicViewModel::selectBudget,
                    onLocationUpdated = declicViewModel::updateLocation,
                    onLaunchClick = declicViewModel::launchDeclic,
                    onPlaceDetailClick = { place ->
                        selectedDetailPlace = place
                        navController.navigate(Routes.PLACE_DETAIL)
                    }
                )
            }

            composable(Routes.PLANNER) {
                val userId = loggedInUserId
                if (userId != null && userId != SESSION_LOADING) {
                    val plannerViewModel: PlannerViewModel = viewModel(
                        key = "planner_$userId",
                        factory = PlannerViewModel.provideFactory(
                            userId = userId,
                            notebookRepository = notebookRepository,
                            plannerRepository = plannerRepository
                        )
                    )
                    val plannerUiState by plannerViewModel.uiState.collectAsStateWithLifecycle()

                    PlannerScreen(
                        uiState = plannerUiState,
                        onSelectStep1 = plannerViewModel::selectStep1,
                        onSelectStep2 = plannerViewModel::selectStep2,
                        onSavePlan = plannerViewModel::savePlan,
                        onDeletePlan = plannerViewModel::deletePlan
                    )
                }
            }

            composable(Routes.PLACE_DETAIL) {
                val place = selectedDetailPlace
                val userId = loggedInUserId
                if (place != null && userId != null && userId != SESSION_LOADING) {
                    val detailViewModel: PlaceDetailViewModel = viewModel(
                        key = "detail_${userId}_${place.id}",
                        factory = PlaceDetailViewModel.provideFactory(
                            userId = userId,
                            place = place,
                            notebookRepository = notebookRepository
                        )
                    )
                    val detailUiState by detailViewModel.uiState.collectAsStateWithLifecycle()

                    PlaceDetailScreen(
                        place = place,
                        uiState = detailUiState,
                        onBackClick = { navController.popBackStack() },
                        onToggleNotebook = detailViewModel::toggleNotebook,
                        onCreateNotebook = detailViewModel::createNotebookAndSave
                    )
                }
            }
        }
    }
}
