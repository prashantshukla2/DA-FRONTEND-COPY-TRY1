package com.dream.dream_ias.repository

import com.dream.dream_ias.activity.kycDocument.BanAccountVerificationRequest
import com.dream.dream_ias.activity.kycDocument.PanVerificationRequest
import com.dream.dream_ias.apiResponse.razorpay.RazorPayPostModel
import com.dream.dream_ias.apiResponse.razorpay.RazorPayValidationRes
import com.dream.dream_ias.apiResponse.WalletCategoryRes
import com.dream.dream_ias.base.BaseRepository
import com.dream.dream_ias.network.RazorPayRestClient
import com.dream.dream_ias.network.RestClient
import com.dream.dream_ias.network.RestClientForKyc
import com.dream.dream_ias.util.Resource
import okhttp3.RequestBody
import android.util.Log

object AuthRepository : BaseRepository() {

    suspend fun login(params: HashMap<String, String>) =
        RestClient().getApi().login(params).intoSafe()

    /* suspend fun signUp(params: HashMap<String,String>) = safeApiCall {
         RestClient().getApi().signUp(params)
     }*/
    suspend fun signUp(params: HashMap<String, String>) =
        RestClient().getApi().signUp(params).intoSafe()


    //    suspend fun userDetail(token: String) = safeApiCall {
//        RestClient().getApi().getUserDetail(token)
//    }
    suspend fun userDetail(token: String) = RestClient().getApi().getUserDetail(token).intoSafe()

    /*suspend fun updateUser(token: String, params: HashMap<String, String>) = safeApiCall {
        RestClient().getApi().updateUserDetail(token, params)
    }*/
    suspend fun updateUser(token: String, params: HashMap<String, Any>) =
        RestClient().getApi().updateUserDetail(token, params).intoSafe()

    suspend fun privacyPolicy(token: String, type: String) =
        RestClient().getApi().getstatiContent(token, type).intoSafe()

    suspend fun examCategoryList(token: String) =
        RestClient().getApi().getExamCategoryList(token).intoSafe()

    suspend fun faqList(token: String) = RestClient().getApi().getFaqList(token).intoSafe()
    suspend fun myTestList(token: String, examId: String) =
        RestClient().getApi().getTestList(token, examId).intoSafe()

    suspend fun myTestContestList(token: String, testId: String) =
        RestClient().getApi().getTestConyesyList(token, testId).intoSafe()

    suspend fun getContestEntry(token: String, params: HashMap<String, Any>) =
        RestClient().getApi().getContestEntryList(token, params).intoSafe()

    suspend fun getMyContest(
        token: String,
        status: String?,
        examcategoryId: String,
        testId: String?
    ) = RestClient().getApi().getMyContestList(token, status, examcategoryId, testId).intoSafe()

    suspend fun getCompletedTest(
        token: String,
        examcategoryId: String
    ) = RestClient().getApi().getCompletedTest(token, examcategoryId).intoSafe()

    suspend fun getCompletedTestResult(
        token: String,
        contestId: String,
        testId: String
    ) = RestClient().getApi().getCompletedTestResult(token, contestId, testId).intoSafe().also {
        Log.d("API_DEBUG", "=== Repository: getCompletedTestResult called ===")
        Log.d("API_DEBUG", "Token: ${token.take(10)}...")
        Log.d("API_DEBUG", "ContestId: $contestId")
        Log.d("API_DEBUG", "TestId: $testId")
        Log.d("API_DEBUG", "Parameter validation:")
        Log.d("API_DEBUG", "  - Token is empty: ${token.isEmpty()}")
        Log.d("API_DEBUG", "  - ContestId is empty: ${contestId.isEmpty()}")
        Log.d("API_DEBUG", "  - TestId is empty: ${testId.isEmpty()}")
        Log.d("API_DEBUG", "  - ContestId is null: ${contestId == "null"}")
        Log.d("API_DEBUG", "  - TestId is null: ${testId == "null"}")
        Log.d("API_DEBUG", "=== Repository: Calling API with parameters ===")
    }

    suspend fun getCompletedTestoContestResult(
        token: String,
        testId: String
    ) = RestClient().getApi().getCompletedContestResultList(token, testId).intoSafe()


    suspend fun getLogOut(token: String) = RestClient().getApi().logOut(token).intoSafe()
    suspend fun deleteAccount(token: String) = RestClient().getApi().deleteAccount(token).intoSafe()

