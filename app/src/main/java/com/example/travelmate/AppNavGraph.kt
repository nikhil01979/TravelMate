package com.example.travelmate

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.compose.material3.Scaffold
import com.example.travelmate.components.TravelMateBottomBar
import com.example.travelmate.screens.*
import com.example.travelmate.viewmodel.AuthViewModel
import com.example.travelmate.viewmodel.ExploreViewModel
import com.example.travelmate.viewmodel.ScheduleViewModel

// Navigation routes
object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DASHBOARD = "dashboard"
    const val EXPLORE = "explore"
    const val SAVED_PLACES = "saved_places"
    const val SCHEDULE = "schedule"
    const val EXPENSES = "expenses"
}

// Main navigation
@Composable
fun AppNavGraph(
    authViewModel: AuthViewModel
) {

    // Navigation controller
    val navController = rememberNavController()

    // Auth state
    val authState by authViewModel.authState.collectAsState()

    // Shared ViewModels
    val exploreViewModel: ExploreViewModel = viewModel()
    val scheduleViewModel: ScheduleViewModel = viewModel()

    // Schedule state
    val scheduleState by scheduleViewModel.state.collectAsState()

    // Load user trips
    LaunchedEffect(authState.isAuthenticated) {
        if (authState.isAuthenticated) {
            scheduleViewModel.loadTrips()
        }
    }

    // Current destination
    val navBackStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute = navBackStackEntry?.destination?.route

    // Main app screens
    val mainScreens = listOf(
        Routes.DASHBOARD,
        Routes.EXPLORE,
        Routes.SAVED_PLACES,
        Routes.SCHEDULE,
        Routes.EXPENSES
    )

    Scaffold(
        bottomBar = {
            // Show bottom bar
            if (currentRoute in mainScreens) {
                TravelMateBottomBar(
                    navController = navController
                )
            }
        }
    ) { innerPadding ->

        // Navigation host
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(innerPadding)
        ) {

            // Splash screen
            composable(Routes.SPLASH) {
                SplashScreen {
                    if (authState.isAuthenticated) {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.SPLASH) {
                                inclusive = true
                            }
                        }
                    } else {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.SPLASH) {
                                inclusive = true
                            }
                        }
                    }
                }
            }

            // Login screen
            composable(Routes.LOGIN) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.LOGIN) {
                                inclusive = true
                            }
                        }
                    },
                    onRegisterClick = {
                        navController.navigate(Routes.REGISTER)
                    }
                )
            }

            // Signup screen
            composable(Routes.REGISTER) {
                SignupScreen(
                    authViewModel = authViewModel,
                    onRegistrationSuccess = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.REGISTER) {
                                inclusive = true
                            }
                        }
                    },
                    onLoginClick = {
                        navController.popBackStack()
                    }
                )
            }

            // Dashboard screen
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    authViewModel = authViewModel,
                    onLogout = {
                        // Return to login
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.DASHBOARD) {
                                inclusive = true
                            }
                        }
                    },
                    onExploreClick = {
                        navController.navigate(Routes.EXPLORE)
                    },
                    onSavedPlacesClick = {
                        navController.navigate(Routes.SAVED_PLACES)
                    },
                    onScheduleClick = {
                        navController.navigate(Routes.SCHEDULE)
                    },
                    onExpensesClick = {
                        navController.navigate(Routes.EXPENSES)
                    },
                    upcomingTrips = scheduleState.trips
                )
            }

            // Explore screen
            composable(Routes.EXPLORE) {
                ExploreScreen(
                    exploreViewModel = exploreViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onSavedPlacesClick = {
                        navController.navigate(Routes.SAVED_PLACES)
                    }
                )
            }

            // Saved places
            composable(Routes.SAVED_PLACES) {
                SavedPlacesScreen(
                    exploreViewModel = exploreViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onPlaceSelected = {

                        // Open explore screen
                        navController.navigate(Routes.EXPLORE) {
                            popUpTo(Routes.SAVED_PLACES) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            // Schedule screen
            composable(Routes.SCHEDULE) {
                ScheduleScreen(
                    scheduleViewModel = scheduleViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            // Expense screen
            composable(Routes.EXPENSES) {
                ExpenseScreen(
                    trips = scheduleState.trips,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}