package com.suarez.orderflow.data.remote

import com.suarez.orderflow.data.model.Order
import com.suarez.orderflow.data.model.PlaceOrderRequest
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface OrderApiService {

    @PUT("api/order")
    suspend fun placeOrder(@Body request: PlaceOrderRequest): Response<ResponseBody>

    @GET("api/order")
    suspend fun getOrders(): List<Order>

    @GET("api/order/{id}")
    suspend fun getOrderById(@Path("id") id: Int): Order

    @DELETE("api/order/{id}")
    suspend fun cancelOrder(@Path("id") id: Int): Response<ResponseBody>
}
