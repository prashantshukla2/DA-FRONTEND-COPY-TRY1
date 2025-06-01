package com.dream.dream_ias.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.http.UrlRequest
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresExtension
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status
import java.util.regex.Pattern

class SmsBroadcastReceiver : BroadcastReceiver() {
    var smsBroadcastReceiverListener: SmsBroadcastReceiverListener? = null

    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    override fun onReceive(context: Context, intent: Intent) {
        Log.e("smsretreiver", "$intent $context")
        try {
            if (SmsRetriever.SMS_RETRIEVED_ACTION == intent.action) {
                val extras = intent.extras
                if (extras != null) {
                    val status = extras.get(SmsRetriever.EXTRA_STATUS) as Status
                    if (status.statusCode  == CommonStatusCodes.SUCCESS) {
                        // Get the SMS message
                        val message = extras.get(SmsRetriever.EXTRA_SMS_MESSAGE) as String
                        Log.e("smsretreiver", "Received SMS: $message")

                        // Extract the verification code from the SMS
                        val verificationCode = extractVerificationCode(message)

//                        smsBroadcastReceiverListener?.onSuccess(verificationCode)

                        // Send OTP to activity or wherever it is needed
                        val otpIntent = Intent("OTP_RECEIVED")
                        otpIntent.putExtra("otp", verificationCode)
                        LocalBroadcastManager.getInstance(context!!).sendBroadcast(otpIntent)

                        // Use the verification code as needed (e.g., auto-fill the input field)
                        Log.e("smsretreiver", "Verification Code: $verificationCode")
                    } else {
                        // SMS retrieval failed
                        Log.e("smsretreiver", "Failed to retrieve SMS")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("smsretreiver", "exception ${e.message}")
        }
    }

    // Helper function to extract the verification code from the SMS
    private fun extractVerificationCode(message: String): String {
        val pattern = Pattern.compile("\\d{6}")  // assuming the code is a 4-digit number
        val matcher = pattern.matcher(message)
        return if (matcher.find()) {
            matcher.group(0)  // Return the first match
        } else {
            ""
        }
    }

    interface SmsBroadcastReceiverListener {
        fun onSuccess(data: String?)
        fun onFailure()
    }
}