package com.dream.dream_ias.apiResponse

import com.google.gson.annotations.SerializedName

data class GetAmountRes(
    val data: Data,
    val message: String,
    val status: Int  // Changed back to status: Int to match actual API
) {
    data class Data(
        val totalAmount: List<TotalAmountItem>,
        val winningAmount: Double,  // Changed to Double to match API response
        val depositAmount: Double,  // Added missing field
        val data: List<TransactionItem>
    )
    
    data class TotalAmountItem(
        @SerializedName("_id") val id: String,
        @SerializedName("userId") val userId: String,
        @SerializedName("amountType") val amountType: String,
        val amount: Double,  // Changed to Double to match API response
        @SerializedName("createdAt") val createdAt: String,
        @SerializedName("updatedAt") val updatedAt: String,
        @SerializedName("__v") val version: Int,
        val paymentStatus: String? = null,
        val transactionId: String? = null,
        val type: String? = null
    )
    
    data class TransactionItem(
        @SerializedName("_id") val id: String,
        @SerializedName("userId") val userId: String,
        val contestId: String? = null,
        val type: String,
        val amount: Double,  // Changed to Double to match API response
        val paymentStatus: String? = null,
        val status: String,
        val isKycdone: Boolean,
        val isActive: Boolean,
        val isDeleted: Boolean,
        @SerializedName("createdAt") val createdAt: String,
        @SerializedName("updatedAt") val updatedAt: String,
        @SerializedName("__v") val version: Int,
        val examId: String? = null,
        val upiId: String? = null,
        val orderId: String? = null
    )

    data class DataX( // This represents individual transaction items
        val id: String,
        val amount: Int,
        val type: String,
        val status: String,
        val date: String,
        val paymentStatus: String,
        val description: String
    )

    data class Transaction(
        @SerializedName("_id") val id: String,
        @SerializedName("userId") val userId: String,
        @SerializedName("amountType") val amountType: String,
        @SerializedName("amount") val amount: Double,
        @SerializedName("createdAt") val createdAt: String,
        @SerializedName("updatedAt") val updatedAt: String,
        @SerializedName("__v") val version: Int
    )
}
