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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelmate.data.model.Trip
import com.example.travelmate.viewmodel.AuthViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Theme Colors
private val DashNavy = Color(0xFF173B67)
private val DashOrange = Color(0xFFFF8A32)
private val DashBackground = Color(0xFFF6F8FC)
private val DashGray = Color(0xFF718096)
private val DashDark = Color(0xFF26364A)
private val DashBorder = Color(0xFFE8EDF4)
private val DashLightBlue = Color(0xFFEAF1FA)
private val DashLightOrange = Color(0xFFFFF2E8)

// Date formatter
private val dashboardDateFormatter =
    DateTimeFormatter.ofPattern("yyyy-MM-dd")

// Trip date checks
private fun isUpcomingTrip(trip: Trip): Boolean {
    return try {
        val endDate = LocalDate.parse(
            trip.endDate,
            dashboardDateFormatter
        )

        !endDate.isBefore(LocalDate.now())
    } catch (e: Exception) {
        false
    }
}

// Dashboard screen
@Composable
fun DashboardScreen(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit,
    onExploreClick: () -> Unit,
    onSavedPlacesClick: () -> Unit,
    onScheduleClick: () -> Unit,
    onExpensesClick: () -> Unit,
    upcomingTrips: List<Trip> = emptyList()
) {

    // Filter upcoming trips
    val filteredUpcomingTrips = upcomingTrips
        .filter { isUpcomingTrip(it) }
        .sortedBy { it.startDate }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DashBackground)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {

            Spacer(Modifier.height(18.dp))

            // Header section
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DashNavy,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.FlightTakeoff,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(11.dp))

                    Column {
                        Text(
                            "TravelMate",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = DashNavy
                        )

                        Text(
                            "YOUR TRAVEL COMPANION",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = DashGray,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Logout action
                OutlinedButton(
                    onClick = {
                        authViewModel.logout()
                        onLogout()
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(
                        horizontal = 12.dp,
                        vertical = 7.dp
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = DashNavy
                    )
                ) {

                    Icon(
                        Icons.Default.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        "Logout",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(30.dp))

            // Welcome message
            Text(
                "Welcome to TravelMate!",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = DashNavy
            )

            Spacer(Modifier.height(7.dp))

            Text(
                "Everything you need to plan, organize and enjoy your journeys.",
                fontSize = 14.sp,
                color = DashGray,
                lineHeight = 21.sp
            )

            Spacer(Modifier.height(26.dp))

            // Upcoming trips
            SectionHeader(
                title = "Upcoming Trips",
                subtitle = "Your next adventures"
            )

            Spacer(Modifier.height(13.dp))

            if (filteredUpcomingTrips.isEmpty()) {

                // Empty trip state
                EmptyTripsCard(
                    onScheduleClick = onScheduleClick
                )

            } else {

                // Display trip cards
                filteredUpcomingTrips.forEach { trip ->

                    UpcomingTripCard(
                        trip = trip,
                        onClick = onScheduleClick
                    )

                    Spacer(Modifier.height(12.dp))
                }
            }

            Spacer(Modifier.height(27.dp))

            // Dashboard features
            SectionHeader(
                title = "Explore Your Dashboard",
                subtitle = "Manage your travel activities"
            )

            Spacer(Modifier.height(15.dp))

            // Explore destinations
            DashboardFeatureCard(
                icon = Icons.Default.Explore,
                title = "Explore Destinations",
                description = "Discover interesting places, explore destinations and navigate using Google Maps.",
                actionText = "Explore Now",
                iconBackground = DashLightBlue,
                iconTint = DashNavy,
                onClick = onExploreClick
            )

            Spacer(Modifier.height(13.dp))

            // Saved destinations
            DashboardFeatureCard(
                icon = Icons.Default.Favorite,
                title = "Saved Destinations",
                description = "View and manage your favourite travel destinations in one place.",
                actionText = "View Saved Places",
                iconBackground = DashLightOrange,
                iconTint = DashOrange,
                onClick = onSavedPlacesClick
            )

            Spacer(Modifier.height(13.dp))

            // Travel schedule
            DashboardFeatureCard(
                icon = Icons.Default.CalendarMonth,
                title = "My Travel Schedule",
                description = "Create trip plans, select travel dates and organize your daily activities.",
                actionText = "Manage My Schedule",
                iconBackground = DashLightBlue,
                iconTint = DashNavy,
                onClick = onScheduleClick
            )

            Spacer(Modifier.height(13.dp))

            // Expense management
            DashboardFeatureCard(
                icon = Icons.Default.AccountBalanceWallet,
                title = "Expense Management",
                description = "Track travel expenses, manage budgets and monitor your trip spending.",
                actionText = "Manage Expenses",
                iconBackground = DashLightOrange,
                iconTint = DashOrange,
                onClick = onExpensesClick
            )

            Spacer(Modifier.height(25.dp))

        }
    }
}

// Section heading
@Composable
private fun SectionHeader(
    title: String,
    subtitle: String
) {

    Column {

        Text(
            title,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = DashNavy
        )

        Spacer(Modifier.height(3.dp))

        Text(
            subtitle,
            fontSize = 12.sp,
            color = DashGray
        )
    }
}

// Empty trips card
@Composable
private fun EmptyTripsCard(
    onScheduleClick: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            DashBorder
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Calendar icon
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DashLightBlue,
                modifier = Modifier.size(54.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = DashNavy,
                        modifier = Modifier.size(27.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "No Upcoming Trips",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DashNavy
            )

            Spacer(Modifier.height(5.dp))

            Text(
                "Your planned trips will appear here. Start organizing your next adventure!",
                fontSize = 13.sp,
                color = DashGray,
                lineHeight = 19.sp
            )

            Spacer(Modifier.height(12.dp))

            // Create trip action
            Button(
                onClick = onScheduleClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DashNavy
                )
            ) {
                Text(
                    "Create a Trip",
                    fontSize = 13.sp
                )

                Spacer(Modifier.width(5.dp))

                Icon(
                    Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// Upcoming trip card
@Composable
private fun UpcomingTripCard(
    trip: Trip,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            DashBorder
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(17.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Trip icon
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = DashLightOrange,
                    modifier = Modifier.size(43.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.FlightTakeoff,
                            contentDescription = null,
                            tint = DashOrange,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        trip.tripName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DashNavy
                    )

                    Spacer(Modifier.height(3.dp))

                    Text(
                        trip.destination,
                        fontSize = 12.sp,
                        color = DashGray
                    )
                }

                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = DashGray
                )
            }

            Spacer(Modifier.height(15.dp))

            HorizontalDivider(
                color = DashBorder
            )

            Spacer(Modifier.height(12.dp))

            // Trip date details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                TripDateItem(
                    label = "START DATE",
                    date = trip.startDate
                )

                TripDateItem(
                    label = "END DATE",
                    date = trip.endDate
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "View Travel Schedule",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = DashOrange
            )
        }
    }
}

