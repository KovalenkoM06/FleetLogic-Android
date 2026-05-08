package com.example.fleetlogic.network

data class TelemetryResponse(
    val id: String?,
    val truckId: String,
    val speed: Int,
    val drivingTimeHours: Int,
    val gpsLatitude: Double,
    val gpsLongitude: Double
)