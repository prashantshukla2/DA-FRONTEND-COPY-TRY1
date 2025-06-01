package com.dream.dream_ias.model.kycModel

data class PanVerificationResponse(
    val request_id: String,
    val task_id: String,
    val group_id: String,
    val success: Boolean,
    val response_code: String,
    val response_message: String,
    val metadata: Metadata,
    val result: Result?,
    val request_timestamp: String,
    val response_timestamp: String
)

data class Metadata(
    val billable: String
)

data class Result(
    val pan_number: String?,
    val pan_status: String?,
    val user_full_name: String?,
    val name_match_score: String?,
    val pan_type: String?
)
