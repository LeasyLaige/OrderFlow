package com.suarez.orderflow.data.model

import com.google.gson.annotations.SerializedName

/**
 * Request body for PUT /api/order.
 * Only contains fields the backend expects from the client.
 * Backend-generated fields (id, orderId, status, timestamp) are intentionally excluded
 * so they are never sent as 0 or empty strings.
 */
data class PlaceOrderRequest(
    @SerializedName("userId")      val userId: Long,
    @SerializedName("itemName")    val itemName: String,
    @SerializedName("quantity")    val quantity: Int,
    @SerializedName("totalAmount") val totalAmount: Double
)

