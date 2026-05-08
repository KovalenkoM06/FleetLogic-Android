package com.example.fleetlogic.network


data class TruckRequest(
    val id: String,
    val licensePlate: String,
    val status: String,
    val currentFuel: Double
)


