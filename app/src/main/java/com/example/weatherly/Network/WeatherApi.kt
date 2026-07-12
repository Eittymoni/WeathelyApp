package com.example.weatherly.Network

import com.example.weatherly.Model.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {
    @GET("weather")
    suspend fun getWeather(

        @Query("q")
        city: String,
        @Query("appid")
        apiKey: String,
        @Query("units")
        units: String = "metric"

    ): Response<WeatherResponse>
}