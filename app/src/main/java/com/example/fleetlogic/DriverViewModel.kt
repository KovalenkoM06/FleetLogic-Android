package com.example.fleetlogic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fleetlogic.network.FleetApiService
import com.example.fleetlogic.network.TruckRequest
import com.example.fleetlogic.network.TelemetryResponse // Обов'язково імпортуємо модельку
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class DriverViewModel : ViewModel() {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://fleetlogic-api-kovalenko.onrender.com")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(FleetApiService::class.java)


    private val _currentTruck = MutableStateFlow<TruckRequest?>(null)
    val currentTruck: StateFlow<TruckRequest?> = _currentTruck


    private val _currentTelemetry = MutableStateFlow<TelemetryResponse?>(null)
    val currentTelemetry: StateFlow<TelemetryResponse?> = _currentTelemetry

    private var activeTruckId: String = ""


    fun loadTruckData(truckId: String) {
        activeTruckId = truckId


        viewModelScope.launch {
            try {
                val response = api.getTruck(truckId)
                if (response.isSuccessful) {
                    _currentTruck.value = response.body()
                }
            } catch (e: Exception) {

            }
        }


        startPollingTelemetry()
    }


    private fun startPollingTelemetry() {
        viewModelScope.launch {
            while (true) {
                try {
                    val response = api.getTelemetries()
                    if (response.isSuccessful) {
                        val allData = response.body() ?: emptyList()

                        val latest = allData.lastOrNull { it.truckId == activeTruckId }
                        if (latest != null) {
                            _currentTelemetry.value = latest
                        }
                    }
                } catch (e: Exception) {

                }
                delay(3000)
            }
        }
    }

    // (Почати/Закінчити зміну)
    fun changeStatus(newStatus: String) {
        val truck = _currentTruck.value ?: return
        val updatedTruck = truck.copy(status = newStatus)

        viewModelScope.launch {
            try {
                val response = api.updateTruckStatus(activeTruckId, updatedTruck)
                if (response.isSuccessful) {
                    _currentTruck.value = updatedTruck
                }
            } catch (e: Exception) {

            }
        }
    }
}