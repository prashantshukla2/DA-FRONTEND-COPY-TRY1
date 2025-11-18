package com.dream.dream_ias.apiResponse.razorpay


import com.google.gson.annotations.SerializedName
import androidx.annotation.Keep

@Keep
data class RazorpayPayoutModel(
    @SerializedName("code")
    val code: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("payout")
    val payout: Payout?
)

@Keep
data class StatusDetails(
    @SerializedName("description")
    val description: Any?,
    @SerializedName("reason")
    val reason: Any?,
    @SerializedName("source")
    val source: Any?
)

@Keep
data class Razorpay(
    @SerializedName("amount")
    val amount: Int?,
    @SerializedName("batch_id")
    val batchId: Any?,
    @SerializedName("created_at")
    val createdAt: Int?,
    @SerializedName("currency")
    val currency: String?,
    @SerializedName("entity")
    val entity: String?,
    @SerializedName("error")
    val error: Error?,
    @SerializedName("failure_reason")
    val failureReason: Any?,
    @SerializedName("fee_type")
    val feeType: Any?,
    @SerializedName("fees")
    val fees: Int?,
    @SerializedName("fund_account_id")
    val fundAccountId: String?,
    @SerializedName("id")
    val id: String?,
    @SerializedName("merchant_id")
    val merchantId: String?,
    @SerializedName("mode")
    val mode: String?,
    @SerializedName("narration")
    val narration: String?,
    @SerializedName("notes")
    val notes: List<Any?>?,
    @SerializedName("purpose")
    val purpose: String?,
    @SerializedName("reference_id")
    val referenceId: String?,
    @SerializedName("status")
    val status: String?,
    @SerializedName("status_details")
    val statusDetails: StatusDetails?,
    @SerializedName("status_details_id")
    val statusDetailsId: Any?,
    @SerializedName("tax")
    val tax: Int?,
    @SerializedName("utr")
    val utr: Any?
)


@Keep
data class Payout(
    @SerializedName("idempotencyKey")
    val idempotencyKey: String?,
    @SerializedName("razorpay")
    val razorpay: Razorpay?,
    @SerializedName("reference_id")
    val referenceId: String?
)

@Keep
class Metadata

@Keep
data class Error(
    @SerializedName("code")
    val code: String?,
    @SerializedName("description")
    val description: Any?,
    @SerializedName("metadata")
    val metadata: Metadata?,
    @SerializedName("reason")
    val reason: Any?,
    @SerializedName("source")
    val source: Any?,
    @SerializedName("step")
    val step: String?
)