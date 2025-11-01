package com.dream.dream_ias.model.razorpayxModel


import com.google.gson.annotations.SerializedName
import androidx.annotation.Keep

@Keep
data class AddRazorpayXAccount(
    @SerializedName("fund")
    val fund: Fund?,
    @SerializedName("ok")
    val ok: Boolean?
)

@Keep
data class BankAccount(
    @SerializedName("account_number")
    val accountNumber: String?,
    @SerializedName("bank_name")
    val bankName: String?,
    @SerializedName("ifsc")
    val ifsc: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("notes")
    val notes: List<Any?>?
)

@Keep
data class Fund(
    @SerializedName("account_type")
    val accountType: String?,
    @SerializedName("active")
    val active: Boolean?,
    @SerializedName("bank_account")
    val bankAccount: BankAccount?,
    @SerializedName("batch_id")
    val batchId: Any?,
    @SerializedName("contact_id")
    val contactId: String?,
    @SerializedName("created_at")
    val createdAt: Int?,
    @SerializedName("entity")
    val entity: String?,
    @SerializedName("id")
    val id: String?
)