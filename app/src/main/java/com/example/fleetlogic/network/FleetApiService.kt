package com.example.fleetlogic.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface FleetApiService {

    @GET("/api/Trucks/{id}")
    suspend fun getTruck(@Path("id") truckId: String): Response<TruckRequest>

    // Оновлюємо дані вантажівки
    @PUT("/api/Trucks/{id}")
    suspend fun updateTruckStatus(
        @Path("id") truckId: String,
        @Body request: TruckRequest
    ): Response<StatusResponse>
    @GET("/api/Drivers/{id}")
    suspend fun getDriver(@Path("id") driverId: String): Response<DriverResponse>
    // Отримуємо всю телеметрію
    @GET("/api/Telemetries")
    suspend fun getTelemetries(): Response<List<TelemetryResponse>>
    data class DriverResponse(
        val id: String,
        val fullName: String,
        val experienceYears: Int,
        val currentTruckId: String? // Може бути null, якщо машина не призначена
    )



}