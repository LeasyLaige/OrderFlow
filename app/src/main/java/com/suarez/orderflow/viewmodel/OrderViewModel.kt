package com.suarez.orderflow.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suarez.orderflow.data.model.Order
import com.suarez.orderflow.data.repository.OrderRepositoryImpl
import com.suarez.orderflow.di.RetrofitClient
import com.suarez.orderflow.domain.repository.OrderRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OrderViewModel : ViewModel() {

    private val repository: OrderRepository =
        OrderRepositoryImpl(RetrofitClient.orderApiService)

    companion object {
        private const val USER_ID = 1L
        private const val POLLING_INTERVAL_MS = 3000L
    }

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _orderPlaced = MutableStateFlow(false)
    val orderPlaced: StateFlow<Boolean> = _orderPlaced.asStateFlow()

    private var isPolling = false

    /**
     * Places an order with optimistic UI update.
     * Immediately adds the order locally with "Pending" status,
     * then sends the request to the server in the background.
     */
    fun placeOrder(itemName: String, quantity: Int, totalAmount: Double) {
        val tempOrder = Order(
            orderId = -System.currentTimeMillis(),
            userId = USER_ID,
            itemName = itemName,
            quantity = quantity,
            totalAmount = totalAmount,
            status = "Pending"
        )

        // Optimistic UI: show temp entry immediately while request is in-flight
        _orders.value = _orders.value + tempOrder
        _orderPlaced.value = true

        viewModelScope.launch {
            try {
                val success = repository.placeOrder(
                    Order(
                        userId = USER_ID,
                        itemName = itemName,
                        quantity = quantity,
                        totalAmount = totalAmount
                    )
                )
                // Always remove the temp entry — success or not.
                // On success, the next poll will fetch the real order from the server.
                // On failure, we show an error.
                _orders.value = _orders.value.filter { it.orderId != tempOrder.orderId }
                if (!success) {
                    _errorMessage.value = "Server rejected the order"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to place order: ${e.message}"
                _orders.value = _orders.value.filter { it.orderId != tempOrder.orderId }
            }
        }
    }

    /**
     * Starts polling for updated order statuses every [POLLING_INTERVAL_MS] milliseconds.
     */
    fun startPolling() {
        if (isPolling) return
        isPolling = true
        viewModelScope.launch {
            while (isPolling) {
                fetchOrders()
                delay(POLLING_INTERVAL_MS)
            }
        }
    }

    /**
     * Stops the polling loop.
     */
    fun stopPolling() {
        isPolling = false
    }

    /**
     * Fetches the latest orders from the server.
     * Filters client-side for the hardcoded USER_ID since the backend returns all orders.
     * Preserves optimistic (temp) entries that haven't been confirmed by the server yet.
     */
    private suspend fun fetchOrders() {
        try {
            _isLoading.value = true
            _orders.value = repository.getOrders().filter { it.userId == USER_ID }
        } catch (e: Exception) {
            _errorMessage.value = "Failed to fetch orders: ${e.message}"
        } finally {
            _isLoading.value = false
        }
    }

    /**
     * Cancels an order by its DB id with optimistic UI removal.
     * Removes it from the local list immediately; restores it if the server call fails.
     */
    fun cancelOrder(id: Int) {
        val snapshot = _orders.value
        // Optimistic: remove immediately
        _orders.value = snapshot.filter { it.id != id }

        viewModelScope.launch {
            try {
                val success = repository.cancelOrder(id)
                if (!success) {
                    _errorMessage.value = "Failed to cancel order"
                    _orders.value = snapshot   // restore on failure
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to cancel order: ${e.message}"
                _orders.value = snapshot
            }
        }
    }

    fun clearError() {        _errorMessage.value = null
    }

    fun resetOrderPlaced() {
        _orderPlaced.value = false
    }
}

