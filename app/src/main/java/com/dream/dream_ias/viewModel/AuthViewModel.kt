package com.dream.dream_ias.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import com.dream.dream_ias.repository.AuthRepository
import com.dream.dream_ias.util.Resource
import com.dream.dream_ias.util.WalletManager
import com.google.android.gms.auth.api.Auth
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    // Add flag to prevent multiple simultaneous wallet API calls
    private var isWalletApiCallInProgress = false
    private var lastWalletApiCallTime = 0L
    private val WALLET_API_COOLDOWN = 2000L // 2 seconds cooldown

    private val _userLogin: MutableLiveData<Resource<LoginResponse?>?> = MutableLiveData()
    val userLogin: LiveData<Resource<LoginResponse?>?> get() = _userLogin
    suspend fun login(params: HashMap<String, String>) {
        _userLogin.value = Resource.Loading
        try {
            _userLogin.value = AuthRepository.login(params)
        } catch (e: Exception) {
            Log.e("error", "$e")
        }
    }

    private val _userSignUp: MutableLiveData<Resource<LoginResponse?>?> = MutableLiveData()
    val userSignUp: LiveData<Resource<LoginResponse?>?> get() = _userSignUp
    suspend fun signUp(params: HashMap<String, String>) {
        _userSignUp.value = Resource.Loading
        try {
            _userSignUp.value = AuthRepository.signUp(params)
        } catch (e: Exception) {
            Log.e("error", "$e")
        }
    }

    private val _userDetail: MutableLiveData<Resource<LoginResponse?>?> = MutableLiveData()
    val userDetail: LiveData<Resource<LoginResponse?>?> get() = _userDetail
    suspend fun userDetail(token: String) {
        _userDetail.value = Resource.Loading
        try {
            _userDetail.value = AuthRepository.userDetail(token)
        } catch (e: Exception) {
            Log.e("error", "$e")
        }
    }

    private val _updateUserDetail: MutableLiveData<Resource<LoginResponse?>?> = MutableLiveData()
    val updateUserDetail: LiveData<Resource<LoginResponse?>?> get() = _updateUserDetail
    fun updateUserDetail(token: String, params: HashMap<String, Any>) {
        viewModelScope.launch {
            _updateUserDetail.value = Resource.Loading
            try {
                _updateUserDetail.value = AuthRepository.updateUser(token, params)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _privacyPolicy: MutableLiveData<Resource<PrivacyandPolicyRes?>?> = MutableLiveData()
    val _privacyPolicyList: LiveData<Resource<PrivacyandPolicyRes?>?> get() = _privacyPolicy
    fun _privacyPolicyList(token: String, type: String) {
        viewModelScope.launch {
            _privacyPolicy.value = Resource.Loading
            try {
                _privacyPolicy.value = AuthRepository.privacyPolicy(token, type)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _examCategoryList: MutableLiveData<Resource<ExamNameListRes?>?> = MutableLiveData()
    val _examcategoryList: LiveData<Resource<ExamNameListRes?>?> get() = _examCategoryList
    fun _exam_CategoryList(token: String) {
        viewModelScope.launch {
            _examCategoryList.value = Resource.Loading
            try {
                _examCategoryList.value = AuthRepository.examCategoryList(token)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _faqList: MutableLiveData<Resource<FAQListRes?>?> = MutableLiveData()
    val _faqListLiveData: LiveData<Resource<FAQListRes?>?> get() = _faqList
    fun _faq(token: String) {
        viewModelScope.launch {
            _faqList.value = Resource.Loading
            try {
                _faqList.value = AuthRepository.faqList(token)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _myTestList: MutableLiveData<Resource<MyTestListRes?>?> = MutableLiveData()
    val _myTestLiveData: MutableLiveData<Resource<MyTestListRes?>?> get() = _myTestList
    fun _myTest(token: String, examId: String) {
        viewModelScope.launch {
            _myTestList.value = Resource.Loading
            try {
                _myTestList.value = AuthRepository.myTestList(token, examId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _myTestContestList: MutableLiveData<Resource<TestContestListRes?>?> =
        MutableLiveData()
    val _myTestContestLiveData: MutableLiveData<Resource<TestContestListRes?>?> get() = _myTestContestList
    fun _myTestContest(token: String, testId: String) {
        viewModelScope.launch {
            _myTestContestList.value = Resource.Loading
            try {
                Log.d("API_DEBUG", "Calling myTestContestList API with testId: $testId")
                val result = AuthRepository.myTestContestList(token, testId)
                Log.d("API_DEBUG", "myTestContestList API response: $result")
                _myTestContestList.value = result
            } catch (e: Exception) {
                Log.e("API_DEBUG", "myTestContestList API error: ${e.message}", e)
                _myTestContestList.value = Resource.Failure(e)
            }
        }
    }

    private val _getContestEntryList: MutableLiveData<Resource<CommonRes?>?> = MutableLiveData()
    val _getContestEntryLiveData: MutableLiveData<Resource<CommonRes?>?> get() = _getContestEntryList
    fun _getContestEntry(token: String, params: HashMap<String, Any>) {
        viewModelScope.launch {
            _getContestEntryList.value = Resource.Loading
            try {
                _getContestEntryList.value = AuthRepository.getContestEntry(token, params)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _getMyContestList: MutableLiveData<Resource<MyTestMainFragListRes?>?> =
        MutableLiveData()
    val _getMyContestLiveData: MutableLiveData<Resource<MyTestMainFragListRes?>?> get() = _getMyContestList
    fun _getMyContest(token: String, status: String?, examcategoryId: String, testId: String?) {
        viewModelScope.launch {
            _getMyContestList.value = Resource.Loading
            try {
                _getMyContestList.value =
                    AuthRepository.getMyContest(token, status, examcategoryId, testId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _getMyContestCompletedList: MutableLiveData<Resource<CompletedTestData?>?> =
        MutableLiveData()
    val _getMyContestCompletedLiveData: MutableLiveData<Resource<CompletedTestData?>?> get() = _getMyContestCompletedList
    fun _getMyContestCompleted(token: String, examcategoryId: String) {
        viewModelScope.launch {
            _getMyContestCompletedList.value = Resource.Loading
            try {
                _getMyContestCompletedList.value =
                    AuthRepository.getCompletedTest(token, examcategoryId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _getMyContestCompletedResultList: MutableLiveData<Resource<NewContestResults?>?> =
        MutableLiveData()
    val _getMyContestCompletedResultLiveData: MutableLiveData<Resource<NewContestResults?>?> get() = _getMyContestCompletedResultList
    fun _getMyContestCompletedResult(token: String, contestId: String, testId: String) {
        viewModelScope.launch {
            _getMyContestCompletedResultList.value = Resource.Loading
            try {
                _getMyContestCompletedResultList.value =
                    AuthRepository.getCompletedTestResult(token, contestId, testId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _getMyContestCompletedContestResultList: MutableLiveData<Resource<CompletedTestData?>?> =
        MutableLiveData()
    val _getMyContestCompletedContestResultLiveData: MutableLiveData<Resource<CompletedTestData?>?> get() = _getMyContestCompletedContestResultList
    fun _getMyContestCompletedContestResult(token: String, testID: String) {
        viewModelScope.launch {
            _getMyContestCompletedContestResultList.value = Resource.Loading
            try {
                _getMyContestCompletedContestResultList.value =
                    AuthRepository.getCompletedTestoContestResult(token, testID)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _getlogOut: MutableLiveData<Resource<CommonRes?>?> =
        MutableLiveData()
    val _getLogOutLiveData: MutableLiveData<Resource<CommonRes?>?> get() = _getlogOut
    fun _getLogOut(token: String) {
        viewModelScope.launch {
            _getlogOut.value = Resource.Loading
            try {
                _getlogOut.value = AuthRepository.getLogOut(token)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _deleteAccount: MutableLiveData<Resource<CommonRes?>?> =
        MutableLiveData()
    val deleteAccountResponse: MutableLiveData<Resource<CommonRes?>?> get() = _deleteAccount

    fun deleteAccount(token: String) {
        viewModelScope.launch {
            _deleteAccount.value = Resource.Loading
            try {
                _deleteAccount.value = AuthRepository.deleteAccount(token)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _addAmount: MutableLiveData<Resource<CommonRes?>?> =
        MutableLiveData()
    val _addAmountLiveData: MutableLiveData<Resource<CommonRes?>?> get() = _addAmount
    fun _addAmount(token: String, amount: Int, transId: String, paymentStatus: String) {
        viewModelScope.launch {
            _addAmount.value = Resource.Loading
            try {
                _addAmount.value = AuthRepository.addAmount(token, amount, transId, paymentStatus)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _withDrowAmount: MutableLiveData<Resource<CommonRes?>?> =
        MutableLiveData()
    val _withDrowAmountLiveData: MutableLiveData<Resource<CommonRes?>?> get() = _withDrowAmount
    fun withDrowAmount(token: String, amount: Int, upiId: String) {
        viewModelScope.launch {
            _withDrowAmount.value = Resource.Loading
            try {
                _withDrowAmount.value = AuthRepository.withDrow(token, amount, upiId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _getAmount: MutableLiveData<Resource<GetAmountRes?>?> =
        MutableLiveData()
    val _getAmountLiveData: MutableLiveData<Resource<GetAmountRes?>?> get() = _getAmount

    private val _getWalletByCategory: MutableLiveData<Resource<WalletCategoryRes?>?> =
        MutableLiveData()
    val _getWalletByCategoryLiveData: MutableLiveData<Resource<WalletCategoryRes?>?> get() = _getWalletByCategory
    fun _getAmount(token: String) {
        // Prevent multiple simultaneous calls
        if (isWalletApiCallInProgress) {
            Log.d("WalletAPI", "Wallet API call already in progress, skipping...")
            return
        }

        // Check cooldown period
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastWalletApiCallTime < WALLET_API_COOLDOWN) {
            Log.d("WalletAPI", "Wallet API call within cooldown period, skipping...")
            return
        }

        isWalletApiCallInProgress = true
        lastWalletApiCallTime = currentTime

        viewModelScope.launch {
            _getAmount.value = Resource.Loading
            try {
                Log.d("WalletAPI", "Making wallet API call...")
                val result = AuthRepository.getAmount(token)
                _getAmount.value = result

                Log.d(
                    "WalletAPI",
                    "Wallet API call completed with result: ${result::class.simpleName}"
                )

                // Update WalletManager with the result
                if (result is Resource.Success) {
                    WalletManager.updateWalletData(result.value)
                }
            } catch (e: Exception) {
                Log.e("WalletAPI", "Error in wallet API call: ${e.message}")
                _getAmount.value = Resource.Failure(e)
            } finally {
                isWalletApiCallInProgress = false
            }
        }
    }

    fun _getWalletByCategory(token: String, category: String) {
        viewModelScope.launch {
            _getWalletByCategory.value = Resource.Loading
            try {
                Log.d("WalletAPI", "Making wallet by category API call for: $category")
                val result = AuthRepository.getWalletByCategory(token, category)
                _getWalletByCategory.value = result
                Log.d(
                    "WalletAPI",
                    "Wallet by category API call completed for $category: ${result::class.simpleName}"
                )
            } catch (e: Exception) {
                Log.e(
                    "WalletAPI",
                    "Error in wallet by category API call for $category: ${e.message}"
                )
                _getWalletByCategory.value = Resource.Failure(e)
            }
        }
    }

    private val _detailsQuestion: MutableLiveData<Resource<DetailsQuestionList?>?> =
        MutableLiveData()
    val _detailsQuestionLiveData: MutableLiveData<Resource<DetailsQuestionList?>?> get() = _detailsQuestion
    fun _detailsQuestion(token: String, contestId: String) {
        viewModelScope.launch {
            _detailsQuestion.value = Resource.Loading
            try {
                _detailsQuestion.value = AuthRepository.detailsQuestion(token, contestId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _childLeaderBoard: MutableLiveData<Resource<ChildLeaderBoardList?>?> =
        MutableLiveData()
    val _child_leader_board_liveData: MutableLiveData<Resource<ChildLeaderBoardList?>?> get() = _childLeaderBoard
    fun _childLeaderBoardList(token: String, contestId: String) {
        viewModelScope.launch {
            _childLeaderBoard.value = Resource.Loading
            try {
                _childLeaderBoard.value = AuthRepository.childLeaderBoard(token, contestId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _contestResults: MutableLiveData<Resource<NewContestResults?>?> =
        MutableLiveData()
    val _contestResultsliveData: MutableLiveData<Resource<NewContestResults?>?> get() = _contestResults
    fun _contestResultsList(token: String, contestId: String) {
        viewModelScope.launch {
            _contestResults.value = Resource.Loading
            try {
                _contestResults.value = AuthRepository.contestResults(token, contestId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }


    private val _contestResultsSet: MutableLiveData<Resource<ResultsListRes?>?> =
        MutableLiveData()
    val _contestResultsSetliveData: MutableLiveData<Resource<ResultsListRes?>?> get() = _contestResultsSet
    fun _contestResultsSetList(token: String, contestId: String) {
        viewModelScope.launch {
            _contestResultsSet.value = Resource.Loading
            try {
                _contestResultsSet.value = AuthRepository.contestResultsSet(token, contestId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _practiceTestList: MutableLiveData<Resource<OngoingPracticeTestRes?>?> =
        MutableLiveData()
    val _practiceTestliveData: MutableLiveData<Resource<OngoingPracticeTestRes?>?> get() = _practiceTestList
    fun practiceTestListList(token: String, examId: String, status: String) {
        viewModelScope.launch {
            _practiceTestList.value = Resource.Loading
            try {
                _practiceTestList.value = AuthRepository.practiceTest(token, examId, status)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _practiceCompletedTestList: MutableLiveData<Resource<CompletedPracticeTestRes?>?> =
        MutableLiveData()
    val _practiceCompletedTestliveData: MutableLiveData<Resource<CompletedPracticeTestRes?>?> get() = _practiceCompletedTestList
    fun practiceCompletedTestList(token: String, examId: String) {
        viewModelScope.launch {
            _practiceCompletedTestList.value = Resource.Loading
            try {
                _practiceCompletedTestList.value =
                    AuthRepository.practiceCompletedTest(token, examId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _planList: MutableLiveData<Resource<HomePlanRes?>?> =
        MutableLiveData()
    val _planListliveData: MutableLiveData<Resource<HomePlanRes?>?> get() = _planList
    fun planHomeList(token: String, examId: String) {
        viewModelScope.launch {
            _planList.value = Resource.Loading
            try {
                _planList.value = AuthRepository.planHomeList(token, examId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _planAllAccessList: MutableLiveData<Resource<HomePlanRes?>?> =
        MutableLiveData()
    val _planAllAccessListliveData: MutableLiveData<Resource<HomePlanRes?>?> get() = _planAllAccessList
    fun planAllAccessHomeList(token: String, examName: String) {
        viewModelScope.launch {
            _planAllAccessList.value = Resource.Loading
            try {
                _planAllAccessList.value = AuthRepository.planAllAccessHomeList(token, examName)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _addPlanList: MutableLiveData<Resource<AddPlanHomeRes?>?> =
        MutableLiveData()
    val _addPlanliveData: MutableLiveData<Resource<AddPlanHomeRes?>?> get() = _addPlanList
    fun addPlanHome(
        token: String,
        planId: String,
        subsType: String,
        examId: String,
        amount: Int,
        duration: String,
        validity: Int
    ) {
        viewModelScope.launch {
            _addPlanList.value = Resource.Loading
            try {
                _addPlanList.value = AuthRepository.addPlanHome(
                    token,
                    planId,
                    subsType,
                    examId,
                    amount,
                    duration,
                    validity
                )
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _contestLeaderBoardList: MutableLiveData<Resource<NewLeaderboardModel?>?> =
        MutableLiveData()
    val _contestLeaderBoardliveData: MutableLiveData<Resource<NewLeaderboardModel?>?> get() = _contestLeaderBoardList
    fun contestLeaderBoard(token: String, contestId: String, testId: String) {
        viewModelScope.launch {
            _contestLeaderBoardList.value = Resource.Loading
            try {
                _contestLeaderBoardList.value =
                    AuthRepository.contestLeaderBoard(token, contestId, testId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _subscriptionSideList: MutableLiveData<Resource<SideSubscriptionRes?>?> =
        MutableLiveData()
    val _subscriptionSideliveData: MutableLiveData<Resource<SideSubscriptionRes?>?> get() = _subscriptionSideList
    fun subscriptionSide(token: String, isExpired: Boolean) {
        viewModelScope.launch {
            _subscriptionSideList.value = Resource.Loading
            try {
                _subscriptionSideList.value = AuthRepository.subScriptionSide(token, isExpired)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _practiceDetailList: MutableLiveData<Resource<DetailPracticeTestRes?>?> =
        MutableLiveData()
    val _practiceDetailsliveData: MutableLiveData<Resource<DetailPracticeTestRes?>?> get() = _practiceDetailList
    fun practiceDetails(token: String, questionId: String) {
        viewModelScope.launch {
            _practiceDetailList.value = Resource.Loading
            try {
                _practiceDetailList.value = AuthRepository.practiceDetail(token, questionId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _startTestPractice: MutableLiveData<Resource<StartTestPracticeRes?>?> =
        MutableLiveData()
    val _startTestPracticeliveData: MutableLiveData<Resource<StartTestPracticeRes?>?> get() = _startTestPractice
    fun startTestPractice(token: String, praticeTestId: String, userId: String) {
        viewModelScope.launch {
            _startTestPractice.value = Resource.Loading
            try {
                _startTestPractice.value =
                    AuthRepository.startTestPractice(token, praticeTestId, userId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _saveResponcePractice: MutableLiveData<Resource<SaveReponcePracticeRes?>?> =
        MutableLiveData()
    val _saveResponcePracticeliveData: MutableLiveData<Resource<SaveReponcePracticeRes?>?> get() = _saveResponcePractice
    fun saveResponcePractice(token: String, params: HashMap<String, Any>) {
        viewModelScope.launch {
            _saveResponcePractice.value = Resource.Loading
            try {
                _saveResponcePractice.value =
                    AuthRepository.saveResponcePractice(token, params)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _resultsPractice: MutableLiveData<Resource<ResultsPracticeRes?>?> =
        MutableLiveData()
    val _resultsPracticeliveData: MutableLiveData<Resource<ResultsPracticeRes?>?> get() = _resultsPractice
    fun resultsPractice(token: String, praticeTestId: String) {
        viewModelScope.launch {
            _resultsPractice.value = Resource.Loading
            try {
                _resultsPractice.value =
                    AuthRepository.resultsPractice(token, praticeTestId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _leaderBoardPractice: MutableLiveData<Resource<ContestMainLeaderBoardRes?>?> =
        MutableLiveData()
    val _leaderBoardPracticeliveData: MutableLiveData<Resource<ContestMainLeaderBoardRes?>?> get() = _leaderBoardPractice
    fun leaderBoardPractice(token: String, praticeTestId: String) {
        viewModelScope.launch {
            _leaderBoardPractice.value = Resource.Loading
            try {
                _leaderBoardPractice.value =
                    AuthRepository.leaderBoardPractice(token, praticeTestId)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val sendOtpRes: MutableLiveData<Resource<SendOtpResponse?>?> =
        MutableLiveData()
    val sendOtpliveData: MutableLiveData<Resource<SendOtpResponse?>?> get() = sendOtpRes
    fun sendOtp(phoneNumber: String) {
        viewModelScope.launch {
            sendOtpRes.value = Resource.Loading
            try {
                sendOtpRes.value =
                    AuthRepository.sendOtp(phoneNumber)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }


    fun checkPhone(token: String, phoneNumber: String, handle: (Boolean) -> Unit) {
        viewModelScope.launch {
            val hashMap = hashMapOf<String, Any>()
            hashMap["phoneNumber"] = phoneNumber.toLong()
            val response = AuthRepository.checkPhone(token, hashMap)
            when (response) {
                is Resource.Success -> {
                    handle.invoke(response.value?.exists ?: false)
                }

                else -> handle.invoke(false)
            }
        }
    }


    private val _getAwsCred: MutableLiveData<Resource<AwsCredModel?>?> =
        MutableLiveData()
    val getAwsCred: MutableLiveData<Resource<AwsCredModel?>?> get() = _getAwsCred
    fun getAwsCreds() {
        viewModelScope.launch {
            _getAwsCred.value = Resource.Loading
            try {
                _getAwsCred.value =
                    AuthRepository.getAwsCreds()
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _createOrder: MutableLiveData<Resource<CreateOrderModel?>?> =
        MutableLiveData()
    val createOrder: MutableLiveData<Resource<CreateOrderModel?>?> get() = _createOrder
    fun createOrder(authorization: String, totalAmount: Int) {
        viewModelScope.launch {
            _createOrder.value = Resource.Loading
            try {
                _createOrder.value =
                    AuthRepository.createOrder(authorization, totalAmount)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _createRazorpayXAccount: MutableLiveData<Resource<AddRazorpayXAccount?>?> =
        MutableLiveData()
    val createRazorpayXAccount: MutableLiveData<Resource<AddRazorpayXAccount?>?> get() = _createRazorpayXAccount
    fun createRazorpayXAccount(authorization: String, dataMap: HashMap<String, Any>) {
        viewModelScope.launch {
            _createRazorpayXAccount.value = Resource.Loading
            try {
                _createRazorpayXAccount.value =
                    AuthRepository.createRazorpayXAccount(authorization, dataMap)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }


    private val _verifyPan: MutableLiveData<Resource<PanVerificationResponse?>?> = MutableLiveData()
    val verifyPan: MutableLiveData<Resource<PanVerificationResponse?>?> get() = _verifyPan
    fun verifyPan(body: PanVerificationRequest) {
        viewModelScope.launch {
            _verifyPan.value = Resource.Loading
            try {
                _verifyPan.value =
                    AuthRepository.verifyPan(body)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _verifyBank: MutableLiveData<Resource<BankVerifyResponse?>?> = MutableLiveData()
    val verifyBank: MutableLiveData<Resource<BankVerifyResponse?>?> get() = _verifyBank
    fun verifyBankAccount(body: BanAccountVerificationRequest) {
        viewModelScope.launch {
            _verifyBank.value = Resource.Loading
            try {
                _verifyBank.value =
                    AuthRepository.verifyBankAccount(body)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

    private val _razorpayPayout: MutableLiveData<Resource<RazorpayPayoutModel?>?> =
        MutableLiveData()
    val razorpayPayout: MutableLiveData<Resource<RazorpayPayoutModel?>?> get() = _razorpayPayout
    fun razorpayPayout(authorization: String, dataMap: HashMap<String, Any>) {
        viewModelScope.launch {
            _razorpayPayout.value = Resource.Loading
            try {
                _razorpayPayout.value =
                    AuthRepository.razorpayPayout(authorization, dataMap)
            } catch (e: Exception) {
                Log.e("error", "$e")
            }
        }
    }

}