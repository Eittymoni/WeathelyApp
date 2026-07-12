package com.example.weatherly

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.weatherly.Network.RetrofitClient
import com.example.weatherly.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import java.util.Calendar
import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import java.util.Locale


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val apiKey = "d374a7c45a412640d27907cc2884332f"
    private val LOCATION_PERMISSION_REQUEST = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvGreeting.text = getGreeting()
        checkLocationPermission()

        binding.cardWeather.visibility = View.GONE
        binding.cardDetails.visibility = View.GONE
        binding.progressBar.visibility = View.GONE

        binding.btnSearch.setOnClickListener {

            val city = binding.etCity.text.toString().trim()

            if (city.isEmpty()) {

                Toast.makeText(
                    this,
                    "Enter city name",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                lifecycleScope.launch {
                    getWeather(city)
                }

            }

        }

    }

    @SuppressLint("SetTextI18n")
    private suspend fun getWeather(city: String) {

        binding.progressBar.visibility = View.VISIBLE

        try {

            val response = RetrofitClient.api.getWeather(
                city,
                apiKey
            )

            binding.progressBar.visibility = View.GONE

            if (response.isSuccessful && response.body() != null) {

                val data = response.body()!!

                binding.cardWeather.visibility = View.VISIBLE
                binding.cardDetails.visibility = View.VISIBLE

                binding.tvLocation.text =
                    "${data.name}, ${data.sys.country}"

                binding.tvTemp.text =
                    "${data.main.temp.toInt()}°C"

                binding.tvWeather.text =
                    data.weather[0].description.replaceFirstChar { it.uppercase() }

                binding.tvFeelsLike.text =
                    "Feels Like ${data.main.feels_like.toInt()}°C"

                binding.tvHumidity.text =
                    "Humidity : ${data.main.humidity}%"

                binding.tvWind.text =
                    "Wind : ${data.wind.speed} m/s"

                binding.tvPressure.text =
                    "Pressure : ${data.main.pressure} hPa"

                binding.tvVisibility.text =
                    "Visibility : ${data.visibility / 1000} km"

                val iconUrl =
                    "https://openweathermap.org/img/wn/${data.weather[0].icon}@4x.png"



                val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

                when (data.weather[0].main.lowercase()) {

                    "clear" -> {

                        if (hour in 6..17) {
                            binding.lottieWeather.setAnimation("sun.json")
                        } else {
                            binding.lottieWeather.setAnimation("moon.json")
                        }

                    }

                    "clouds" -> {
                        binding.lottieWeather.setAnimation("cloud.json")
                    }

                    "rain", "drizzle" -> {
                        binding.lottieWeather.setAnimation("rainy.json")
                    }

                    "thunderstorm" -> {
                        binding.lottieWeather.setAnimation("thunder.json")
                    }

                    "snow" -> {
                        binding.lottieWeather.setAnimation("snow.json")
                    }

                    "mist", "fog", "haze", "smoke" -> {
                        binding.lottieWeather.setAnimation("fog.json")
                    }

                    else -> {
                        binding.lottieWeather.setAnimation("sun.json")
                    }
                }

                binding.lottieWeather.playAnimation()

            } else {

                Toast.makeText(
                    this,
                    "City Not Found",
                    Toast.LENGTH_SHORT
                ).show()

            }

        } catch (e: Exception) {

            binding.progressBar.visibility = View.GONE

            Toast.makeText(
                this,
                e.localizedMessage,
                Toast.LENGTH_SHORT
            ).show()

        }

    }

    private fun getGreeting(): String {

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        return when (hour) {

            in 5..11 -> " Good Morning"

            in 12..16 -> " Good Afternoon"

            in 17..19 -> " Good Evening"

            else -> "🌙 Good Night"

        }

    }

    private fun checkLocationPermission() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            getCurrentLocation()

        } else {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST
            )
        }
    }
    @SuppressLint("MissingPermission")
    private fun getCurrentLocation() {

        val fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this)

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->

            if (location != null) {

                val geocoder = Geocoder(this, Locale.getDefault())

                val addresses = geocoder.getFromLocation(
                    location.latitude,
                    location.longitude,
                    1
                )

                if (!addresses.isNullOrEmpty()) {

                    val city = addresses[0].locality ?: return@addOnSuccessListener

                    binding.etCity.setText(city)

                    lifecycleScope.launch {
                        getWeather(city)
                    }
                }
            } else {
                Toast.makeText(
                    this,
                    "Unable to get current location",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == LOCATION_PERMISSION_REQUEST &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            getCurrentLocation()
        } else {
            Toast.makeText(
                this,
                "Location permission denied",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

}