package com.example.fleetlogic

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.content.Intent // Не забудь імпорт
import android.net.Uri

class MainActivity : AppCompatActivity() {

    private val viewModel: DriverViewModel by viewModels()

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        val truckId = intent.getStringExtra("TRUCK_ID")


        if (truckId != null) {
            viewModel.loadTruckData(truckId)
        }

        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val btnStartShift = findViewById<Button>(R.id.btnStartShift)
        val btnEndShift = findViewById<Button>(R.id.btnEndShift)
        val tvTelemetry = findViewById<TextView>(R.id.tvTelemetry)
        tvTelemetry.setOnClickListener {
            val currentData = viewModel.currentTelemetry.value
            if (currentData != null) {

                val uri = "geo:${currentData.gpsLatitude},${currentData.gpsLongitude}?q=${currentData.gpsLatitude},${currentData.gpsLongitude}(Фура ${currentData.truckId})"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                intent.setPackage("com.google.android.apps.maps")


                if (intent.resolveActivity(packageManager) != null) {
                    startActivity(intent)
                } else {

                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=${currentData.gpsLatitude},${currentData.gpsLongitude}")))
                }
            }
        }

        lifecycleScope.launch {
            viewModel.currentTruck.collect { truck ->
                if (truck != null) {
                    tvStatus.text = "Авто: ${truck.licensePlate}\nСтатус: ${truck.status}"
                } else {
                    tvStatus.text = "Завантаження даних..."
                }
            }
        }
        lifecycleScope.launch {
            // Знаходимо наш головний екран для миготіння
            val mainLayout = findViewById<android.view.View>(R.id.main_layout)

            viewModel.currentTelemetry.collect { telemetry ->
                if (telemetry != null) {
                    // Беремо статус прямо з поточної фури
                    val currentStatus = viewModel.currentTruck.value?.status

                    // 1. Перевірка на рух під час відпочинку
                    if (currentStatus == "Resting" && telemetry.speed > 5) {
                        tvStatus.text = "УВАГА: ЗМІНІТЬ СТАТУС! ВИ В РУСІ!"
                        tvStatus.setTextColor(android.graphics.Color.parseColor("#FFCC00")) // Помаранчевий
                    }

                    // 2. Логіка критичних порушень
                    if (telemetry.speed > 90) {
                        tvTelemetry.text = "Швидкість: ${telemetry.speed} км/год\nКРИТИЧНЕ ПОРУШЕННЯ ШВИДКОСТІ!"
                        tvTelemetry.setTextColor(android.graphics.Color.RED)


                        // Запускаємо миготіння екрану
                        if (mainLayout != null) {
                            val colorAnim = android.animation.ObjectAnimator.ofInt(
                                mainLayout, "backgroundColor",
                                android.graphics.Color.WHITE, android.graphics.Color.RED, android.graphics.Color.WHITE
                            )
                            colorAnim.duration = 500
                            colorAnim.setEvaluator(android.animation.ArgbEvaluator())
                            colorAnim.repeatCount = 5
                            colorAnim.start()
                        }

                    }
                    if (telemetry.drivingTimeHours >= 9)    {
                        tvTelemetry.text = "Час: ${telemetry.drivingTimeHours} годин\nКРИТИЧНЕ ПОРУШЕННЯ ПЕРЕБУВАННЯ ЗА КЕРМОМ!"
                        tvTelemetry.setTextColor(android.graphics.Color.RED)

                        if (mainLayout != null) {
                            val colorAnim = android.animation.ObjectAnimator.ofInt(
                                mainLayout, "backgroundColor",
                                android.graphics.Color.WHITE, android.graphics.Color.RED, android.graphics.Color.WHITE
                            )
                            colorAnim.duration = 500
                            colorAnim.setEvaluator(android.animation.ArgbEvaluator())
                            colorAnim.repeatCount = 5
                            colorAnim.start()
                        }
                    }
                    else {
                        // Якщо все ок - повертаємо нормальний вигляд
                        mainLayout?.setBackgroundColor(android.graphics.Color.WHITE)
                        tvStatus.setTextColor(android.graphics.Color.BLACK)
                        tvTelemetry.setTextColor(android.graphics.Color.BLACK)

                        // Стандартний вивід
                        tvTelemetry.text = "Швидкість: ${telemetry.speed} км/год | Час: ${telemetry.drivingTimeHours} год\nGPS: ${telemetry.gpsLatitude}, ${telemetry.gpsLongitude}"
                    }
                }
            }
        }
        btnStartShift.setOnClickListener {
            viewModel.changeStatus("DRIVING")
        }

        btnEndShift.setOnClickListener {
            viewModel.changeStatus("RESTING")
        }
    }
}