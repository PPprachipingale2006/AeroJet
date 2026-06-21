package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val username: String,
    val password: String,
    val address: String,
    val age: Int,
    val gender: String,
    val mobileNumber: String,
    val isAdmin: Boolean = false
)

@Entity(tableName = "airlines")
data class Airline(
    @PrimaryKey val airlineId: String,
    val airlineName: String,
    val contactNumber: String
)

@Entity(tableName = "flights")
data class Flight(
    @PrimaryKey val flightNumber: String,
    val airlineId: String,
    val flightName: String,
    val source: String,
    val destination: String,
    val distance: Double,
    val departureDate: String, // e.g., "2026-06-25"
    val departureTime: String  // e.g., "08:30 AM"
)

@Entity(tableName = "flight_classes")
data class FlightClass(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val flightNumber: String,
    val classType: String, // "Economy" or "Business"
    val fare: Double,
    val totalSeats: Int,
    val availableSeats: Int
)

@Entity(tableName = "tickets")
data class Ticket(
    @PrimaryKey val pnrNumber: String,
    val username: String,
    val passengerName: String,
    val flightNumber: String,
    val flightName: String,
    val source: String,
    val destination: String,
    val departureDate: String,
    val departureTime: String,
    val classType: String,
    val seatNumber: String,
    val price: Double,
    val status: String, // "Confirmed" or "Cancelled"
    val bookingDate: String
)

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey val transactionId: String,
    val pnrNumber: String,
    val amount: Double,
    val paymentMode: String,
    val paymentDate: String
)
