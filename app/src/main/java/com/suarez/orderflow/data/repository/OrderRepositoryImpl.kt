package com.suarez.orderflow.data.repository

import com.suarez.orderflow.data.model.Order
import com.suarez.orderflow.data.model.PlaceOrderRequest
import com.suarez.orderflow.data.remote.OrderApiService
import com.suarez.orderflow.domain.repository.OrderRepository

class OrderRepositoryImpl(
    private val apiService: OrderApiService
) : OrderRepository {

    override suspend fun placeOrder(order: Order): Boolean {
        val request = PlaceOrderRequest(
            userId      = order.userId,
            itemName    = order.itemName,
            quantity    = order.quantity,
            totalAmount = order.totalAmount
        )
        val response = apiService.placeOrder(request)
        response.body()?.close()
        return response.isSuccessful
    }

    override suspend fun getOrders(): List<Order> {
        return apiService.getOrders()
    }

    override suspend fun cancelOrder(id: Int): Boolean {
        val response = apiService.cancelOrder(id)
        response.body()?.close()
        return response.isSuccessful
    }
}

