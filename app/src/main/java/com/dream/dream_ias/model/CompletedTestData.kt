package com.dream.dream_ias.model

import com.dream.dream_ias.apiResponse.practiceTest.ResultsPracticeRes.Data.Result.SolutionData.NegativeMarking
import com.dream.dream_ias.apiResponse.practiceTest.ResultsPracticeRes.Data.Result.SolutionData.Solution
import com.dream.dream_ias.apiResponse.practiceTest.ResultsPracticeRes.Data.Result.SolutionData.TestQue

data class CompletedTestData(
    val status: Int,
    val message: String,
    val data: List<Contestt>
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
    val contestName: String? = null,
    val testTitle: String? = null,
    val _id: String? = null,
    val contestId: String? = null,
    val userId: String? = null,
    val examId: String? = null,
    val testId: String? = null,
    val amount: Int? = null,
    val status: String? = null,
    val paymentStatus: String? = null,
    val isParticipate: Boolean? = null,
    val isProcessed: Boolean? = null,
    val totalCorrectAnswers: Int? = null,
    val totalIncorrect: Int? = null,
    val totalScore: Double? = null,
    val ranking: Int? = null,
    val prize: Int? = null,
    val negativeMarking: Int? = null,
    val noOfAttempts: Int? = null,
    val responseTimeInSec: Double? = null,
    val unAttempts: Int? = null,
    val isPrizeWinning: Boolean? = null,
    val winningAmount: Int? = null,
    val answers: List<Answer>? = null,  // Assuming this could be an empty list or a list of objects
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val __v: Int? = null,
    val participationStatus: String? = null,
    val totalCorrect: Int? = null,
    val negativeMarkPercent: Int? = null,
    val noOfQuestions: Int? = null,
    val prizeAwarded: Boolean? = null,
    val totalUnattempted: Int? = null,
    val totalParticipants: Int? = null,
    // New fields from completed_test_list API
    val contestStatus: String? = null,
    val totalContestCount: Int? = null,
    val examName: String? = null,
    val testSubtitle: String? = null,
    val testDate: String? = null,
    val prizeType: String? = null,
    val sumOfAllPrizeAmount: Int? = null,
    val startTime: String? = null,
    val solutionData: SolutionData?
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
