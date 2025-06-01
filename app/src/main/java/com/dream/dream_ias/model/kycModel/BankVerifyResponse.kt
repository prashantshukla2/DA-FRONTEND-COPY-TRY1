package com.dream.dream_ias.model.kycModel


data class BankVerifyResponse(
    val request_id: String,
    val task_id: String,
    val group_id: String,
    val success: Boolean,
    val response_code: String,
    val response_message: String,
    val metadata: BankMetadata,
    val result: BankResult?,
    val request_timestamp: String,
    val response_timestamp: String
)

data class BankMetadata(
    val billable: String,
    val reason_code: String,
    val reason_message: String
)

data class BankResult(
    val beneficiary_name: String,
    val transaction_remark: String,
    val verification_status: String,
    val is_penny_drop: Boolean,
    val name_match_score: String,
    val ifscDetails: IfscDetails
)

data class IfscDetails(
    val ifsc: String,
    val name: String,
    val branch: String,
    val center: String,
    val district: String,
    val state: String,
    val address: String,
    val contact: String,
    val imps: Boolean,
    val rtgs: Boolean,
    val city: String,
    val iso3166: String,
    val neft: Boolean,
    val micr: String,
    val upi: Boolean,
    val swift: String
)

