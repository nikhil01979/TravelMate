package com.example.travelmate.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.travelmate.Routes

// Theme colors
private val Navy = Color(0xFF062B68)
private val Orange = Color(0xFFFF7900)

// Bottom navigation
@Composable
fun TravelMateBottomBar(
    navController: NavController
) {
    // Current destination
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Navigation items
    val navigationItems = listOf(
        Triple(Routes.DASHBOARD, "Home", Icons.Default.Home),
        Triple(Routes.EXPLORE, "Explore", Icons.Default.Explore),
        Triple(Routes.SAVED_PLACES, "Saved", Icons.Default.Favorite),
        Triple(Routes.SCHEDULE, "Schedule", Icons.Default.CalendarMonth),
        Triple(Routes.EXPENSES, "Expenses", Icons.Default.AccountBalanceWallet)
    )

    NavigationBar(
        containerColor = Color.White,
        contentColor = Navy
    ) {
        // Display items
        navigationItems.forEach { (route, label, icon) ->

            NavigationBarItem(
                selected = currentRoute == route,

                // Handle navigation
                onClick = {
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo(
                                navController.graph.findStartDestination().id
                            ) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },

                // Item icon
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label
                    )
                },

                // Item label
                label = {
                    Text(text = label)
                },

                // Item colors
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Orange,
                    selectedTextColor = Navy,
                    indicatorColor = Color(0xFFFFE8D5),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}