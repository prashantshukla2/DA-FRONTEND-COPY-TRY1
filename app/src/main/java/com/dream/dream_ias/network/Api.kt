package com.dream.dream_ias.network

import com.dream.dream_ias.BuildConfig
import com.dream.dream_ias.activity.kycDocument.BanAccountVerificationRequest
import com.dream.dream_ias.activity.kycDocument.PanVerificationRequest
import com.dream.dream_ias.apiResponse.*
import com.dream.dream_ias.apiResponse.leaderBoard.ChildLeaderBoardList
import com.dream.dream_ias.apiResponse.leaderBoard.ContestMainLeaderBoardRes
import com.dream.dream_ias.apiResponse.leaderBoard.NewLeaderboardModel
import com.dream.dream_ias.apiResponse.plan.AddPlanHomeRes
import com.dream.dream_ias.apiResponse.plan.HomePlanRes
import com.dream.dream_ias.apiResponse.plan.SideSubscriptionRes
import com.dream.dream_ias.apiResponse.practiceTest.*
import com.dream.dream_ias.apiResponse.razorpay.RazorPayPostModel
import com.dream.dream_ias.apiResponse.razorpay.RazorPayValidationRes
import com.dream.dream_ias.apiResponse.razorpay.RazorpayPayoutModel
import com.dream.dream_ias.apiResponse.results.ResultsListRes
import com.dream.dream_ias.model.CompletedTestData
import com.dream.dream_ias.model.ContestData
import com.dream.dream_ias.model.CreateOrderModel
import com.dream.dream_ias.model.kycModel.BankVerifyResponse
import com.dream.dream_ias.model.kycModel.PanVerificationResponse
import com.dream.dream_ias.model.razorpayxModel.AddRazorpayXAccount
import com.dream.dream_ias.util.Constants
import retrofit2.Response
import retrofit2.http.*

interface Api {

//    @POST("home")
//    suspend fun getHome(): Response<String>

    @POST(Constants.LOGIN)
    suspend fun login(@Body data: HashMap<String, String>): Response<LoginResponse?>

    @POST(Constants.SIGNUP)
    suspend fun signUp(@Body data: HashMap<String, String>): Response<LoginResponse?>//SignUpResponse this resoponse change for testing

    @POST(Constants.UPDATE_PROFILE)
    suspend fun updateUserDetail(
        @Header("Authorization") auth: String,
        @Body data: HashMap<String, Any>
    ): Response<LoginResponse?>

    @POST(Constants.DELETE)
    suspend fun deleteAccount(
        @Header("Authorization") auth: String
    ): Response<CommonRes?>

    @GET(Constants.LIST)
    suspend fun getUserDetail(
        @Header("Authorization") auth: String
    ): Response<LoginResponse?>

    @GET(Constants.STATIC_CONTENT)
    suspend fun getstatiContent(
        @Header("Authorization") auth: String,
        @Query("type") type: String
    ): Response<PrivacyandPolicyRes?>

    @GET(Constants.EXAM_CATEGORY_LIST)
    suspend fun getExamCategoryList(
        @Header("Authorization") auth: String,
    ): Response<ExamNameListRes?>

    @GET(Constants.FAQ_LIST)
    suspend fun getFaqList(
        @Header("Authorization") auth: String,
    ): Response<FAQListRes?>

    @GET(Constants.TEST_LIST)
    suspend fun getTestList(
        @Header("Authorization") auth: String,
        @Query("examId") examId: String
    ): Response<MyTestListRes?>

    @GET(Constants.TEST_CONTEST)
    suspend fun getTestConyesyList(
        @Header("Authorization") auth: String,
        @Query("testId") testId: String
    ): Response<TestContestListRes?>

    @POST(Constants.CONTEST_ENTRY)
    suspend fun getContestEntryList(
        @Header("Authorization") auth: String,
        @Body data: HashMap<String, Any>
    ): Response<CommonRes?>

