package com.dream.dream_ias.model

import com.dream.dream_ias.apiResponse.practiceTest.ResultsPracticeRes.Data.Result.SolutionData.NegativeMarking
import com.dream.dream_ias.apiResponse.practiceTest.ResultsPracticeRes.Data.Result.SolutionData.Solution
import com.dream.dream_ias.apiResponse.practiceTest.ResultsPracticeRes.Data.Result.SolutionData.TestQue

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
    val prize: Double? = 0.0,
    val solutionData: SolutionData?
)

data class SolutionData(
    var __v: Int?,
    var _id: String?,
    var addedId: String?,
    var createdAt: String?,
    var date: String?,
    var examId: String?,
    var isActive: Boolean?,
    var isDeleted: Boolean?,
    var negativeMarking: NegativeMarking?,
    var questionNo: String?,
    var solution: Solution?,
    var testId: String?,
    var testQues: ArrayList<TestQue>?,
    var updatedAt: String?,
    var link: String?,
    var pdf: String?,
    var solAvailable: String?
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
