package com.suarez.orderflow.di

import com.google.gson.GsonBuilder
import com.suarez.orderflow.data.remote.OrderApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "http://10.0.2.2:8080/"

    // Default Gson omits null fields — prevents backend-generated fields
    // (orderId, id, timestamp) from being sent as 0 when placing a new order.
    private val gson = GsonBuilder().create()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    val orderApiService: OrderApiService by lazy {
        retrofit.create(OrderApiService::class.java)
    }
}





