package com.dream.dream_ias.apiResponse

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class NewContestResults(
    @SerializedName("data")
    val `data`: ArrayList<ContestResult>?,

    @SerializedName("message")
    val message: String?,

    @SerializedName("status")
    val status: Int?
) : Serializable {

    data class ContestResult(
        @SerializedName("answers")
        val answers: ArrayList<Answer>?,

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

        @SerializedName("noOfAttempts")
        val noOfAttempts: Int?,

        @SerializedName("prize")
        val prize: Double?,

        @SerializedName("ranking")
        val ranking: Int?,

        @SerializedName("testId")
        val testId: String?,

        @SerializedName("totalIncorrect")
        val totalIncorrect: Int?,

        @SerializedName("totalScore")
        val totalScore: Double?,

        @SerializedName("totalCorrectAnswers")
        val totalcorrectAnswers: Int?,
        
        @SerializedName("totalCorrect")
        val totalCorrect: Int?,

        @SerializedName("updatedAt")
        val updatedAt: String?,

        @SerializedName("userId")
        val userId: String?,

        @SerializedName("__v")
        val v: Int?,

        @SerializedName("negativeMarking")
        val negativeMarking: Double?,

        @SerializedName("totalParticipants")
        val totalParticipants: Int?,

        @SerializedName("unAttempts")
        val unAttempts: Int?,

        @SerializedName("participants")
        val participants: Int?,

        @SerializedName("totalUnattempted")
        val totalUnattempted: Int? // Corrected the typo here
    ) : Serializable {

        data class Answer(
            @SerializedName("ans")
            val ans: String?,

            @SerializedName("_id")
            val id: String?,

            @SerializedName("iscorrect")
            val isCorrect: String?,

            @SerializedName("marks")
            val marks: Int?,

            @SerializedName("queAns")
            val queAns: String?,

            @SerializedName("questionEng")
            val question: String?,

            @SerializedName("questionNo")
            val questionNo: Int?,

            @SerializedName("optionsEng")
            val optionsEng: Options, // Using Options as a data class

            @SerializedName("optionsHin")
            val optionsHin: Options // Using Options as a data class
        ) : Serializable {

            data class Options(
                @SerializedName("a")
                val a: String,

                @SerializedName("b")
                val b: String,

                @SerializedName("c")
                val c: String,

                @SerializedName("d")
                val d: String
            ) : Serializable
        }
    }
}
