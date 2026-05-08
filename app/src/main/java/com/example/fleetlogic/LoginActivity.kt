package com.example.fleetlogic

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fleetlogic.network.FleetApiService
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etDriverId = findViewById<EditText>(R.id.etDriverId)
        val btnLogin = findViewById<Button>(R.id.btnLogin)


        val api = Retrofit.Builder()
            .baseUrl("https://fleetlogic-api-kovalenko.onrender.com")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FleetApiService::class.java)

        btnLogin.setOnClickListener {
            val driverId = etDriverId.text.toString()
            if (driverId.isEmpty()) {
                Toast.makeText(this, "Введіть ID!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Робимо запит до бекенду
            lifecycleScope.launch {
                try {
                    val response = api.getDriver(driverId)
                    if (response.isSuccessful && response.body() != null) {
                        val driver = response.body()!!

                        if (driver.currentTruckId != null) {
                            // Все ок, машина є. Переходимо на MainActivity і передаємо ID машини
                            val intent = Intent(this@LoginActivity, MainActivity::class.java)
                            intent.putExtra("TRUCK_ID", driver.currentTruckId)
                            startActivity(intent)
                            finish() // Закриваємо екран логіну
                        } else {
                            Toast.makeText(this@LoginActivity, "Водію не призначено авто!", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Toast.makeText(this@LoginActivity, "Водія не знайдено", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@LoginActivity, "Помилка сервера", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}