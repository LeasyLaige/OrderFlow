package com.suarez.orderflow.data.model

import com.google.gson.annotations.SerializedName

data class Order(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("orderId") val orderId: Long? = null,
    @SerializedName("userId") val userId: Long,
    @SerializedName("itemName") val itemName: String,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("totalAmount") val totalAmount: Double,
    @SerializedName("status") val status: String = "Pending",
    @SerializedName("timestamp") val timestamp: String? = null
)
