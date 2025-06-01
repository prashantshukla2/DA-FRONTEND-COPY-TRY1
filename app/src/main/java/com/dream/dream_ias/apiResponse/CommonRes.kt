package com.dream.dream_ias.apiResponse

data class CommonRes(
    var message: String?,
    var status: Int?
)

data class CheckPhoneResponse(
    val active: Boolean?,
    val exists: Boolean?
)