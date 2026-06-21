package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Flight
import com.example.ui.viewmodel.AirlineViewModel
import com.example.ui.theme.AeroAmber
import com.example.ui.theme.CelestialSky
import com.example.ui.theme.LightSlateBg
import com.example.ui.theme.NavyPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: AirlineViewModel,
    onFlightSelected: () -> Unit,
    onNavigateToMyBookings: () -> Unit,
    onNavigateToAdmin: () -> Unit, // Option if current user is admin!
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sourceCity by viewModel.sourceCity.collectAsState()
    val destCity by viewModel.destCity.collectAsState()
    val travelDate by viewModel.travelDate.collectAsState()
    val flights by viewModel.searchResults.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    // Selector expansion flags
    var showSourceSelector by remember { mutableStateOf(false) }
    var showDestSelector by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val airportLocations = listOf(
        "Mumbai (BOM)",
        "Delhi (DEL)",
        "New York (JFK)",
        "London (LHR)",
        "Dubai (DXB)"
    )

    // Trigger initial search if values change programmatically
    LaunchedEffect(sourceCity, destCity, travelDate) {
        viewModel.performSearch()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FlightTakeoff, contentDescription = null, tint = CelestialSky)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Search Voyages", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    // Quick profile / logout options
                    if (currentUser?.isAdmin == true) {
                        IconButton(onClick = onNavigateToAdmin) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin Area", tint = AeroAmber)
                        }
                    }
                    IconButton(onClick = onNavigateToMyBookings) {
                        Icon(Icons.Default.ConfirmationNumber, contentDescription = "My Tickets", tint = Color.White)
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyPrimary)
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Searh Selector Panel
            Card(
                colors = CardDefaults.cardColors(containerColor = NavyPrimary),
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Profile greeting
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Welcome, ${currentUser?.username ?: "Explorer"}!",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        if (currentUser != null) {
                            Text(
                                text = if (currentUser?.isAdmin == true) "System Administrator" else "AeroPassenger",
                                style = MaterialTheme.typography.bodySmall,
                                color = CelestialSky,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Airport Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Source
                        SearchSelectionColumn(
                            label = "Dept. City",
                            value = sourceCity,
                            icon = Icons.Default.FlightTakeoff,
                            onClick = { showSourceSelector = true },
                            modifier = Modifier.weight(1f)
                        )

                        // Swap visual
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .clickable {
                                    val temp = sourceCity
                                    viewModel.sourceCity.value = destCity
                                    viewModel.destCity.value = temp
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.SwapCalls, contentDescription = "Swap Locations", tint = CelestialSky, modifier = Modifier.size(20.dp))
                        }

                        // Destination
                        SearchSelectionColumn(
                            label = "Dest. City",
                            value = destCity,
                            icon = Icons.Default.FlightLand,
                            onClick = { showDestSelector = true },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Travel Date Selection
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White,
                            containerColor = Color.White.copy(alpha = 0.05f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DateRange, contentDescription = null, tint = CelestialSky)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Date of Flight: $travelDate",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }
                }
            }

            // Results Section List
            Text(
                text = "Available Direct Journeys (${flights.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = NavyPrimary,
                modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 8.dp)
            )

            if (isSearching) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NavyPrimary)
                }
            } else if (flights.isEmpty()) {
                // Prettified Empty State
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Flight,
                        contentDescription = "No flights",
                        tint = NavyPrimary.copy(alpha = 0.3f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No direct voyages match.",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = NavyPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Please check date ranges or switch depots. We seed routes like Mumbai (BOM) ⇄ Delhi (DEL), New York (JFK) ⇄ London (LHR), London (LHR) ⇄ Dubai (DXB) daily.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(flights) { flight ->
                        FlightResultCard(
                            flight = flight,
                            onClick = {
                                viewModel.selectFlight(flight)
                                onFlightSelected()
                            }
                        )
                    }
                }
            }
        }

        // Dropdown Custom Selectors overlay to avoid UI clipping issues
        if (showSourceSelector) {
            SelectorOverlay(
                title = "Select Origin Airport",
                options = airportLocations,
                onSelected = {
                    viewModel.sourceCity.value = it
                    showSourceSelector = false
                },
                onDismiss = { showSourceSelector = false }
            )
        }

        if (showDestSelector) {
            SelectorOverlay(
                title = "Select Destination Airport",
                options = airportLocations,
                onSelected = {
                    viewModel.destCity.value = it
                    showDestSelector = false
                },
                onDismiss = { showDestSelector = false }
            )
        }

        if (showDatePicker) {
            // Inline simulated Date picker with easy date offsets for testing!
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            val today = sdf.format(java.util.Date())
            val tomorrow = sdf.format(java.util.Date(System.currentTimeMillis() + 86400000L))
            val nextDay = sdf.format(java.util.Date(System.currentTimeMillis() + 172800000L))
            val otherDay = sdf.format(java.util.Date(System.currentTimeMillis() + 259200000L))

            SelectorOverlay(
                title = "Select Boarding Date",
                options = listOf(today, tomorrow, nextDay, otherDay),
                onSelected = {
                    viewModel.travelDate.value = it
                    showDatePicker = false
                },
                onDismiss = { showDatePicker = false }
            )
        }
    }
}

@Composable
fun SearchSelectionColumn(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(72.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = CelestialSky)
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Text(
                    text = value.substringAfter("(").substringBefore(")"), // Show code e.g. BOM
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun FlightResultCard(
    flight: Flight,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("flight_card_${flight.flightNumber}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Airline and Flight No. Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(NavyPrimary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.FlightTakeoff, contentDescription = null, tint = NavyPrimary)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = flight.flightName,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = NavyPrimary
                        )
                        Text(
                            text = "Flight No: ${flight.flightNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }

                // Distance Badge
                Badge(
                    containerColor = CelestialSky.copy(alpha = 0.15f),
                    contentColor = NavyPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text("${flight.distance.toInt()} km", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(4.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Departs ⇄ Destinations Visuals
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = flight.source.substringBefore("(").trim(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Gray
                    )
                    Text(
                        text = flight.source.substringAfter("(").substringBefore(")"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = NavyPrimary
                    )
                    Text(
                        text = "Departure: ${flight.departureTime}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }

                // Vector route duration line
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(80.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingFlat,
                        contentDescription = "route",
                        tint = CelestialSky,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Non-Stop",
                        style = MaterialTheme.typography.bodySmall,
                        color = CelestialSky,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = flight.destination.substringBefore("(").trim(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Gray
                    )
                    Text(
                        text = flight.destination.substringAfter("(").substringBefore(")"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = NavyPrimary
                    )
                    Text(
                        text = "Route date: ${flight.departureDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color.LightGray.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))

            // Action row showing seats info & selection hint button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.EventSeat, contentDescription = null, tint = AeroAmber, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Choose Econ / Biz Seats",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NavyPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Select & Book")
                }
            }
        }
    }
}

@Composable
fun SelectorOverlay(
    title: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.heightIn(max = 300.dp)
            ) {
                items(options) { option ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelected(option) },
                        colors = CardDefaults.cardColors(containerColor = LightSlateBg),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = option,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}
