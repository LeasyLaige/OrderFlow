package com.suarez.orderflow.domain.repository

import com.suarez.orderflow.data.model.Order

interface OrderRepository {
    suspend fun placeOrder(order: Order): Boolean
    suspend fun getOrders(): List<Order>
    suspend fun cancelOrder(id: Int): Boolean
}

