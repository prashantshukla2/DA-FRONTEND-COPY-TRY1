package com.dream.dream_ias.apiResponse

import com.google.gson.annotations.SerializedName

data class WalletCategoryRes(
    val success: Boolean,
    val message: String,
    val data: Data
) {
    data class Data(
        val category: String,
        val total: Double,
        val transactions: List<TransactionItem>,
        val totalBalance: Double
    )
    
    data class TransactionItem(
        val id: String,
        val amount: Double,
        val type: String,
        val status: String,
        val date: String,
        val paymentStatus: String,
        val description: String
    )
}
