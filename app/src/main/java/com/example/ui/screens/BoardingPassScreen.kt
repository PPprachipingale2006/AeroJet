package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Ticket
import com.example.ui.viewmodel.AirlineViewModel
import com.example.ui.theme.AeroAmber
import com.example.ui.theme.CelestialSky
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.NavyPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoardingPassScreen(
    viewModel: AirlineViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ticket by viewModel.activeBoardingPass.collectAsState(initial = null)
    var isCancelling by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("E-Boarding Pass", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (ticket == null) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = NavyPrimary)
                }
            } else {
                val activeTicket = ticket!!

                // Main Boarding Pass Ticket Container
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("boarding_pass_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Ticket Header: AeroJet & Status
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NavyPrimary)
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.FlightTakeoff, contentDescription = null, tint = CelestialSky, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("AEROJET CHARTER", color = Color.White, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                            }

                            // Dynamic Booking Status pill
                            val statusColor = if (activeTicket.status == "Confirmed") Color(0xFF2E7D32) else CoralAccent
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(statusColor.copy(alpha = 0.2f))
                                    .border(1.dp, statusColor, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = activeTicket.status,
                                    color = statusColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Ticket Content: Primary Destination and Flight Details
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            // Departure ⇄ Destination Large Text
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(activeTicket.source.substringBefore(" ("), fontSize = 14.sp, color = Color.Gray)
                                    Text(
                                        text = activeTicket.source.substringAfter("(").substringBefore(")"),
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Black,
                                        color = NavyPrimary
                                    )
                                }

                                Icon(
                                    imageVector = Icons.Default.AirplanemodeActive,
                                    contentDescription = null,
                                    tint = CelestialSky,
                                    modifier = Modifier.size(32.dp)
                                )

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(activeTicket.destination.substringBefore(" ("), fontSize = 14.sp, color = Color.Gray)
                                    Text(
                                        text = activeTicket.destination.substringAfter("(").substringBefore(")"),
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Black,
                                        color = NavyPrimary
                                    )
                                }
                            }

                            // Ticket Segment separator + notched holes to look like a real boarding ticket
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
                                    drawLine(
                                        color = Color.LightGray,
                                        start = Offset(0f, 0f),
                                        end = Offset(size.width, 0f),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f),
                                        strokeWidth = 2.dp.toPx()
                                    )
                                }
                            }

                            // Key details grid: Flight times, Passenger, Gate
                            Row(modifier = Modifier.fillMaxWidth()) {
                                BookingInfoCol(
                                    label = "PASSENGER",
                                    value = activeTicket.passengerName,
                                    modifier = Modifier.weight(1.2f)
                                )
                                BookingInfoCol(
                                    label = "SEAT CLASS",
                                    value = activeTicket.classType,
                                    modifier = Modifier.weight(0.8f)
                                )
                            }

                            Row(modifier = Modifier.fillMaxWidth()) {
                                BookingInfoCol(
                                    label = "FLIGHT NAME",
                                    value = activeTicket.flightName,
                                    modifier = Modifier.weight(1.2f)
                                )
                                BookingInfoCol(
                                    label = "CABIN SEAT",
                                    value = activeTicket.seatNumber,
                                    valueColor = AeroAmber,
                                    modifier = Modifier.weight(0.8f)
                                )
                            }

                            Row(modifier = Modifier.fillMaxWidth()) {
                                BookingInfoCol(
                                    label = "DATE OF FLIGHT",
                                    value = activeTicket.departureDate,
                                    modifier = Modifier.weight(1.2f)
                                )
                                BookingInfoCol(
                                    label = "DEP: TIME",
                                    value = activeTicket.departureTime,
                                    modifier = Modifier.weight(0.8f)
                                )
                            }

                            Row(modifier = Modifier.fillMaxWidth()) {
                                BookingInfoCol(
                                    label = "DEPARTURE GATE",
                                    value = "GATE 12A", // Default Gate number
                                    modifier = Modifier.weight(1.2f)
                                )
                                BookingInfoCol(
                                    label = "PNR REFERENCE",
                                    value = activeTicket.pnrNumber,
                                    valueColor = CelestialSky,
                                    modifier = Modifier.weight(0.8f)
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Canvas Boarding pass barcode QR code Simulation (Visual Highlight)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "SCAN FOR MOBILE SECURITY GATE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                Box(
                                    modifier = Modifier
                                        .size(160.dp)
                                        .border(2.dp, NavyPrimary, RoundedCornerShape(8.dp))
                                        .background(Color.White)
                                        .padding(12.dp)
                                ) {
                                    // Simulated high-fidelity QR Code drawn directly via Canvas Grid Loops!
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val gridCount = 21 // standard QR version 1 size
                                        val cellWidth = size.width / gridCount
                                        val cellHeight = size.height / gridCount

                                        // Seed-based procedural QR drawer to look remarkably realistic
                                        val r = java.util.Random(activeTicket.pnrNumber.hashCode().toLong())

                                        for (x in 0 until gridCount) {
                                            for (y in 0 until gridCount) {
                                                // 1. Draw standard Finder Patterns at corners (must look like real QR!)
                                                val isFinder = (x in 0..6 && y in 0..6) ||
                                                               (x in (gridCount - 7) until gridCount && y in 0..6) ||
                                                               (x in 0..6 && y in (gridCount - 7) until gridCount)

                                                if (isFinder) {
                                                    // Finder pattern: thick borders with a spacer
                                                    val isBorder = x == 0 || x == 6 || y == 0 || y == 6 ||
                                                                   x == (gridCount - 1) || x == (gridCount - 7) ||
                                                                   (y == 0 && x >= gridCount - 7) || (y == 6 && x >= gridCount - 7) ||
                                                                   (x == 0 && y >= gridCount - 7) || (x == 6 && y >= gridCount - 7) ||
                                                                   (y == gridCount - 1 && x <= 6) || (y == gridCount - 7 && x <= 6)

                                                    val isCenter = (x in 2..4 && y in 2..4) ||
                                                                   (x in (gridCount - 5)..(gridCount - 3) && y in 2..4) ||
                                                                   (x in 2..4 && y in (gridCount - 5)..(gridCount - 3))

                                                    if (isBorder || isCenter) {
                                                        drawRect(
                                                            color = Color.Black,
                                                            topLeft = Offset(x * cellWidth, y * cellHeight),
                                                            size = Size(cellWidth + 0.5f, cellHeight + 0.5f)
                                                        )
                                                    }
                                                } else {
                                                    // 2. Draw pseudorandom data cells for the body
                                                    if (r.nextBoolean()) {
                                                        drawRect(
                                                            color = Color.Black,
                                                            topLeft = Offset(x * cellWidth, y * cellHeight),
                                                            size = Size(cellWidth + 0.5f, cellHeight + 0.5f)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "FLIGHT FARE AUDITED: $${activeTicket.price}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Actions: Print/Close or Cancellation Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NavyPrimary)
                    ) {
                        Text("Search Flights", fontWeight = FontWeight.Bold)
                    }

                    // Display Cancel action only if boarding pass status is active/Confirmed!
                    if (activeTicket.status == "Confirmed") {
                        Button(
                            onClick = {
                                isCancelling = true
                                viewModel.cancelTicket(activeTicket.pnrNumber) { success ->
                                    isCancelling = false
                                }
                            },
                            enabled = !isCancelling,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("cancel_booking_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CoralAccent, contentColor = Color.White)
                        ) {
                            if (isCancelling) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                            } else {
                                Text("Cancel Flight", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookingInfoCol(
    label: String,
    value: String,
    valueColor: Color = NavyPrimary,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = 4.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            letterSpacing = 0.5.sp
        )
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            maxLines = 1
        )
    }
}
