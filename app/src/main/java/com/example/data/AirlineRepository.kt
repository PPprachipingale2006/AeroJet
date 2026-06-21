package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class AirlineRepository(private val dao: AirlineReservationDao) {

    // Exposure of counts and statistics for Dashboard
    val usersCount: Flow<Int> = dao.getUsersCount()
    val flightsCount: Flow<Int> = dao.getFlightsCount()
    val ticketsCount: Flow<Int> = dao.getTicketsCount()
    val totalRevenue: Flow<Double?> = dao.getTotalRevenueFlow()
    val allTickets: Flow<List<Ticket>> = dao.getAllTickets()
    val allUsers: Flow<List<User>> = dao.getAllUsers()

    suspend fun getUser(username: String): User? = withContext(Dispatchers.IO) {
        dao.getUser(username)
    }

    suspend fun registerUser(user: User): Boolean = withContext(Dispatchers.IO) {
        val existing = dao.getUser(user.username)
        if (existing == null) {
            dao.insertUser(user)
            true
        } else {
            false
        }
    }

    fun searchFlights(source: String, destination: String, date: String): Flow<List<Flight>> {
        return dao.searchFlights(source, destination, date)
    }

    fun getClassesForFlight(flightNumber: String): Flow<List<FlightClass>> {
        return dao.getClassesForFlight(flightNumber)
    }

    fun getFlightFlow(flightNumber: String): Flow<Flight?> {
        return dao.getFlightFlow(flightNumber)
    }

    fun getTicketFlow(pnr: String): Flow<Ticket?> {
        return dao.getTicketFlow(pnr)
    }

    fun getTicketsForUser(username: String): Flow<List<Ticket>> {
        return dao.getTicketsForUser(username)
    }

    suspend fun getFlightSync(flightNumber: String): Flight? = withContext(Dispatchers.IO) {
        dao.getFlightSync(flightNumber)
    }

    suspend fun bookTicket(ticket: Ticket, payment: Payment): Boolean = withContext(Dispatchers.IO) {
        // Find flight class and decrement available seats
        val flightClass = dao.getFlightClassSync(ticket.flightNumber, ticket.classType)
        if (flightClass != null && flightClass.availableSeats > 0) {
            // Book the ticket
            dao.insertTicket(ticket)
            // Save the payment
            dao.insertPayment(payment)
            // Update seats
            val updatedClass = flightClass.copy(availableSeats = flightClass.availableSeats - 1)
            dao.updateFlightClass(updatedClass)
            true
        } else {
            false
        }
    }

    suspend fun cancelTicket(pnrNumber: String): Boolean = withContext(Dispatchers.IO) {
        val ticket = dao.getTicketSync(pnrNumber)
        if (ticket != null && ticket.status == "Confirmed") {
            // Update ticket status to Cancelled
            dao.updateTicket(ticket.copy(status = "Cancelled"))
            // Retrieve flight class and increment available seats
            val flightClass = dao.getFlightClassSync(ticket.flightNumber, ticket.classType)
            if (flightClass != null) {
                dao.updateFlightClass(flightClass.copy(availableSeats = flightClass.availableSeats + 1))
            }
            true
        } else {
            false
        }
    }

    // Seeding mock data in background Coroutine thread
    suspend fun prepopulateDatabaseAndAirlines() = withContext(Dispatchers.IO) {
        val existingFlights = dao.getAllFlightsSync()
        if (existingFlights.isEmpty()) {
            // 1. Seed Airlines
            val airlines = listOf(
                Airline("AI", "Air India", "+91 11-24622222"),
                Airline("AA", "American Airlines", "+1 800-433-7300"),
                Airline("EK", "Emirates", "+971 600 555555"),
                Airline("LH", "Lufthansa", "+49 69 86 799 799"),
                Airline("SG", "SpiceJet", "+91 965 4000000")
            )
            airlines.forEach { dao.insertAirline(it) }

            // 2. Generate dynamic dates (Today, Tomorrow, Day After, and $+3$ days)
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val dates = mutableListOf<String>()
            val cal = Calendar.getInstance()
            for (i in 0..5) {
                dates.add(sdf.format(cal.time))
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }

            // 3. Seed flights across those dates
            val flightTemplates = listOf(
                FlightTemplate("AI-101", "AI", "Air India BOM-DEL", "Mumbai (BOM)", "Delhi (DEL)", 1150.0, "07:30 AM", 120.0, 350.0),
                FlightTemplate("AI-102", "AI", "Air India DEL-BOM", "Delhi (DEL)", "Mumbai (BOM)", 1150.0, "02:15 PM", 125.0, 360.0),
                FlightTemplate("SG-202", "SG", "SpiceJet DEL-BOM", "Delhi (DEL)", "Mumbai (BOM)", 1150.0, "06:15 PM", 110.0, 310.0),
                FlightTemplate("SG-201", "SG", "SpiceJet BOM-DEL", "Mumbai (BOM)", "Delhi (DEL)", 1150.0, "11:30 AM", 100.0, 290.0),
                FlightTemplate("AA-303", "AA", "American Airlines JFK-LHR", "New York (JFK)", "London (LHR)", 5570.0, "09:00 PM", 620.0, 1550.0),
                FlightTemplate("AA-304", "AA", "American Airlines LHR-JFK", "London (LHR)", "New York (JFK)", 5570.0, "10:00 AM", 640.0, 1590.0),
                FlightTemplate("EK-404", "EK", "Emirates LHR-DXB", "London (LHR)", "Dubai (DXB)", 5460.0, "02:45 PM", 580.0, 1480.0),
                FlightTemplate("EK-505", "EK", "Emirates DXB-BOM", "Dubai (DXB)", "Mumbai (BOM)", 1930.0, "11:15 PM", 220.0, 590.0),
                FlightTemplate("LH-606", "LH", "Lufthansa LHR-DEL", "London (LHR)", "Delhi (DEL)", 6710.0, "10:30 AM", 490.0, 1320.0)
            )

            dates.forEach { dateString ->
                flightTemplates.forEach { template ->
                    // Make unique flight number per date if desired, or reuse the pattern
                    val targetFlightNumber = "${template.prefix}-${dateString.replace("-", "")}"
                    val flight = Flight(
                        flightNumber = targetFlightNumber,
                        airlineId = template.airlineId,
                        flightName = template.flightName,
                        source = template.source,
                        destination = template.destination,
                        distance = template.distance,
                        departureDate = dateString,
                        departureTime = template.departureTime
                    )
                    dao.insertFlight(flight)

                    // Seed seat classes
                    val economyClass = FlightClass(
                        flightNumber = targetFlightNumber,
                        classType = "Economy",
                        fare = template.econFare,
                        totalSeats = 120,
                        availableSeats = 112
                    )
                    val businessClass = FlightClass(
                        flightNumber = targetFlightNumber,
                        classType = "Business",
                        fare = template.bizFare,
                        totalSeats = 20,
                        availableSeats = 18
                    )
                    dao.insertFlightClass(economyClass)
                    dao.insertFlightClass(businessClass)
                }
            }

            // 4. Seed default users
            // Admin
            val adminUser = User("admin", "admin", "Aviation HQ Delhi", 32, "Male", "9876543210", isAdmin = true)
            dao.insertUser(adminUser)

            // Test passenger
            val passengerUser = User("passenger", "passenger", "77 Rosewood Dr, Mumbai", 28, "Female", "8123456789", isAdmin = false)
            dao.insertUser(passengerUser)

            // Seed a sample ticket to display right away in dashboard and my bookings
            val samplePnr = "PNR-MOK-42"
            val sampleTicket = Ticket(
                pnrNumber = samplePnr,
                username = "passenger",
                passengerName = "Jane Doe",
                flightNumber = "AI-101-${dates[0].replace("-", "")}",
                flightName = "Air India BOM-DEL",
                source = "Mumbai (BOM)",
                destination = "Delhi (DEL)",
                departureDate = dates[0],
                departureTime = "07:30 AM",
                classType = "Business",
                seatNumber = "2B",
                price = 350.0,
                status = "Confirmed",
                bookingDate = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
            )
            dao.insertTicket(sampleTicket)

            val samplePayment = Payment(
                transactionId = "TXN-INIT-987",
                pnrNumber = samplePnr,
                amount = 350.0,
                paymentMode = "Card",
                paymentDate = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
            )
            dao.insertPayment(samplePayment)
        }
    }

    private data class FlightTemplate(
        val prefix: String,
        val airlineId: String,
        val flightName: String,
        val source: String,
        val destination: String,
        val distance: Double,
        val departureTime: String,
        val econFare: Double,
        val bizFare: Double
    )
}