    @GET(Constants.LOGOUT)
    suspend fun logOut(
        @Header("Authorization") auth: String
    ): Response<CommonRes?>

    @GET(Constants.MYCONTEST)
    suspend fun getMyContestList(
        @Header("Authorization") auth: String,
        @Query("status") status: String?,
        @Query("examcategoryId") examcategoryId: String,
        @Query("testId") testId: String?
    ): Response<MyTestMainFragListRes?>

    @GET("user/contest/completed_test_list")
    suspend fun getCompletedTest(
        @Header("Authorization") auth: String,
        @Query("examId") examcategoryId: String
    ):Response<CompletedTestData>

    @GET("user/contest/test_contest_result")
    suspend fun getCompletedTestResult(
        @Header("Authorization") auth: String,
        @Query("contestId") contestId: String,
        @Query("testId") testId: String
    ):Response<NewContestResults>


    @GET("user/contest/test_contest_list")
    suspend fun getCompletedContestResultList(
        @Header("Authorization") auth: String,
        @Query("testId") testId: String
    ):Response<CompletedTestData>

    @POST(Constants.ADD_AMOUNT)
    @FormUrlEncoded
    suspend fun addAmount(
        @Header("Authorization") auth: String,
        @Field("amount") amount: Int,
        @Field("trasnId") trasnId: String,
        @Field("paymentStatus") paymentStatus: String,
    ): Response<CommonRes?>

    @POST(Constants.CHECK_ACCOUNT)
    suspend fun checkPhone(
        @Header("Authorization") auth: String,
        @Body hashMap: HashMap<String, Any>
    ): Response<CheckPhoneResponse?>

    @POST(Constants.WITHDRAW)
    @FormUrlEncoded
    suspend fun withDrowAmount(
        @Header("Authorization") auth: String,
        @Field("amount") amount: Int,
        @Field("upiId") upiId: String
    ): Response<CommonRes?>

    @GET(Constants.AMOUNT)
    suspend fun getAmount(
        @Header("Authorization") auth: String,

        ): Response<GetAmountRes?>

    @GET(Constants.WALLET_BY_CATEGORY)
    suspend fun getWalletByCategory(
        @Header("Authorization") auth: String,
        @Query("category") category: String
    ): Response<WalletCategoryRes?>

    @GET(Constants.DETAILS)
    suspend fun detailsQuestion(
        @Header("Authorization") auth: String,
        @Query("contestId") contestId: String
    ): Response<DetailsQuestionList?>

    @GET(Constants.CHILD_LEADER_BOARD)
    suspend fun childLeaderBoard(
        @Header("Authorization") auth: String,
        @Query("contestId") contestId: String
    ): Response<ChildLeaderBoardList?>

    @GET(Constants.CONTEST_RESULTS)
    suspend fun contestResults(
        @Header("Authorization") auth: String,
        @Query("contestId") contestId: String
    ): Response<NewContestResults?>

    @POST(Constants.CONTEST_RESULTS_SET)
    suspend fun contestResultsSet(
        @Header("Authorization") auth: String,
        @Query("contestId") contestId: String
    ): Response<ResultsListRes?>

    @GET(Constants.PRACTICE_LIST)
    suspend fun practiceList(
        @Header("Authorization") auth: String,
        @Query("examId") examId: String,
        @Query("status") status: String
    ): Response<OngoingPracticeTestRes?>

    @GET(Constants.PRACTICE_COMPLETED)
    suspend fun practiceCompletedList(
        @Header("Authorization") auth: String,
        @Query("examId") examId: String
    ): Response<CompletedPracticeTestRes?>

    @GET(Constants.PLAN_LIST)
    suspend fun planList(
        @Header("Authorization") auth: String,
        @Query("examId") examId: String
    ): Response<HomePlanRes?>

    @GET(Constants.PLAN_LIST)
    suspend fun planAllAccessList(
        @Header("Authorization") auth: String,
        @Query("examName") examName: String
    ): Response<HomePlanRes?>

