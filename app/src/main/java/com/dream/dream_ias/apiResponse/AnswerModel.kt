package com.dream.dream_ias.apiResponse

import androidx.annotation.Keep
import java.io.Serializable

@Keep
data class AnswerModel(
    val userId: String,
    val startTestId: String,
    val questionNo: Int,
    val ans: String,
    val question: String?,
    val marks: Int = 0,
    val iscorrect: Boolean,
    val queAns: String,
    val answerSelectedAt: Long,
    val totalTime: Long
) : Serializable
