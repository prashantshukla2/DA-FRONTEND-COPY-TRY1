package com.dream.dream_ias.model

data class CompletedTestData(
    val status: Int,
    val message: String,
    val data: List<Contest>
)

data class Contest(
    val testId: String,
    var contestId:String,
    val testTitle: String,
    val contestStatus: String,
    val totalContestCount: Int,
    val prize: Double? = 0.0
)




data class ContestData(
    val status: String,
    val message: String,
    val data: List<Contestt>
)

data class Contestt(
    val _id: String,
    val contestId: String,
    val userId: String,
    val examId: String,
    val testId: String,
    val amount: Int,
    val status: String,
    val paymentStatus: String,
    val isParticipate: Boolean,
    val isProcessed: Boolean,
    val totalCorrectAnswers: Int,
    val totalIncorrect: Int,
    val totalScore: Double,
    val ranking: Int,
    val prize: Int,
    val negativeMarking: Int,
    val noOfAttempts: Int,
    val responseTimeInSec: Double,
    val unAttempts: Int,
    val isPrizeWinning: Boolean,
    val winningAmount: Int,
    val answers: List<Answer>,  // Assuming this could be an empty list or a list of objects
    val createdAt: String,
    val updatedAt: String,
    val __v: Int
)


data class Answer(
    val questionNo: Int,
    val question: String,
    val ans: String,
    val marks: Int,
    val iscorrect: String,
    val queAns: String,
    val _id: String
)
