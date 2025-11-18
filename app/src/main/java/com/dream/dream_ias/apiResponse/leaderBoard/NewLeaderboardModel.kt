package com.dream.dream_ias.apiResponse.leaderBoard


import com.google.gson.annotations.SerializedName
import androidx.annotation.Keep

@Keep
data class NewLeaderboardModel(
    @SerializedName("data")
    val `data`: LeaderboardData?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("status")
    val status: Int?
)

@Keep
data class Absentee(
    @SerializedName("answers")
    val answers: ArrayList<Any?>?,
    @SerializedName("contestId")
    val contestId: String?,
    @SerializedName("createdAt")
    val createdAt: String?,
    @SerializedName("_id")
    val id: String?,
    @SerializedName("isPrizeWinning")
    val isPrizeWinning: Boolean?,
    @SerializedName("isProcessed")
    val isProcessed: Boolean?,
    @SerializedName("negativeMarking")
    val negativeMarking: Int?,
    @SerializedName("noOfAttempts")
    val noOfAttempts: Int?,
    @SerializedName("prize")
    val prize: Double?,
    @SerializedName("ranking")
    val ranking: Int?,
    @SerializedName("responseTimeInSec")
    val responseTimeInSec: Double?,
    @SerializedName("testId")
    val testId: String?,
    @SerializedName("totalIncorrect")
    val totalIncorrect: Int?,
    @SerializedName("totalScore")
    val totalScore: Double?,
    @SerializedName("totalCorrectAnswers")
    val totalCorrectAnswers: Int?,
    @SerializedName("totalCorrect")
    val totalCorrect: Int?,
    @SerializedName("unAttempts")
    val unAttempts: Int?,
    @SerializedName("updatedAt")
    val updatedAt: String?,
    @SerializedName("userData")
    val userData: UserData?,
    @SerializedName("userId")
    val userId: String?,
    @SerializedName("__v")
    val v: Int?,
    @SerializedName("winningAmount")
    val winningAmount: Int?
)

@Keep
data class Answer(
    @SerializedName("ans")
    val ans: String?,
    @SerializedName("_id")
    val id: String?,
    @SerializedName("iscorrect")
    val iscorrect: String?,
    @SerializedName("marks")
    val marks: Int?,
    @SerializedName("queAns")
    val queAns: String?,
    @SerializedName("question")
    val question: String?,
    @SerializedName("questionNo")
    val questionNo: Int?
)

@Keep
data class LeaderboardData(
    @SerializedName("absentees")
    val absentees: ArrayList<Leaderboard>?,
    @SerializedName("dreamCandidates")
    val dreamCandidates: ArrayList<Leaderboard>?,
    @SerializedName("leaderboard")
    val leaderboard: ArrayList<Leaderboard>?
)

@Keep
data class IfscDetails(
    @SerializedName("address")
    val address: String?,
    @SerializedName("branch")
    val branch: String?,
    @SerializedName("center")
    val center: String?,
    @SerializedName("city")
    val city: String?,
    @SerializedName("contact")
    val contact: String?,
    @SerializedName("district")
    val district: String?,
    @SerializedName("ifsc")
    val ifsc: String?,
    @SerializedName("imps")
    val imps: Boolean?,
    @SerializedName("iso3166")
    val iso3166: String?,
    @SerializedName("micr")
    val micr: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("neft")
    val neft: Boolean?,
    @SerializedName("rtgs")
    val rtgs: Boolean?,
    @SerializedName("state")
    val state: String?,
    @SerializedName("swift")
    val swift: String?,
    @SerializedName("upi")
    val upi: Boolean?
)

@Keep
data class KycData(
    @SerializedName("group_id")
    val groupId: String?,
    @SerializedName("metadata")
    val metadata: Metadata?,
    @SerializedName("request_id")
    val requestId: String?,
    @SerializedName("request_timestamp")
    val requestTimestamp: String?,
    @SerializedName("response_code")
    val responseCode: String?,
    @SerializedName("response_message")
    val responseMessage: String?,
    @SerializedName("response_timestamp")
    val responseTimestamp: String?,
    @SerializedName("result")
    val result: Result?,
    @SerializedName("success")
    val success: Boolean?,
    @SerializedName("task_id")
    val taskId: String?
)

