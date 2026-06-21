package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AirlineReservationDao {

    // --- User Queries ---
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUser(username: String): User?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT COUNT(*) FROM users")
    fun getUsersCount(): Flow<Int>

    // --- Airline Queries ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAirline(airline: Airline)

    @Query("SELECT * FROM airlines")
    fun getAllAirlines(): Flow<List<Airline>>

    // --- Flight Queries ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlight(flight: Flight)

    @Query("SELECT * FROM flights")
    fun getAllFlights(): Flow<List<Flight>>

    @Query("SELECT * FROM flights")
    suspend fun getAllFlightsSync(): List<Flight>

    @Query("SELECT COUNT(*) FROM flights")
    fun getFlightsCount(): Flow<Int>

    @Query("SELECT * FROM flights WHERE LOWER(source) = LOWER(:source) AND LOWER(destination) = LOWER(:destination) AND departureDate = :date")
    fun searchFlights(source: String, destination: String, date: String): Flow<List<Flight>>

    @Query("SELECT * FROM flights WHERE flightNumber = :flightNumber LIMIT 1")
    fun getFlightFlow(flightNumber: String): Flow<Flight?>

    @Query("SELECT * FROM flights WHERE flightNumber = :flightNumber LIMIT 1")
    suspend fun getFlightSync(flightNumber: String): Flight?

    // --- FlightClass Queries ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlightClass(flightClass: FlightClass)

    @Query("SELECT * FROM flight_classes WHERE flightNumber = :flightNumber")
    fun getClassesForFlight(flightNumber: String): Flow<List<FlightClass>>

    @Query("SELECT * FROM flight_classes WHERE flightNumber = :flightNumber AND classType = :classType LIMIT 1")
    suspend fun getFlightClassSync(flightNumber: String, classType: String): FlightClass?

    @Update
    suspend fun updateFlightClass(flightClass: FlightClass)

    // --- Ticket Queries ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: Ticket)

    @Query("SELECT * FROM tickets ORDER BY bookingDate DESC")
    fun getAllTickets(): Flow<List<Ticket>>

    @Query("SELECT * FROM tickets WHERE username = :username ORDER BY bookingDate DESC")
    fun getTicketsForUser(username: String): Flow<List<Ticket>>

    @Query("SELECT * FROM tickets WHERE pnrNumber = :pnr")
    fun getTicketFlow(pnr: String): Flow<Ticket?>

    @Query("SELECT * FROM tickets WHERE pnrNumber = :pnr LIMIT 1")
    suspend fun getTicketSync(pnr: String): Ticket?

    @Update
    suspend fun updateTicket(ticket: Ticket)

    @Query("SELECT COUNT(*) FROM tickets")
    fun getTicketsCount(): Flow<Int>

    // --- Payment Queries ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment)

    @Query("SELECT * FROM payments")
    fun getAllPayments(): Flow<List<Payment>>

    @Query("SELECT SUM(amount) FROM payments")
    fun getTotalRevenueFlow(): Flow<Double?>
}
