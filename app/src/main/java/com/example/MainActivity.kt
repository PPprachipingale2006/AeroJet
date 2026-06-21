package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.data.AirlineRepository
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AirlineViewModel
import com.example.ui.viewmodel.AirlineViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize SQLite Relational Database via Room
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = AirlineRepository(database.dao())

        // Initialize core State ViewModel
        val viewModel = ViewModelProvider(
            this,
            AirlineViewModelFactory(application, repository)
        )[AirlineViewModel::class.java]

        setContent {
            MyApplicationTheme {
                AirlineAppNavigation(viewModel)
            }
        }
    }
}

@Composable
fun AirlineAppNavigation(viewModel: AirlineViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "landing",
        modifier = Modifier.fillMaxSize()
    ) {
        composable("landing") {
            LandingScreen(
                onNavigateToAuth = { navController.navigate("auth") },
                onNavigateToSearch = { navController.navigate("search") }
            )
        }

        composable("auth") {
            AuthScreen(
                viewModel = viewModel,
                onAuthSuccess = { isAdmin ->
                    if (isAdmin) {
                        navController.navigate("admin_dashboard") {
                            popUpTo("landing") { inclusive = false }
                        }
                    } else {
                        navController.navigate("search") {
                            popUpTo("landing") { inclusive = false }
                        }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("search") {
            SearchScreen(
                viewModel = viewModel,
                onFlightSelected = { navController.navigate("booking") },
                onNavigateToMyBookings = { navController.navigate("my_bookings") },
                onNavigateToAdmin = { navController.navigate("admin_dashboard") },
                onLogout = {
                    viewModel.logout()
                    navController.navigate("landing") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable("booking") {
            BookingScreen(
                viewModel = viewModel,
                onBookingSuccess = { pnr ->
                    navController.navigate("boarding_pass") {
                        popUpTo("search") { inclusive = false }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("boarding_pass") {
            BoardingPassScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable("my_bookings") {
            MyBookingsScreen(
                viewModel = viewModel,
                onViewTicket = { navController.navigate("boarding_pass") },
                onNavigateToSearch = { navController.navigate("search") },
                onBack = { navController.popBackStack() }
            )
        }

        composable("admin_dashboard") {
            AdminDashboardScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
