package com.dream.dream_ias.apiResponse

data class TestContestListRes(
    var `data`: Data?,
    var message: String?,
    var status: Int?
):java.io.Serializable {
    data class Data(
        var result: ArrayList<Result>?,
        var SumofAlltotalPrizeAmount:Double?
    ):java.io.Serializable {
        data class Result(
            var Guide1: ArrayList<Guide>?,
            var Instructions: String?,
            var __v: Int?,
            var _id: String?,
            var addedId: String?,
            var configureGuide: ArrayList<ConfigureGuide>?,
            var contestCount: Int?,
            var contestNo: String?,
            var conteststartTime: String?,
            var contestStatus: String?,
            var createdAt: String?,
            var crosscutOff: ArrayList<CrosscutOff>?,
            var cutofMarks: Int?,
            var dreamCandidateAmount: Int?,
            var dreamCandidatePrizeAmount : String?,
            var cutoffMarks: List<CutoffMark>?,
            var entryFee: EntryFee?,
            var examCategory: String?,
            var examId: String?,
            var instruction: String?,
            var isActive: Boolean?,
            var isDeleted: Boolean?,
            var liveStreaming: String?,
            var liveStreamingLink: String?,
            var maxRank: Int?,
            var minRank: Int?,
            var prizeAmount: String?,
            var prizeType: String?,
            var quesPaperId: String?,
            var rangeAmount: ArrayList<RangeAmount>?,
            var prizeRanges: ArrayList<PrizeRange>?,
            var repeatContestDaily: String?,
            var spots: Spots?,
            var studentEntrySpotsNo: Int?,
            var hasUserEntered: Boolean?,
            var conteststartTimeEpoch: Long?,
            var totalPrizeAmount: Int?,
            var isCancelled: Boolean?,
            var includeDreamCandidate: Boolean?,
            var mixedCrossCutoff: Any?,
            var testDuration: String?,
            var testId: String?,
            var testStartTime: Int?,
            var startDate:String?,
            var testSubTitle: String?,
            var testTitle: String?,
            var totalMarks: String?,
            var totalQuestion: String?,
            var questions: Int?,
            var duration: String?,
            var updatedAt: String?,
            var testData :TestData,
            var SumofAlltotalPrizeAmount: Int?

        ):java.io.Serializable {
            data class Guide(
                var _id: String?
            ) : java.io.Serializable

            data class ConfigureGuide(
                var _id: String?,
                var paragraph: String?,
                var title: String?
            ) : java.io.Serializable

            data class PrizeRange(
                val lowerRange: Int,
                val higherRange: Int,
                val sameAsLowerRange: Boolean,
                val prizeAmount: Int,
                val _id: String
            ):java.io.Serializable

            data class CrosscutOff(
                var _id: String?,
                var candidateAmount: Int?,
                var cutoffMarks: Int?,
                var prizeAmount: Int?
            ) : java.io.Serializable

            data class EntryFee(
                var discount: Int?,
                var entryFee: Int?,
                var noEntryFee: String?
            ):java.io.Serializable

            data class RangeAmount(
                var _id: String?,
                var amount: Int?,
                var higerRange: Int?,
                var lowerRange: Int?
            ):java.io.Serializable

            data class Spots(
                var openToAll: String?,
                var totalNoOfSpots: Int?
            ):java.io.Serializable

            data class CutoffMark(
                val CutoffMarks: Int?,
                val prizeAmount: Int?,
                val _id: String
            ):java.io.Serializable

            data class TestData(
                val _id: String,
                val addedId: String,
                val examId: String,
                val testNo: String,
                val testTitle: String,
                val testsubTitle: String,
                val duration: String,
                val questions: Int,
                val totalMarks: Int,
                val startDate: String,
                val teststartTime: String,
                val conteststartTime: String,
                val repeat: String,
                val instructions: String,
                val configureGuide: List<ConfigureGuide>,
                val negativeMarks: Int,
                val addedContest: Int,
                val contestIsadded: Boolean,
                val contestStatus: String,
                val practiceStatus: String,
                val isActive: Boolean,
                val isDeleted: Boolean,
                val createdAt: String,
                val updatedAt: String,
                val __v: Int
            ):java.io.Serializable
        }
    }
}