package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AirlineViewModel(
    application: Application,
    private val repository: AirlineRepository
) : AndroidViewModel(application) {

    // Current Session State
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _registerError = MutableStateFlow<String?>(null)
    val registerError: StateFlow<String?> = _registerError.asStateFlow()

    // Flight Search State
    val sourceCity = MutableStateFlow("")
    val destCity = MutableStateFlow("")
    val travelDate = MutableStateFlow("")

    private val _searchResults = MutableStateFlow<List<Flight>>(emptyList())
    val searchResults: StateFlow<List<Flight>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // Booking Wizard Choices
    private val _selectedFlight = MutableStateFlow<Flight?>(null)
    val selectedFlight: StateFlow<Flight?> = _selectedFlight.asStateFlow()

    private val _selectedClassType = MutableStateFlow<String>("Economy") // or "Business"
    val selectedClassType: StateFlow<String> = _selectedClassType.asStateFlow()

    private val _selectedClassFare = MutableStateFlow<Double>(0.0)
    val selectedClassFare: StateFlow<Double> = _selectedClassFare.asStateFlow()

    // Boarding Pass / Active View PNR
    private val _selectedPnr = MutableStateFlow<String?>(null)
    val selectedPnr: StateFlow<String?> = _selectedPnr.asStateFlow()

    val activeBoardingPass: Flow<Ticket?> = _selectedPnr.flatMapLatest { pnr ->
        if (pnr != null) repository.getTicketFlow(pnr) else flowOf(null)
    }

    // Historical Bookings (Flow observed by UI)
    val myBookings: Flow<List<Ticket>> = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getTicketsForUser(user.username) else flowOf(emptyList())
    }

    // Admin Dashboard Statistics
    val adminTotalUsers = repository.usersCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val adminTotalFlights = repository.flightsCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val adminTotalBookings = repository.ticketsCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val adminTotalRevenue = repository.totalRevenue.map { it ?: 0.0 }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    val adminRecentBookings = repository.allTickets.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val adminUsersList = repository.allUsers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Pre-populate database with seed data
        viewModelScope.launch {
            repository.prepopulateDatabaseAndAirlines()
            // Set default date to today for convenience
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            travelDate.value = sdf.format(Date())
            sourceCity.value = "Mumbai (BOM)"
            destCity.value = "Delhi (DEL)"
            performSearch()
        }
    }

    // --- Authentication Actions ---
    fun loginUser(usernameInput: String, passwordInput: String, onSuccess: (User) -> Unit) {
        viewModelScope.launch {
            _loginError.value = null
            if (usernameInput.isBlank() || passwordInput.isBlank()) {
                _loginError.value = "Please fill in all fields."
                return@launch
            }
            val user = repository.getUser(usernameInput)
            if (user != null && user.password == passwordInput) {
                _currentUser.value = user
                onSuccess(user)
            } else {
                _loginError.value = "Invalid username or password."
            }
        }
    }

    fun registerUser(
        usernameInput: String,
        passwordInput: String,
        addressInput: String,
        ageInput: String,
        genderInput: String,
        mobileInput: String,
        isAdminInput: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _registerError.value = null
            if (usernameInput.isBlank() || passwordInput.isBlank() || addressInput.isBlank() ||
                ageInput.isBlank() || mobileInput.isBlank()
            ) {
                _registerError.value = "Please complete all fields."
                return@launch
            }

            val parsedAge = ageInput.toIntOrNull()
            if (parsedAge == null || parsedAge <= 0) {
                _registerError.value = "Please enter a valid age."
                return@launch
            }

            val newUser = User(
                username = usernameInput,
                password = passwordInput,
                address = addressInput,
                age = parsedAge,
                gender = genderInput,
                mobileNumber = mobileInput,
                isAdmin = isAdminInput
            )

            val success = repository.registerUser(newUser)
            if (success) {
                _currentUser.value = newUser
                onSuccess()
            } else {
                _registerError.value = "Username already exists."
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _loginError.value = null
        _registerError.value = null
    }

    // --- Search Actions ---
    fun performSearch() {
        viewModelScope.launch {
            _isSearching.value = true
            repository.searchFlights(sourceCity.value, destCity.value, travelDate.value)
                .collect { results ->
                    _searchResults.value = results
                    _isSearching.value = false
                }
        }
    }

    // --- Booking actions ---
    fun selectFlight(flight: Flight) {
        _selectedFlight.value = flight
        // Default class choice
        _selectedClassType.value = "Economy"
        viewModelScope.launch {
            repository.getClassesForFlight(flight.flightNumber).firstOrNull()?.let { classes ->
                val econ = classes.find { it.classType == "Economy" }
                _selectedClassFare.value = econ?.fare ?: 150.0
            }
        }
    }

    fun selectClass(classType: String, fare: Double) {
        _selectedClassType.value = classType
        _selectedClassFare.value = fare
    }

    fun getClassesForFlight(flightNumber: String): Flow<List<FlightClass>> {
        return repository.getClassesForFlight(flightNumber)
    }

    fun completeBooking(
        passengerName: String,
        cardNumber: String,
        expiryDate: String,
        cvv: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = _currentUser.value
        val flight = _selectedFlight.value
        if (user == null || flight == null) {
            onError("Session expired or flight selection lost")
            return
        }

        if (passengerName.isBlank() || cardNumber.isBlank() || expiryDate.isBlank() || cvv.isBlank()) {
            onError("Please fill in passenger and payment credentials.")
            return
        }

        if (cardNumber.length < 16) {
            onError("Please enter a valid 16-digit credit card number.")
            return
        }

        viewModelScope.launch {
            // Generate random unique PNR and Seat Number
            val uniqueSuffix = (1000..9999).random()
            val pnr = "PNR-$uniqueSuffix"
            val seatTypePrefix = if (_selectedClassType.value == "Business") "B" else "E"
            val seatNumber = "$seatTypePrefix-${(1..30).random()}${('A'..'F').random()}"

            val ticket = Ticket(
                pnrNumber = pnr,
                username = user.username,
                passengerName = passengerName,
                flightNumber = flight.flightNumber,
                flightName = flight.flightName,
                source = flight.source,
                destination = flight.destination,
                departureDate = flight.departureDate,
                departureTime = flight.departureTime,
                classType = _selectedClassType.value,
                seatNumber = seatNumber,
                price = _selectedClassFare.value,
                status = "Confirmed",
                bookingDate = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
            )

            val payment = Payment(
                transactionId = "TXN-${System.currentTimeMillis() % 100000000}",
                pnrNumber = pnr,
                amount = _selectedClassFare.value,
                paymentMode = "Card Ending in ${cardNumber.takeLast(4)}",
                paymentDate = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
            )

            val success = repository.bookTicket(ticket, payment)
            if (success) {
                _selectedPnr.value = pnr
                onSuccess(pnr)
            } else {
                onError("Booking failed. Flight class capacity full.")
            }
        }
    }

    fun cancelTicket(pnr: String, onCompletion: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val success = repository.cancelTicket(pnr)
            onCompletion(success)
        }
    }

    fun viewBoardingPass(pnr: String) {
        _selectedPnr.value = pnr
    }

    fun clearActiveBooking() {
        _selectedFlight.value = null
        _selectedClassType.value = "Economy"
        _selectedClassFare.value = 0.0
    }
}

class AirlineViewModelFactory(
    private val application: Application,
    private val repository: AirlineRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AirlineViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AirlineViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
