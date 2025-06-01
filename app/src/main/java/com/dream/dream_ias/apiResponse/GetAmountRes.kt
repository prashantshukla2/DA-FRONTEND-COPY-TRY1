package com.dream.dream_ias.apiResponse

import com.google.gson.annotations.SerializedName

data class GetAmountRes(
    val data: Data, // No need to use backticks `data`
    val message: String,
    val status: Int
) {
    data class Data(
        val totalAmount: List<Transaction>,  // totalAmount matches API response
        val winningAmount: Double, // Added missing "winningAmount" field
        val data: List<DataX>? // Made nullable for safety
    )

    data class DataX( // This represents "data": [] which is currently empty
        @SerializedName("_id") val id: String,
        val amount: Double,
        val createdAt: String,
        val updatedAt: String,
        val userId: String,
        val version: Int,  // __v is version in API
        val paymentStatus: String?,
        @SerializedName("trasnId") val transactionId: String?, // Fixed typo
        val type: String?,
        val upiId: String?,
        val status: String?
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