    suspend fun addAmount(token: String, amount: Int, transId: String, paymentStatus: String) =
        RestClient().getApi().addAmount(token, amount, transId, paymentStatus).intoSafe()

    suspend fun withDrow(token: String, amount: Int, upiId: String) =
        RestClient().getApi().withDrowAmount(token, amount, upiId).intoSafe()

    suspend fun getAmount(token: String) = RestClient().getApi().getAmount(token).intoSafe()
    suspend fun getWalletByCategory(token: String, category: String): Resource<WalletCategoryRes?> {
        return try {
            val response = RestClient().getApi().getWalletByCategory(token, category)
            if (response.isSuccessful) {
                Resource.Success(response.body())
            } else {
                Resource.Failure(Exception("API Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Resource.Failure(e)
        }
    }

    suspend fun detailsQuestion(token: String, contestId: String) =
        RestClient().getApi().detailsQuestion(token, contestId).intoSafe()

    suspend fun childLeaderBoard(token: String, contestId: String) =
        RestClient().getApi().childLeaderBoard(token, contestId).intoSafe()

    suspend fun contestResults(token: String, contestId: String) =
        RestClient().getApi().contestResults(token, contestId).intoSafe()

    suspend fun contestResultsSet(token: String, contestId: String) =
        RestClient().getApi().contestResultsSet(token, contestId).intoSafe()

    suspend fun practiceTest(token: String, examId: String, status: String) =
        RestClient().getApi().practiceList(token, examId, status).intoSafe()

    suspend fun practiceCompletedTest(token: String, examId: String) =
        RestClient().getApi().practiceCompletedList(token, examId).intoSafe()

    suspend fun planHomeList(token: String, examId: String) =
        RestClient().getApi().planList(token, examId).intoSafe()

    suspend fun planAllAccessHomeList(token: String, examName: String) =
        RestClient().getApi().planAllAccessList(token, examName).intoSafe()

    suspend fun addPlanHome(
        token: String,
        planId: String,
        subsType: String,
        examId: String,
        amount: Int,
        duration: String,
        validity: Int
    ) =
        RestClient().getApi().addPlan(token, planId, subsType, examId, amount, duration, validity)
            .intoSafe()

    suspend fun contestLeaderBoard(token: String, contestId: String, testId: String) =
        RestClient().getApi().contestLeadboardList(token, contestId, testId).intoSafe()

    suspend fun subScriptionSide(token: String, isExpired: Boolean) =
        RestClient().getApi().subscriptionSideList(token, isExpired).intoSafe()

    suspend fun practiceDetail(token: String, questionId: String) =
        RestClient().getApi().practiceDetail(token, questionId).intoSafe()

    suspend fun startTestPractice(token: String, praticeTestId: String, userId: String) =
        RestClient().getApi().startTestPractice(token, praticeTestId, userId).intoSafe()

    suspend fun saveResponcePractice(token: String, params: HashMap<String, Any>) =
        RestClient().getApi().saveResoncePractice(token, params).intoSafe()

    suspend fun resultsPractice(token: String, praticeTestId: String) =
        RestClient().getApi().resultsPractice(token, praticeTestId).intoSafe()

    suspend fun leaderBoardPractice(token: String, praticeTestId: String) =
        RestClient().getApi().practcieLeadboardList(token, praticeTestId).intoSafe()

    suspend fun sendOtp(phoneNumber: String) =
        RestClient().getApi().sendOtp(phoneNumber).intoSafe()

    suspend fun checkPhone(token: String, hashMap: HashMap<String, Any>) =
        RestClient().getApi().checkPhone(token, hashMap).intoSafe()

    suspend fun getAwsCreds() =
        RestClient().getApi().getAwsCreds().intoSafe()

    suspend fun createOrder(authorization: String, totalAmount: Int) =
        RestClient().getApi().createOrder(authorization, totalAmount).intoSafe()

    suspend fun createRazorpayXAccount(authorization: String, dataMap: HashMap<String, Any>) =
        RestClient().getApi().createRazorpayXAccount(authorization, dataMap).intoSafe()


    suspend fun verifyPan(body: PanVerificationRequest) =
        RestClientForKyc().getPanApi().verifyPan(body).intoSafe()

    suspend fun verifyBankAccount(body: BanAccountVerificationRequest) =
        RestClientForKyc().getPanApi().verifyBankAccount(body).intoSafe()

    suspend fun razorpayPayout(authorization: String, dataMap: HashMap<String, Any>) =
        RestClient().getApi().razorpayPayout(authorization, dataMap).intoSafe()


}