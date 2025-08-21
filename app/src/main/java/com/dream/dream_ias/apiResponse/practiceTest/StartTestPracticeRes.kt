package com.dream.dream_ias.apiResponse.practiceTest

data class StartTestPracticeRes(
    val status: Int,
    val message: String,
    val data: Data
) {
    data class Data(
        var existingMessage: ExistingMessage?
    ) {
        data class ExistingMessage(
            val userId: String,
            val practiceTestId: String,
            val totalcorrectAnswers: Int,
            val totalIncorrect: Int,
            val totalScore: Double,
            val ranking: Int,
            val prize: Int,
            val negativeMarking: Int,
            val noOfAttempts: Int,
            val isPrizeWinning: Boolean,
            val winningAmount: Int,
            val _id: String,
            val answers: List<Any>,
            val createdAt: String,
            val updatedAt: String,
            val __v: Int
        )
    }
}