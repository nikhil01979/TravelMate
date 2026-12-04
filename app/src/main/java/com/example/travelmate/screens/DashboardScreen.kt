package com.example.travelmate.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelmate.viewmodel.AuthViewModel

// Dashboard colors
private val DashNavy = Color(0xFF062B68)
private val DashOrange = Color(0xFFFF7900)
private val DashGray = Color(0xFF718096)

// Dashboard Screen
@Composable
fun DashboardScreen(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit,
    onExploreClick: () -> Unit,
    onSavedPlacesClick: () -> Unit,
    onScheduleClick: () -> Unit,
    onExpensesClick: () -> Unit
) {

    // Background container
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.White,
                        Color(0xFFF0F7FF)
                    )
                )
            )
    ) {

        // Scrollable dashboard content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {

            // Header section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Application title
                Text(
                    "TravelMate",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = DashNavy
                )

                // Logout action
                TextButton(
                    onClick = {
                        authViewModel.logout()
                        onLogout()
                    }
                ) {

                    Icon(
                        Icons.Default.Logout,
                        contentDescription = null,
                        tint = DashOrange
                    )

                    Spacer(Modifier.width(5.dp))

                    Text(
                        "Logout",
                        color = DashOrange
                    )
                }
            }

            Spacer(Modifier.height(30.dp))

            // Welcome heading
            Text(
                "Welcome to TravelMate!",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = DashNavy
            )

            Spacer(Modifier.height(8.dp))

            // Welcome description
            Text(
                "Plan your journeys and manage your travel expenses with ease.",
                fontSize = 14.sp,
                color = DashGray,
                lineHeight = 21.sp
            )

            Spacer(Modifier.height(28.dp))

            // Dashboard heading
            Text(
                "Explore Your Dashboard",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = DashNavy
            )

            Spacer(Modifier.height(16.dp))

            // Explore destinations card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                onClick = onExploreClick,
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Icon(
                        Icons.Default.FlightTakeoff,
                        contentDescription = null,
                        tint = DashOrange,
                        modifier = Modifier.size(32.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Explore Destinations",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = DashNavy
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        "Search destinations, explore Google Maps and discover interesting places.",
                        fontSize = 14.sp,
                        color = DashGray,
                        lineHeight = 20.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Explore Now →",
                        color = DashOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Saved places card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                onClick = onSavedPlacesClick,
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        tint = DashOrange,
                        modifier = Modifier.size(32.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Saved Destinations",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = DashNavy
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        "View and manage your favourite travel destinations.",
                        fontSize = 14.sp,
                        color = DashGray
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "View Saved Places →",
                        color = DashOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Travel Schedule card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                onClick = onScheduleClick,
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    // Schedule icon
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = "Travel Schedule",
                        tint = DashOrange,
                        modifier = Modifier.size(32.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    // Card title
                    Text(
                        "My Travel Schedule",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = DashNavy
                    )

                    Spacer(Modifier.height(6.dp))

                    // Card description
                    Text(
                        "Create travel plans, select travel dates and organise daily activities for your trips.",
                        fontSize = 14.sp,
                        color = DashGray,
                        lineHeight = 20.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    // Navigation label
                    Text(
                        "Manage My Schedule →",
                        color = DashOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Expense Management card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                onClick = onExpensesClick,
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    // Wallet icon
                    Icon(
                        Icons.Default.AccountBalanceWallet,
                        contentDescription = "Expense Management",
                        tint = DashNavy,
                        modifier = Modifier.size(32.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    // Card title
                    Text(
                        "Expense Management",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = DashNavy
                    )

                    Spacer(Modifier.height(6.dp))

                    // Card description
                    Text(
                        "Add and manage travel expenses, set trip budgets, track total spending and view category-wise expense summaries.",
                        fontSize = 14.sp,
                        color = DashGray,
                        lineHeight = 20.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    // Navigation label
                    Text(
                        "Manage Expenses →",
                        color = DashOrange,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

// Dashboard Screen Preview
@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "TravelMate Dashboard Preview"
)
@Composable
fun DashboardScreenPreview() {
    MaterialTheme {
        DashboardPreviewContent()
    }
}

// Preview-only dashboard content
@Composable
private fun DashboardPreviewContent() {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.White,
                        Color(0xFFF0F7FF)
                    )
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {

            // Preview header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "TravelMate",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = DashNavy
                )

                TextButton(onClick = {}) {

                    Icon(
                        Icons.Default.Logout,
                        contentDescription = null,
                        tint = DashOrange
                    )

                    Spacer(Modifier.width(5.dp))

                    Text(
                        "Logout",
                        color = DashOrange
                    )
                }
            }

            Spacer(Modifier.height(30.dp))

            Text(
                "Welcome to TravelMate!",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = DashNavy
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Plan your journeys and manage your travel expenses with ease.",
                fontSize = 14.sp,
                color = DashGray,
                lineHeight = 21.sp
            )

            Spacer(Modifier.height(28.dp))

            Text(
                "Explore Your Dashboard",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = DashNavy
            )

            Spacer(Modifier.height(16.dp))

            // Explore destinations preview card
            DashboardPreviewCard(
                icon = Icons.Default.FlightTakeoff,
                title = "Explore Destinations",
                description = "Search destinations, explore Google Maps and discover interesting places.",
                actionText = "Explore Now →"
            )

            Spacer(Modifier.height(16.dp))

            // Saved destinations preview card
            DashboardPreviewCard(
                icon = Icons.Default.Favorite,
                title = "Saved Destinations",
                description = "View and manage your favourite travel destinations.",
                actionText = "View Saved Places →"
            )

            Spacer(Modifier.height(16.dp))

            // Travel schedule preview card
            DashboardPreviewCard(
                icon = Icons.Default.CalendarMonth,
                title = "My Travel Schedule",
                description = "Create travel plans, select travel dates and organise daily activities for your trips.",
                actionText = "Manage My Schedule →"
            )

            Spacer(Modifier.height(16.dp))

            // Expense management preview card
            DashboardPreviewCard(
                icon = Icons.Default.AccountBalanceWallet,
                title = "Expense Management",
                description = "Add and manage travel expenses, set trip budgets, track total spending and view category-wise expense summaries.",
                actionText = "Manage Expenses →",
                iconColor = DashNavy
            )

            Spacer(Modifier.height(20.dp))
        }
    }
}

// Reusable preview card
@Composable
private fun DashboardPreviewCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    actionText: String,
    iconColor: Color = DashOrange
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(32.dp)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = DashNavy
            )

            Spacer(Modifier.height(6.dp))

            Text(
                description,
                fontSize = 14.sp,
                color = DashGray,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                actionText,
                color = DashOrange,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}