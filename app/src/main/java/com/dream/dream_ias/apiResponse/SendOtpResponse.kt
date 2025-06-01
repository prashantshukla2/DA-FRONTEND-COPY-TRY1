package com.dream.dream_ias.apiResponse

data class SendOtpResponse(
    var code: Int?,
    var `data`: Data?,
    var message: String?
) {
    data class Data(
        var otp: String?
    )
}