    @POST(Constants.ADD_PLAN)
    @FormUrlEncoded
    suspend fun addPlan(
        @Header("Authorization") auth: String,
        @Field("planId") planId: String,
        @Field("subsType") subsType: String,
        @Field("examId") examId: String,
        @Field("amount") amount: Int,
        @Field("duration") duration: String,
        @Field("validity") validity: Int
    ): Response<AddPlanHomeRes?>

    @GET(Constants.CONTEST_LEADER_BOARD)
    suspend fun contestLeadboardList(
        @Header("Authorization") auth: String,
        @Query("contestId") contestId: String,
        @Query("testId") testId: String
    ): Response<NewLeaderboardModel?>

    @GET(Constants.SUB)
    suspend fun subscriptionSideList(
        @Header("Authorization") auth: String,
        @Query("isExpired") isExpired: Boolean
    ): Response<SideSubscriptionRes?>

    @GET(Constants.PRACTICE_DETAIL)
    suspend fun practiceDetail(
        @Header("Authorization") auth: String,
        @Query("questionId") questionId: String
    ): Response<DetailPracticeTestRes?>

    @POST(Constants.PRACTICE_START)
    @FormUrlEncoded
    suspend fun startTestPractice(
        @Header("Authorization") auth: String,
        @Field("praticeTestId") praticeTestId: String,
        @Field("userId") userId: String
    ): Response<StartTestPracticeRes?>

    @POST(Constants.SAVE_RESPONSE)
    suspend fun saveResoncePractice(
        @Header("Authorization") auth: String,
        @Body data: HashMap<String, Any>
    ): Response<SaveReponcePracticeRes?>

    @GET(Constants.PRACTICE_RESULT)
    suspend fun resultsPractice(
        @Header("Authorization") auth: String,
        @Query("praticeTestId") praticeTestId: String
    ): Response<ResultsPracticeRes?>

    @GET(Constants.PRACTICE_LEARDER_BOARD)
    suspend fun practcieLeadboardList(
        @Header("Authorization") auth: String,
        @Query("praticeTestId") praticeTestId: String
    ): Response<ContestMainLeaderBoardRes?>

    @POST(Constants.SEND_OTP)
    suspend fun sendOtp(
        @Query("phoneNumber") phoneNumber: String
    ): Response<SendOtpResponse?>


    @GET(Constants.AWS_CREDS)
    suspend fun getAwsCreds(): Response<AwsCredModel?>

    @POST(Constants.CREATE_ORDER)
    @FormUrlEncoded
    suspend fun createOrder(
        @Header("Authorization") Authorization: String,
        @Field("totalAmount") totalAmount: Int
    ): Response<CreateOrderModel?>

    @Headers(
        "Content-Type: application/json",
        "app-id: ${BuildConfig.ZOOP_APP_ID}",
        "api-key: ${BuildConfig.ZOOP_API_KEY}"
    )
    @POST(Constants.ZOOM_ONE_PAN_VERIFY)
    suspend fun verifyPan(
        @Body request: PanVerificationRequest
    ): Response<PanVerificationResponse>


    @Headers(
        "Content-Type: application/json",
        "app-id: ${BuildConfig.ZOOP_APP_ID}",
        "api-key: ${BuildConfig.ZOOP_API_KEY}"
    )
    @POST(Constants.ZOOM_ONE_BANK_ACCOUNT_VERIFY)
    suspend fun verifyBankAccount(
        @Body request: BanAccountVerificationRequest): Response<BankVerifyResponse>


    @POST(Constants.CREATE_RAZORPAYX_ACCOUNT)
    suspend fun createRazorpayXAccount(
        @Header("Authorization") Authorization: String,
        @Body data: HashMap<String, Any>
    ): Response<AddRazorpayXAccount?>

    @POST(Constants.RAZORPAY_PAYOUT)
    suspend fun razorpayPayout(
        @Header("Authorization") Authorization: String,
        @Body data: HashMap<String, Any>
    ): Response<RazorpayPayoutModel?>



}