@Keep
data class Leaderboard(
    @SerializedName("answers")
    val answers: ArrayList<Answer>?,
    @SerializedName("contestId")
    val contestId: String?,
    @SerializedName("contestName")
    val contestName: String?,
    @SerializedName("createdAt")
    val createdAt: String?,
    @SerializedName("_id")
    val id: String?,
    @SerializedName("isPrizeWinning")
    val isPrizeWinning: Boolean?,
    @SerializedName("isProcessed")
    val isProcessed: Boolean?,
    @SerializedName("negativeMarking")
    val negativeMarking: Int?,
    @SerializedName("noOfAttempts")
    val noOfAttempts: Int?,
    @SerializedName("prize")
    val prize: Double?,
    @SerializedName("ranking")
    val ranking: Int?,
    @SerializedName("responseTimeInSec")
    val responseTimeInSec: Double?,
    @SerializedName("testId")
    val testId: String?,
    @SerializedName("totalIncorrect")
    val totalIncorrect: Int?,
    @SerializedName("totalScore")
    val totalScore: Double?,
    @SerializedName("totalCorrectAnswers")
    val totalCorrectAnswers: Int?,
    @SerializedName("totalCorrect")
    val totalCorrect: Int?,
    @SerializedName("unAttempts")
    val unAttempts: Int?,
    @SerializedName("updatedAt")
    val updatedAt: String?,
    @SerializedName("userData")
    val userData: List<UserData>?,
    @SerializedName("userId")
    val userId: String?,
    @SerializedName("__v")
    val v: Int?,
    @SerializedName("winningAmount")
    val winningAmount: Double?
)

@Keep
data class Metadata(
    @SerializedName("billable")
    val billable: String?,
    @SerializedName("reason_code")
    val reasonCode: String?,
    @SerializedName("reason_message")
    val reasonMessage: String?
)

@Keep
data class PaymentDetails(
    @SerializedName("group_id")
    val groupId: String?,
    @SerializedName("metadata")
    val metadata: Metadata?,
    @SerializedName("request_id")
    val requestId: String?,
    @SerializedName("request_timestamp")
    val requestTimestamp: String?,
    @SerializedName("response_code")
    val responseCode: String?,
    @SerializedName("response_message")
    val responseMessage: String?,
    @SerializedName("response_timestamp")
    val responseTimestamp: String?,
    @SerializedName("result")
    val result: Result?,
    @SerializedName("success")
    val success: Boolean?,
    @SerializedName("task_id")
    val taskId: String?
)

@Keep
data class Result(
    @SerializedName("name_match_score")
    val nameMatchScore: String?,
    @SerializedName("pan_number")
    val panNumber: String?,
    @SerializedName("pan_status")
    val panStatus: String?,
    @SerializedName("pan_type")
    val panType: String?,
    @SerializedName("user_full_name")
    val userFullName: String?,
    @SerializedName("beneficiary_name")
    val beneficiaryName: String?,
    @SerializedName("ifscDetails")
    val ifscDetails: IfscDetails?,
    @SerializedName("is_penny_drop")
    val isPennyDrop: Boolean?,
    @SerializedName("transaction_remark")
    val transactionRemark: String?,
    @SerializedName("verification_status")
    val verificationStatus: String?
)

@Keep
data class UserData(
    @SerializedName("address")
    val address: String?,
    @SerializedName("countryFlag")
    val countryFlag: String?,
    @SerializedName("createdAt")
    val createdAt: String?,
    @SerializedName("deviceToken")
    val deviceToken: String?,
    @SerializedName("deviceType")
    val deviceType: String?,
    @SerializedName("email")
    val email: String?,
    @SerializedName("fullName")
    val fullName: String?,
    @SerializedName("_id")
    val id: String?,
    @SerializedName("image")
    val image: String?,
    @SerializedName("isActive")
    val isActive: Boolean?,
    @SerializedName("isDeleted")
    val isDeleted: Boolean?,
    @SerializedName("isPanVerify")
    val isPanVerify: Boolean?,
    @SerializedName("isSubscribed")
    val isSubscribed: Boolean?,
    @SerializedName("isbankVerify")
    val isbankVerify: Boolean?,
    @SerializedName("jwtToken")
    val jwtToken: String?,
    @SerializedName("kycIsDone")
    val kycIsDone: Boolean?,
    @SerializedName("mobileModel")
    val mobileModel: String?,
    @SerializedName("phoneNumber")
    val phoneNumber: Long?,
    @SerializedName("subIsExpired")
    val subIsExpired: Boolean?,
    @SerializedName("updatedAt")
    val updatedAt: String?,
    @SerializedName("userNo")
    val userNo: String?,
    @SerializedName("__v")
    val v: Int?,
    @SerializedName("kycData")
    val kycData: KycData?,
    @SerializedName("paymentDetails")
    val paymentDetails: PaymentDetails?
)