package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FlightClass
import com.example.ui.viewmodel.AirlineViewModel
import com.example.ui.theme.AeroAmber
import com.example.ui.theme.CelestialSky
import com.example.ui.theme.NavyPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    viewModel: AirlineViewModel,
    onBookingSuccess: (String) -> Unit, // passes the PNR reference code
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedFlight by viewModel.selectedFlight.collectAsState()
    val activeClassType by viewModel.selectedClassType.collectAsState()
    val activeFare by viewModel.selectedClassFare.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    // Retrieve flight classes
    var flightClasses by remember { mutableStateOf<List<FlightClass>>(emptyList()) }
    LaunchedEffect(selectedFlight) {
        selectedFlight?.let { flight ->
            // Simulating repository flow collection
            viewModel.getClassesForFlight(flight.flightNumber).collect { list ->
                flightClasses = list
                // If the currently selected class fare is 0 or unassigned, update it!
                val active = list.find { it.classType == activeClassType }
                active?.let { viewModel.selectClass(it.classType, it.fare) }
            }
        }
    }

    // Checkout field states
    var passengerName by remember { mutableStateOf(currentUser?.username ?: "") }
    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }

    var localError by remember { mutableStateOf<String?>(null) }
    var isProcessing by remember { mutableStateOf(false) }

    val fee = 18.50
    val totalAmount = activeFare + fee

    if (selectedFlight == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No voyage has been selected. Please return and search.")
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Complete Booking", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.clearActiveBooking()
                        onBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Selected Voyage Overview Card
            Card(
                colors = CardDefaults.cardColors(containerColor = NavyPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedFlight!!.flightName,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Badge(containerColor = CelestialSky, contentColor = NavyPrimary) {
                            Text(selectedFlight!!.flightNumber, fontWeight = FontWeight.Bold, modifier = Modifier.padding(4.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("ROUTE", style = MaterialTheme.typography.labelSmall, color = CelestialSky)
                            Text("${selectedFlight!!.source} to ${selectedFlight!!.destination}", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("SCHEDULE", style = MaterialTheme.typography.labelSmall, color = CelestialSky)
                            Text("${selectedFlight!!.departureDate} • ${selectedFlight!!.departureTime}", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // Seat Class Selection Header
            Text(
                text = "1. Select Ticket Tier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
            )

            // Dynamic Cabin Class Selection Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                flightClasses.forEach { fClass ->
                    val isSelected = fClass.classType == activeClassType
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.selectClass(fClass.classType, fClass.fare) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) NavyPrimary else Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (fClass.classType == "Business") Icons.Default.Stars else Icons.Default.AirlineSeatReclineNormal,
                                contentDescription = null,
                                tint = if (isSelected) CelestialSky else NavyPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                fClass.classType,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else NavyPrimary
                            )
                            Text(
                                "$${fClass.fare.toInt()}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) AeroAmber else NavyPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "${fClass.availableSeats} seats left",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected) Color.White.copy(alpha = 0.7f) else Color.Gray
                            )
                        }
                    }
                }
            }

            // Passenger Name Form Section
            Text(
                text = "2. Traveler Identification",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = passengerName,
                        onValueChange = { passengerName = it },
                        label = { Text("Passenger Full Name") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = NavyPrimary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NavyPrimary,
                            focusedLabelColor = NavyPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Secure Payments Cards Fields
            Text(
                text = "3. Enter Secure Billing Metrics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Credit card mock graphic
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        NavyPrimary,
                                        Color(0xFF0F2644),
                                        CelestialSky
                                    )
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("AEROJET CHARTER CARD", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, letterSpacing = 1.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            val displayCard = if (cardNumber.isBlank()) "•••• •••• •••• ••••" else cardNumber.chunked(4).joinToString(" ")
                            Text(
                                displayCard,
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                letterSpacing = 2.sp
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(passengerName.uppercase(java.util.Locale.US), color = Color.White, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(if (expiryDate.isBlank()) "MM/YY" else expiryDate, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = cardNumber,
                        onValueChange = { if (it.length <= 16) cardNumber = it },
                        label = { Text("Card Number (16-Digit)") },
                        leadingIcon = { Icon(Icons.Default.Payment, contentDescription = null, tint = NavyPrimary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NavyPrimary,
                            focusedLabelColor = NavyPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_number_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = expiryDate,
                            onValueChange = { if (it.length <= 5) expiryDate = it },
                            label = { Text("MM/YY") },
                            leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = NavyPrimary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NavyPrimary,
                                focusedLabelColor = NavyPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = cvv,
                            onValueChange = { if (it.length <= 4) cvv = it },
                            label = { Text("CVV") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = NavyPrimary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NavyPrimary,
                                focusedLabelColor = NavyPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Fare totals
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Base Cabin Fare:", color = Color.Gray)
                        Text("$${activeFare.toInt()}.00", color = NavyPrimary, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Airport Tax & Fuel Surcharge:", color = Color.Gray)
                        Text("$${fee}", color = NavyPrimary, fontWeight = FontWeight.Bold)
                    }
                    Divider(color = Color.LightGray.copy(alpha = 0.5f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Checkout Price:", color = NavyPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text("$${totalAmount}", color = AeroAmber, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    }
                }
            }

            // Error display line
            localError?.let { err ->
                Text(
                    text = err,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Action Checkout Button
            Button(
                onClick = {
                    localError = null
                    isProcessing = true
                    viewModel.completeBooking(
                        passengerName = passengerName,
                        cardNumber = cardNumber,
                        expiryDate = expiryDate,
                        cvv = cvv,
                        onSuccess = { pnr ->
                            isProcessing = false
                            onBookingSuccess(pnr)
                        },
                        onError = { errorString ->
                            isProcessing = false
                            localError = errorString
                        }
                    )
                },
                enabled = !isProcessing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("confirm_payment_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CelestialSky,
                    contentColor = NavyPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = NavyPrimary)
                } else {
                    Text("Securely Pay $$totalAmount", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