// Trip date item
@Composable
private fun TripDateItem(
    label: String,
    date: String
) {

    Column {

        Text(
            label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = DashGray,
            letterSpacing = 0.6.sp
        )

        Spacer(Modifier.height(4.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                Icons.Default.CalendarToday,
                contentDescription = null,
                tint = DashNavy,
                modifier = Modifier.size(13.dp)
            )

            Spacer(Modifier.width(5.dp))

            Text(
                date,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = DashDark
            )
        }
    }
}

// Feature information card
@Composable
private fun DashboardFeatureCard(
    icon: ImageVector,
    title: String,
    description: String,
    actionText: String,
    iconBackground: Color,
    iconTint: Color,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            DashBorder
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Feature icon
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = iconBackground,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Text(
                    title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DashNavy,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = DashGray,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                description,
                fontSize = 13.sp,
                color = DashGray,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                actionText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = DashOrange
            )
        }
    }
}

// Dashboard preview
@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "TravelMate Professional Dashboard"
)
@Composable
fun DashboardScreenPreview() {

    MaterialTheme {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DashBackground)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {

            Spacer(Modifier.height(18.dp))

            // Preview header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DashNavy,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.FlightTakeoff,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(Modifier.width(11.dp))

                    Column {
                        Text(
                            "TravelMate",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = DashNavy
                        )

                        Text(
                            "YOUR TRAVEL COMPANION",
                            fontSize = 9.sp,
                            color = DashGray,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Logout button
                OutlinedButton(
                    onClick = {},
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        Icons.Default.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(Modifier.width(5.dp))

                    Text("Logout", fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(30.dp))

            // Welcome message
            Text(
                "Welcome to TravelMate!",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = DashNavy
            )

            Spacer(Modifier.height(7.dp))

            Text(
                "Everything you need to plan, organize and enjoy your journeys.",
                fontSize = 14.sp,
                color = DashGray,
                lineHeight = 21.sp
            )

            Spacer(Modifier.height(26.dp))

            SectionHeader(
                title = "Upcoming Trips",
                subtitle = "Your next adventures"
            )

            Spacer(Modifier.height(13.dp))

            // Sample preview trip
            UpcomingTripCard(
                trip = Trip(
                    tripName = "London Vacation",
                    destination = "London, United Kingdom",
                    startDate = "2026-12-20",
                    endDate = "2026-12-25",
                    userId = "preview"
                ),
                onClick = {}
            )

            Spacer(Modifier.height(27.dp))

            SectionHeader(
                title = "Explore Your Dashboard",
                subtitle = "Manage your travel activities"
            )

            Spacer(Modifier.height(15.dp))

            // Explore destinations
            DashboardFeatureCard(
                icon = Icons.Default.Explore,
                title = "Explore Destinations",
                description = "Discover interesting places, explore destinations and navigate using Google Maps.",
                actionText = "Explore Now",
                iconBackground = DashLightBlue,
                iconTint = DashNavy,
                onClick = {}
            )

            Spacer(Modifier.height(13.dp))

            // Saved destinations
            DashboardFeatureCard(
                icon = Icons.Default.Favorite,
                title = "Saved Destinations",
                description = "View and manage your favourite travel destinations in one place.",
                actionText = "View Saved Places",
                iconBackground = DashLightOrange,
                iconTint = DashOrange,
                onClick = {}
            )

            Spacer(Modifier.height(13.dp))

            // Travel schedule
            DashboardFeatureCard(
                icon = Icons.Default.CalendarMonth,
                title = "My Travel Schedule",
                description = "Create trip plans, select travel dates and organize your daily activities.",
                actionText = "Manage My Schedule",
                iconBackground = DashLightBlue,
                iconTint = DashNavy,
                onClick = {}
            )

            Spacer(Modifier.height(13.dp))

            // Expense management
            DashboardFeatureCard(
                icon = Icons.Default.AccountBalanceWallet,
                title = "Expense Management",
                description = "Track travel expenses, manage budgets and monitor your trip spending.",
                actionText = "Manage Expenses",
                iconBackground = DashLightOrange,
                iconTint = DashOrange,
                onClick = {}
            )

            Spacer(Modifier.height(25.dp))
        }
    }
}