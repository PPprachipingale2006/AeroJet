package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CelestialSky
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.LightSlateBg
import com.example.ui.theme.AeroAmber

@Composable
fun LandingScreen(
    onNavigateToAuth: () -> Unit,
    onNavigateToSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    var animateIn by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        animateIn = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        LightSlateBg,
                        LightSlateBg,
                        Color(0xFFF3F4F9),
                        Color(0xFFE3E5F0)
                    )
                )
            )
    ) {
        // Aesthetic Vector Elements in the background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Abstract light trail / flight corridor
            val path = Path().apply {
                moveTo(0f, height * 0.4f)
                quadraticTo(width * 0.4f, height * 0.42f, width * 0.7f, height * 0.25f)
                quadraticTo(width * 0.85f, height * 0.15f, width, height * 0.1f)
            }
            drawPath(
                path = path,
                color = CelestialSky.copy(alpha = 0.18f),
                style = Stroke(width = 4.dp.toPx())
            )

            // Dynamic grid lines resembling radar coordinates
            drawCircle(
                color = CelestialSky.copy(alpha = 0.06f),
                radius = width * 0.5f,
                center = Offset(width * 0.9f, height * 0.15f),
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = CelestialSky.copy(alpha = 0.04f),
                radius = width * 0.75f,
                center = Offset(width * 0.9f, height * 0.15f),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.FlightTakeoff,
                    contentDescription = "AeroJet Logo",
                    tint = NavyPrimary,
                    modifier = Modifier
                        .size(72.dp)
                        .padding(bottom = 12.dp)
                )

                Text(
                    text = "AEROJET",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.sp
                    ),
                    color = NavyPrimary
                )

                Text(
                    text = "Aviation Beyond Borders",
                    style = MaterialTheme.typography.titleMedium,
                    color = CelestialSky,
                    fontWeight = FontWeight.Medium
                )
            }

            // Hero Call to Action
            AnimatedVisibility(
                visible = animateIn,
                enter = fadeIn() + scaleIn()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 32.dp)
                ) {
                    Text(
                        text = "Fly Anywhere,\nAnytime.",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Bold,
                            lineHeight = 44.sp
                        ),
                        color = NavyPrimary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Book luxury seat classes, access real-time flight metrics, and download smart boarding passes instantly.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF334155),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Stats Cards Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    imageVector = Icons.Default.AirplanemodeActive,
                    stat = "100+",
                    label = "Daily Flights",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    imageVector = Icons.Default.Map,
                    stat = "50+",
                    label = "Global Cities",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    imageVector = Icons.Default.CheckCircle,
                    stat = "99.9%",
                    label = "On-time Rate",
                    modifier = Modifier.weight(1f)
                )
            }

            // Bottom Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNavigateToSearch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("explore_flights_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Explore Flights",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, tint = Color.White)
                    }
                }

                OutlinedButton(
                    onClick = onNavigateToAuth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("landing_signin_button"),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = NavyPrimary
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, NavyPrimary.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Sign In / Register",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    stat: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = imageVector,
                contentDescription = null,
                tint = AeroAmber,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stat,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = NavyPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center
            )
        }
    }
}
