package com.dream.dream_ias.activity.results

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.activity.HomeActivity
import com.dream.dream_ias.activity.leaderBoard.LeaderBoardActivity
import com.dream.dream_ias.activity.solution.SolutionForContestActivity
import com.dream.dream_ias.activity.viewAnalysis.ViewAnalysisActivity
import com.dream.dream_ias.adapter.results.ResultsAdapter
import com.dream.dream_ias.apiResponse.NewContestResults
import com.dream.dream_ias.apiResponse.practiceTest.ResultsPracticeRes
import com.dream.dream_ias.databinding.ActivityResultsBinding
import com.dream.dream_ias.model.Contest
import com.dream.dream_ias.model.Contestt
import com.dream.dream_ias.model.ResultsModel
import com.dream.dream_ias.util.*
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.viewModel.AuthViewModel
import com.google.android.material.tabs.TabLayout

class ResultsActivity : BaseActivity<ActivityResultsBinding>() {
    private var list = ArrayList<ResultsModel>()
    private var listanswer = ArrayList<NewContestResults.ContestResult.Answer>()
    private var listPracticeAnswer = ArrayList<ResultsPracticeRes.Data.Result.Answer>()
    private var from: String = ""
    private var contestId = ""
    private var testId = ""
    private var hasWonAnyContest = false
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }
    var builder: ScreenAnimation? = null
    private var pollingHandler: Handler? = null
    private var pollingRunnable: Runnable? = null
    private val pollingInterval = 10_000L // 10 sec
    private var isPollingScheduled = false
    private var reviewingDialog: Dialog? = null
    private var pdf = ""
    private var solLink = ""


    override fun getLayout(): ActivityResultsBinding {
        return ActivityResultsBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            builder = ScreenAnimation.get()
            startViewGroupAnimation()
            initView()
            listener()
            observer()
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)

        }
    }

    private fun initView() {
        testId = intent.getStringExtra("testId") ?: ""
        binding.toolbar.tvTittle.text = "Result"
        from = intent.getStringExtra(FROM) ?: ""
        println("=======reeee$from  ----" + testId)
        when (from) {
            PRACTICE_TEST -> {
                binding.btnViewLeaderBoard.visibility = View.VISIBLE
                binding.tvViewAnalysis.visibility = View.GONE
                practiceResults()
            }

            else -> {
                binding.btnViewLeaderBoard.visibility = View.VISIBLE
                binding.tvViewAnalysis.visibility = View.VISIBLE
                contestResults()
            }
        }

    }

    private fun contestResults() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
//        viewModel._contestResultsSetList(token, App.app.prefManager.contestId)
        Log.d(TAG, "contestResults: " + App.app.prefManager.testId)
        viewModel._getMyContestCompletedContestResult(token, testId)
    }

    private fun practiceResults() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel.resultsPractice(token, testId)
    }

    @SuppressLint("SetTextI18n")
    private fun observer() {
        /*viewModel._contestResultsSetliveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Log.d("TAG", "observer: Loading")
                    Loaders.show(this)
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {

                    } else {
                        Loaders.hide()
                        CommonUtil.showSnackBar(
                            this, it.value?.message.toString(), android.R.color.holo_red_light
                        )
                    }
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                is Resource.Error -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        this,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        this, "Something Went Wrong", android.R.color.holo_red_light
                    )
                }
            }
        }*/
        viewModel._contestResultsliveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Log.d("TAG", "observer: Loading")
                    Loaders.show(this)
                }

                is Resource.Success -> {
                    Loaders.hide()
                    Log.d("RESULTS_DEBUG", "=== RAW API RESPONSE ===")
                    Log.d("RESULTS_DEBUG", "Full response: $it")
                    Log.d("RESULTS_DEBUG", "Response value: ${it.value}")
                    try {
                        if (it.value?.status == Constants.SUCCESS) {
                            listanswer.clear()
                            listanswer.addAll(it.value.data?.get(0)?.answers!!)/* list.clear()
                         list.addAll(it.value.data?.result!!)*/
                            binding.rcy.layoutManager = GridLayoutManager(this, 2)
                            // Log the calculation for unattempted questions
                            val totalAnswers = it.value.data?.get(0)?.answers?.size ?: 0
                            val noOfAttempts = it.value.data?.get(0)?.noOfAttempts ?: 0
                            val calculatedUnattempted = totalAnswers - noOfAttempts
                            val totalUnattemptedFromAPI = it.value.data?.get(0)?.totalUnattempted

                            Log.d(
                                "TOTAL_UNATTEMPTED_CALCULATION",
                                "=== TOTAL UNATTEMPTED CALCULATION DEBUG ==="
                            )
                            Log.d("TOTAL_UNATTEMPTED_CALCULATION", "Total answers: $totalAnswers")
                            Log.d("TOTAL_UNATTEMPTED_CALCULATION", "noOfAttempts: $noOfAttempts")
                            Log.d(
                                "TOTAL_UNATTEMPTED_CALCULATION",
                                "Calculated unattempted: $calculatedUnattempted"
                            )
                            Log.d(
                                "TOTAL_UNATTEMPTED_CALCULATION",
                                "totalUnattempted from API: $totalUnattemptedFromAPI"
                            )
                            Log.d(
                                "TOTAL_UNATTEMPTED_CALCULATION",
                                "Do they match? ${calculatedUnattempted == totalUnattemptedFromAPI}"
                            )
                            Log.d(
                                "TOTAL_UNATTEMPTED_CALCULATION",
                                "=== TOTAL UNATTEMPTED CALCULATION DEBUG END ==="
                            )

                            binding.rcy.adapter = ResultsAdapter(
                                this, prepareList(
                                    it.value.data?.get(0)?.totalCorrectAnswers ?: 0.also {
                                        Log.d("RESULTS_DEBUG", "ResultsAdapter correctAnswers: $it")
                                    },
                                    it.value.data?.get(0)?.totalIncorrect ?: 0,
                                    totalUnattemptedFromAPI ?: 0,
                                    it.value.data?.get(0)?.answers?.size ?: 0,
                                    it.value.data?.get(0)?.totalScore ?: 0.0,
                                    "%.2f".format(it.value.data?.get(0)?.negativeMarking ?: 0.0)
                                        .toDouble()
                                )
                            )
                            binding.textView601.text =
                                "You won! : ₹ ${it.value.data?.get(0)?.prize ?: 0.0}"
                            binding.textView60.text =
                                "${it.value.data?.get(0)?.ranking ?: 0} out of ${
                                    it.value.data?.get(
                                        0
                                    )?.totalParticipants ?: 0
                                } participants"
                            it.value.data?.let { result ->
                                if (result[0].isPrizeWinning == true) {
                                    builder?.add(
                                        AnimationInfo(
                                            binding.layWhooo, AnimationType.FROM_BOTTOM
                                        )
                                    )
                                    binding.layWhooo.visibility = View.VISIBLE
                                } else {
                                    builder?.add(
                                        AnimationInfo(
                                            binding.layAhh, AnimationType.FROM_BOTTOM
                                        )
                                    )
                                    binding.layAhh.visibility = View.VISIBLE
                                }
                            }

//                       binding.tabLayout.removeAllTabs()
//                        it.value.data?.get(0)?.answers?.forEachIndexed { index, answer ->
//                            val tab = binding.tabLayout.newTab().setText("Answer ${index + 1}") // You can set a custom title or use answer text
//                            binding.tabLayout.addTab(tab)
//                        }


                            /* adapter = LeaderboardTestFragment.LeaderBoardAdapter()
                         binding.rcy.adapter = adapter
                         adapter.set(list)
                         binding.tvContestantCount.text = "All Contestants (${list.size})"*/

                        } else {
                            Loaders.hide()
                            CommonUtil.showSnackBar(
                                this, it.value?.message.toString(), android.R.color.holo_red_light
                            )
                        }
                    } catch (e: java.lang.Exception) {
                        Loaders.hide()

                    }
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    Log.e("API_DEBUG", "=== ResultsActivity: API Failure Response ===")
                    Log.e("API_DEBUG", "Failure throwable: ${it.throwable}")
                    Log.e("API_DEBUG", "Failure message: ${it.throwable?.message}")
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                is Resource.Error -> {
                    Loaders.hide()
                    Log.e("API_DEBUG", "=== ResultsActivity: API Error Response ===")
                    Log.e("API_DEBUG", "Error throwable: ${it.throwable}")
                    Log.e("API_DEBUG", "Error message: ${it.throwable?.getError(this)?.message}")
                    CommonUtil.showSnackBar(
                        this,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        this, "Something Went Wrong", android.R.color.holo_red_light
                    )
                }
            }
        }

        viewModel._getMyContestCompletedResultLiveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Log.d("TAG", "observer: Loading")
                    Loaders.show(this)
                }

                is Resource.Success -> {
                    Loaders.hide()
                    stopPolling()
                    Log.d("API_DEBUG", "=== ResultsActivity: API Success Response ===")
                    Log.d("API_DEBUG", "Response status: ${it.value?.status}")
                    Log.d("API_DEBUG", "Response message: ${it.value?.message}")
                    Log.d("API_DEBUG", "Data size: ${it.value?.data?.size}")
                    it.value?.data?.get(0)?.let { contestResult ->
                        Log.d("API_DEBUG", "First contest result:")
                        Log.d("API_DEBUG", "  - ContestId: ${contestResult.contestId}")
                        Log.d("API_DEBUG", "  - TestId: ${contestResult.testId}")
                        Log.d("API_DEBUG", "  - TotalScore: ${contestResult.totalScore}")
                        Log.d("API_DEBUG", "  - Ranking: ${contestResult.ranking}")
                        Log.d("API_DEBUG", "  - Prize: ${contestResult.prize}")
                        Log.d("API_DEBUG", "  - IsPrizeWinning: ${contestResult.isPrizeWinning}")
                    }
                    try {
                        listanswer.clear()
                        it.value?.data?.get(0)?.answers?.let { it1 -> listanswer.addAll(it1) }
                        Log.e(TAG, "observer: TestList" + listanswer)
                        Log.e(TAG, "observer: TestList" + it.value?.data?.get(0)?.answers)
                        Log.d("RESULTS_DEBUG", "=== RESULTS DEBUG START ===")
                        Log.d("RESULTS_DEBUG", "API Response Status: ${it.value?.status}")
                        Log.d("RESULTS_DEBUG", "API Response Message: ${it.value?.message}")
                        Log.d("RESULTS_DEBUG", "Data array size: ${it.value?.data?.size}")
                        Log.d("RESULTS_DEBUG", "First data object: ${it.value?.data?.get(0)}")
                        Log.d(
                            "RESULTS_DEBUG",
                            "totalcorrectAnswers: ${it.value?.data?.get(0)?.totalCorrectAnswers}"
                        )
                        Log.d(
                            "RESULTS_DEBUG",
                            "totalcorrectAnswers type: ${it.value?.data?.get(0)?.totalCorrectAnswers?.javaClass}"
                        )
                        Log.d(
                            "RESULTS_DEBUG",
                            "totalIncorrect: ${it.value?.data?.get(0)?.totalIncorrect}"
                        )
                        Log.d("RESULTS_DEBUG", "totalScore: ${it.value?.data?.get(0)?.totalScore}")
                        Log.d("RESULTS_DEBUG", "ranking: ${it.value?.data?.get(0)?.ranking}")
                        Log.d("RESULTS_DEBUG", "=== RESULTS DEBUG END ===")
                        val correctAnswersValue = it.value?.data?.get(0)?.totalCorrectAnswers ?: 0
                        val correctAnswersText = "$correctAnswersValue questions"
                        Log.d(
                            "RESULTS_DEBUG",
                            "Setting correctQuestionsTv text to: '$correctAnswersText'"
                        )
                        binding.correctQuestionsTv.text = correctAnswersText
                        binding.wrongQuestionsTv.text =
                            (it.value?.data?.get(0)?.totalIncorrect?.toString()
                                ?: "0") + " questions"
                        // Add comprehensive logging for totalUnattempted
                        val totalUnattemptedValue = it.value?.data?.get(0)?.totalUnattempted
                        Log.d("TOTAL_UNATTEMPTED_DEBUG", "=== TOTAL UNATTEMPTED DEBUG START ===")
                        Log.d(
                            "TOTAL_UNATTEMPTED_DEBUG",
                            "Raw totalUnattempted value: $totalUnattemptedValue"
                        )
                        Log.d(
                            "TOTAL_UNATTEMPTED_DEBUG",
                            "totalUnattempted type: ${totalUnattemptedValue?.javaClass}"
                        )
                        Log.d(
                            "TOTAL_UNATTEMPTED_DEBUG",
                            "totalUnattempted is null: ${totalUnattemptedValue == null}"
                        )
                        Log.d(
                            "TOTAL_UNATTEMPTED_DEBUG",
                            "Full contest result object: ${it.value?.data?.get(0)}"
                        )
                        Log.d("TOTAL_UNATTEMPTED_DEBUG", "API Response: ${it.value}")
                        Log.d("TOTAL_UNATTEMPTED_DEBUG", "=== TOTAL UNATTEMPTED DEBUG END ===")

                        binding.unattemptQuestionsTv.text =
                            (totalUnattemptedValue?.toString() ?: "0") + " questions"
                        binding.completionQuestionsTv.text =
                            (it.value?.data?.get(0)?.noOfAttempts?.toString() ?: "0") + " questions"
                        binding.scoreTv.text =
                            (it.value?.data?.get(0)?.totalScore?.toString() ?: "0")
                        binding.negativeTv.text =
                            (it.value?.data?.get(0)?.negativeMarking?.toString()
                                ?: "0") + " questions"

                        binding.textView60.text =
                            "${it.value?.data?.get(0)?.ranking ?: 0} out of ${it.value?.data?.get(0)?.participants ?: 0} participants"

                        contestId = it.value?.data?.get(0)?.contestId ?: ""

                        // Update overall performance based on current contest result
                        val currentContestWon = it.value?.data?.get(0)?.isPrizeWinning == true
                        val currentPrize = it.value?.data?.get(0)?.prize ?: 0.0

                        // For now, we'll show the current contest result in the overall card
                        // In a real implementation, you'd need to aggregate data from all contests
                        updateOverallPerformanceCard(currentContestWon, currentPrize)

                    } catch (e: Exception) {
                        Loaders.hide()
                    }

                }

                is Resource.Failure -> {
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                is Resource.Error -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        this,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        this, "Something Went Wrong", android.R.color.holo_red_light
                    )
                }
            }
        }


        viewModel._getMyContestCompletedContestResultLiveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Log.d("TAG", "observer: Loading")
                    Loaders.show(this)
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        it.value?.data?.let { contests ->
                            // For now, we'll set a default state since Contest model doesn't have isPrizeWinning
                            // The overall performance will be updated when individual contest results are loaded
                            hasWonAnyContest = false
                            updateOverallPerformanceCard(hasWonAnyContest, 0.0)

                            pdf =
                                contests?.get(0)?.solutionData?.pdf ?: ""
                            solLink =
                                contests?.get(0)?.solutionData?.link ?: ""

                            Log.d("API_DEBUG", "=== ResultsActivity: Contest list received ===")
                            Log.d("API_DEBUG", "Number of contests: ${contests.size}")
                            contests.forEachIndexed { index, contest ->
                                Log.d("API_DEBUG", "Contest $index:")
                                Log.d("API_DEBUG", "  - testId: ${contest.testId}")
                                Log.d("API_DEBUG", "  - contestId: ${contest.contestId}")
                                Log.d("API_DEBUG", "  - contestName: ${contest.contestName}")
                                Log.d("API_DEBUG", "  - testTitle: ${contest.testTitle}")
                                Log.d("API_DEBUG", "  - status: ${contest.status}")
                            }

                            setupTabLayout(contests) // Pass the entire list of contests
                        }
                    } else {
                        Loaders.hide()
                        CommonUtil.showSnackBar(
                            this, it.value?.message.toString(), android.R.color.holo_red_light
                        )
                    }
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                is Resource.Error -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        this,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        this, "Something Went Wrong", android.R.color.holo_red_light
                    )
                }
            }
        }


        viewModel._resultsPracticeliveData.observe(this) {
            when (it) {
                is Resource.Loading -> {
                    Log.d("TAG", "observer: Loading")
                    Loaders.show(this)
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        listPracticeAnswer.clear()
                        listPracticeAnswer.addAll(it.value.data?.result?.get(0)?.answers!!)
                        println("=======${it.value.data?.result!!}")
                        pdf =
                            it.value.data?.result?.get(0)?.solutionData?.solution?.pdf ?: ""
                        solLink =
                            it.value.data?.result?.get(0)?.solutionData?.solution?.link ?: ""
//                        binding.rcy.layoutManager = GridLayoutManager(this, 2)
//                        binding.rcy.adapter = ResultsAdapter(
//                            this, prepareList(
//                                it.value.data?.result?.get(0)?.totalCorrectAnswers ?: 0,
//                                it.value.data?.result?.get(0)?.totalIncorrect ?: 0,
//                                ((it.value.data?.result?.get(0)?.answers?.size
//                                    ?: 0) - (it.value.data?.result?.get(
//                                    0
//                                )?.noOfAttempts ?: 0)),
//                                it.value.data?.result?.get(0)?.answers?.size ?: 0,
//                                it.value.data?.totalScore ?: 0.0,
//                                "%.2f".format(it.value.data?.negativeMarking ?: 0.0).toDouble()
//                            )
//                        )
                        // binding.textView601.text = "You won! : ₹ ${it.value.data?.prize ?: 0}"

                        binding.correctQuestionsTv.text =
                            (it.value?.data?.result!!.get(0)?.totalCorrectAnswers?.toString()
                                ?: "0") + " questions"
                        binding.wrongQuestionsTv.text =
                            (it.value?.data?.result!!.get(0)?.totalIncorrect?.toString()
                                ?: "0") + " questions"
                        // Calculate unattempted questions for practice test
                        val practiceTotalAnswers =
                            it.value?.data?.result?.get(0)?.answers?.size ?: 0
                        val practiceNoOfAttempts = it.value?.data?.result?.get(0)?.noOfAttempts ?: 0
                        val practiceUnattempted = practiceTotalAnswers - practiceNoOfAttempts

                        Log.d("PRACTICE_UNATTEMPTS_DEBUG", "=== PRACTICE UNATTEMPTS DEBUG ===")
                        Log.d(
                            "PRACTICE_UNATTEMPTS_DEBUG",
                            "Practice total answers: $practiceTotalAnswers"
                        )
                        Log.d(
                            "PRACTICE_UNATTEMPTS_DEBUG",
                            "Practice noOfAttempts: $practiceNoOfAttempts"
                        )
                        Log.d(
                            "PRACTICE_UNATTEMPTS_DEBUG",
                            "Practice calculated unattempted: $practiceUnattempted"
                        )
                        Log.d(
                            "PRACTICE_UNATTEMPTS_DEBUG",
                            "Practice result data: ${it.value?.data?.result?.get(0)}"
                        )
                        Log.d("PRACTICE_UNATTEMPTS_DEBUG", "=== PRACTICE UNATTEMPTS DEBUG END ===")

                        binding.unattemptQuestionsTv.text =
                            "$practiceUnattempted questions"
                        binding.completionQuestionsTv.text =
                            (it.value?.data?.result!!.get(0)?.noOfAttempts.toString()
                                ?: "0") + " questions"
                        binding.scoreTv.text =
                            (it.value?.data?.result!!.get(0)?.totalScore?.toString() ?: "0")
                        binding.negativeTv.text =
                            (it.value?.data?.negativeMarking?.toString()
                                ?: "0")
                        binding.textView60.text =
                            "${it.value.data?.ranking ?: 0} out of ${it.value.data?.totalParticipants ?: 0} participants"
                    } else {
                        Loaders.hide()
                        CommonUtil.showSnackBar(
                            this, it.value?.message.toString(), android.R.color.holo_red_light
                        )
                    }
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                is Resource.Error -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        this,
                        it.throwable?.getError(this)?.message.toString(),
                        android.R.color.holo_red_light
                    )
                }

                else -> {
                    Loaders.hide()
                    CommonUtil.showSnackBar(
                        this, "Something Went Wrong", android.R.color.holo_red_light
                    )
                }
            }
        }
    }


    private fun updateOverallPerformanceCard(hasWon: Boolean, totalPrize: Double = 0.0) {
        if (hasWon) {
            // Blue gradient for winners
            binding.clNewCard.setBackgroundResource(R.drawable.upgrade_gradient_new_bg)
            binding.textViewNewCardTitle.text = "Congratulations!"
            binding.textViewNewCardValue.text = "You won! : ₹ $totalPrize"
            binding.textViewNewCardValue.setCompoundDrawablesWithIntrinsicBounds(
                R.drawable.throfy_icon, 0, 0, 0
            )
        } else {
            // Red gradient for non-winners
            binding.clNewCard.setBackgroundResource(R.drawable.red_gradient_bg)
            binding.textViewNewCardTitle.text = "Ahhhh!"
            binding.textViewNewCardValue.text = "Better Luck for Next Time"
            binding.textViewNewCardValue.setCompoundDrawablesWithIntrinsicBounds(
                R.drawable.cross_icon, 0, 0, 0
            )
        }
    }

    private fun setupTabLayout(tests: List<Contestt>) {
        tests.forEachIndexed { index, contest ->
            val tab = binding.tabLayout.newTab().setText(contest.contestName ?: "Contest ${index + 1}")
            binding.tabLayout.addTab(tab, index)
        }

        // Manually select the first tab (position 0)
        binding.tabLayout.selectTab(binding.tabLayout.getTabAt(0))

        // Trigger the API call for the first tab
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        Log.d("API_DEBUG", "=== ResultsActivity: Initial API call ===")
        Log.d("API_DEBUG", "Token: ${token.take(10)}...")
        Log.d("API_DEBUG", "First test contestId: ${tests[0].contestId}")
        Log.d("API_DEBUG", "First test testId: ${tests[0].testId}")
        Log.d("API_DEBUG", "Tests array size: ${tests.size}")
        Log.d(
            "API_DEBUG",
            "Tests array: ${tests.map { "testId: ${it.testId}, contestId: ${it.contestId}" }}"
        )
//        viewModel._getMyContestCompletedResult(token, tests[0].contestId)
        startPolling(token, tests[0].contestId ?: "", testId)
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                Log.d("API_DEBUG", "=== ResultsActivity: Tab selected ===")
                Log.d("API_DEBUG", "Tab position: ${tab?.position}")
                stopPolling()
                val selectedIndex = tab?.position ?: 0
                val selectedContest = tests[selectedIndex]
                val selectedContestId = selectedContest.contestId ?: ""
                val selectedTestId = testId
                val token = App.app.prefManager.loginData?.jwtToken.toString()

                Log.d("API_DEBUG", "Selected index: $selectedIndex")
                Log.d("API_DEBUG", "Selected contest contestId: $selectedContestId")
                Log.d("API_DEBUG", "Selected contest testId: $selectedTestId")
                Log.d("API_DEBUG", "Tests array size: ${tests.size}")
                Log.d(
                    "API_DEBUG",
                    "Tests array: ${tests.map { "testId: ${it.testId}, contestId: ${it.contestId}" }}"
                )

                // Call API with selected contestId and testId
//                viewModel._getMyContestCompletedResult(token, selectedTestId)
                startPolling(token, selectedContestId, selectedTestId)
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun startPolling(token: String, contestId: String, testId: String) {
        Log.d("API_DEBUG", "=== ResultsActivity: startPolling called ===")
        Log.d("API_DEBUG", "Token: ${token.take(10)}...")
        Log.d("API_DEBUG", "ContestId: $contestId")
        Log.d("API_DEBUG", "TestId: $testId")
        Log.d("API_DEBUG", "Parameter validation:")
        Log.d("API_DEBUG", "  - Token is empty: ${token.isEmpty()}")
        Log.d("API_DEBUG", "  - ContestId is empty: ${contestId.isEmpty()}")
        Log.d("API_DEBUG", "  - TestId is empty: ${testId.isEmpty()}")
        Log.d("API_DEBUG", "  - ContestId is null: ${contestId == "null"}")
        Log.d("API_DEBUG", "  - TestId is null: ${testId == "null"}")

        if (isPollingScheduled) return

        reviewingYourResult(false) // Show the dialog when polling starts

        if (pollingHandler == null) {
            pollingHandler = Handler(Looper.getMainLooper())
        }

        pollingRunnable = object : Runnable {
            override fun run() {
                isPollingScheduled = false
                Log.d("API_DEBUG", "=== ResultsActivity: Calling API with parameters ===")
                Log.d("API_DEBUG", "Token: ${token.take(10)}...")
                Log.d("API_DEBUG", "ContestId: $contestId")
                Log.d("API_DEBUG", "TestId: $testId")
                // FIXED: Now passing correct contestId and testId
                viewModel._getMyContestCompletedResult(token, contestId, testId)

                // Reschedule only if still polling (you can check success in observer to stop)
                pollingHandler?.postDelayed(this, pollingInterval)
                //isPollingScheduled = true (A)
            }
        }

        // Added
        pollingRunnable?.run()
        //pollingHandler?.postDelayed(pollingRunnable!!, pollingInterval) (A)
        isPollingScheduled = true
    }

    private fun stopPolling() {
        reviewingYourResult(true) // Dismiss the dialog when polling stops

        pollingHandler?.removeCallbacks(pollingRunnable!!)
        pollingHandler = null
        pollingRunnable = null
        isPollingScheduled = false
    }

    private fun reviewingYourResult(isDismiss: Boolean) {
        if (reviewingDialog == null) {
            reviewingDialog = Dialog(this).apply {
                requestWindowFeature(Window.FEATURE_NO_TITLE)
                setContentView(R.layout.dialog_reviewing_your_result)
                window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                setCanceledOnTouchOutside(false)
                window?.setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT
                )
            }
        }

        if (isDismiss) {
            reviewingDialog?.dismiss()
        } else {
            if (reviewingDialog?.isShowing != true) {
                reviewingDialog?.show()
            }
        }
    }


    /**
     * Preparing List for recycler question according to the quiz performance
     * replace with actual data later on
     * */
    private fun prepareList(
        rightAnswers: Int,
        wrongAnswers: Int,
        unattemptedQuestions: Int,
        totalQuestions: Int,
        score: Double,
        negativeMarking: Double
    ): ArrayList<ResultsModel> {
        // Log the values being passed to prepareList
        Log.d("PREPARE_LIST_DEBUG", "=== PREPARE LIST DEBUG ===")
        Log.d("PREPARE_LIST_DEBUG", "rightAnswers: $rightAnswers")
        Log.d("PREPARE_LIST_DEBUG", "wrongAnswers: $wrongAnswers")
        Log.d("PREPARE_LIST_DEBUG", "unattemptedQuestions: $unattemptedQuestions")
        Log.d("PREPARE_LIST_DEBUG", "totalQuestions: $totalQuestions")
        Log.d("PREPARE_LIST_DEBUG", "score: $score")
        Log.d("PREPARE_LIST_DEBUG", "negativeMarking: $negativeMarking")
        Log.d("PREPARE_LIST_DEBUG", "=== PREPARE LIST DEBUG END ===")
        return arrayListOf<ResultsModel>().apply {
            add(
                ResultsModel(
                    R.drawable.right_light_yellow_img, "$rightAnswers Questions", "Correct answer"
                )
            )

            add(
                ResultsModel(
                    R.drawable.wrong_light_yellow_img, "$wrongAnswers Questions", "Wrong answer"
                )
            )
            add(
                ResultsModel(
                    R.drawable.question_light_yellow_img,
                    "$unattemptedQuestions Questions",
                    "Unattempt\nquestions"
                )
            )
            add(
                ResultsModel(
                    R.drawable.right_light_yellow_img,
                    "$totalQuestions Questions",
                    "Completion\nquestions"
                )
            )
            add(
                ResultsModel(R.drawable.question_light_yellow_img, "$score", "Score")
            )
            add(
                ResultsModel(
                    R.drawable.right_light_yellow_img, "$negativeMarking Marks", "Negative\nMarking"
                )
            )

        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(
            Intent(this, HomeActivity::class.java)
                .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        )
        finish()
    }

    private fun listener() {
        binding.toolbar.ivBack.setOnClickListener {
            if (from == "tests") {
                startActivity(
                    Intent(
                        this, HomeActivity::class.java
                    ).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK and Intent.FLAG_ACTIVITY_CLEAR_TOP)
                )
                finish()
            } else {
                startActivity(
                    Intent(
                        this, HomeActivity::class.java
                    ).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK and Intent.FLAG_ACTIVITY_CLEAR_TOP)
                )
                finish()
            }
        }
        binding.tvViewAnalysis.setOnClickListener {
            if (from == "practice") {
                startActivity(
                    Intent(this, ViewAnalysisActivity::class.java).putExtra("from", from)
                        .putExtra("ans_list", listPracticeAnswer)
                )
            } else {
                if (listanswer.size > 0) {
                    startActivity(
                        Intent(this, ViewAnalysisActivity::class.java).putExtra("from", from)
                            .putExtra("ans_list", listanswer)
                    )
                } else {
                    Toast.makeText(this, "answerList is null...", Toast.LENGTH_SHORT).show()
                }
            }

        }
        binding.btnViewLeaderBoard.setOnClickListener {
            startActivity(
                Intent(this, LeaderBoardActivity::class.java).putExtra("from", from)
                    .putExtra("contestId", contestId).putExtra("testId", testId)
            )
        }
        binding.btnContinue.setOnClickListener {
            startActivity(
                Intent(this, SolutionForContestActivity::class.java).putExtra(
                    "from", from
                )
                    .putExtra("pdf", pdf)
                    .putExtra("solution", solLink)
            )
        }
    }

    private fun startViewGroupAnimation() {/*val builder = ScreenAnimation.get()*/
        when (intent.getStringExtra(FROM)) {
            PRACTICE_TEST -> {
                binding.btnViewLeaderBoard.visibility = View.GONE
            }

            else -> {/*if (intent.getBooleanExtra(IS_WON, false)) {
                    builder.add(AnimationInfo(binding.layWhooo, AnimationType.FROM_BOTTOM))
                    binding.layWhooo.visibility = View.VISIBLE
                } else {
                    builder.add(AnimationInfo(binding.layAhh, AnimationType.FROM_BOTTOM))
                    binding.layAhh.visibility = View.VISIBLE
                }*/
                binding.btnViewLeaderBoard.visibility = View.VISIBLE

            }
        }

        builder?.add(AnimationInfo(binding.clNewCard, AnimationType.FROM_BOTTOM))
        builder?.add(AnimationInfo(binding.clYourRank, AnimationType.FROM_BOTTOM))
        builder?.add(AnimationInfo(binding.rcy, AnimationType.FROM_BOTTOM))
        if (binding.btnViewLeaderBoard.isVisible) builder?.add(
            AnimationInfo(
                binding.btnViewLeaderBoard, AnimationType.FROM_BOTTOM
            )
        )
        builder?.add(AnimationInfo(binding.btnContinue, AnimationType.FROM_BOTTOM))
        ScreenAnimation.get().apply {
            add(AnimationInfo(binding.tvResult, AnimationType.FROM_LEFT))
            add(AnimationInfo(binding.tvViewAnalysis, AnimationType.FROM_RIGHT))
            start()
        }
        builder?.start()
    }


    companion object {
        private const val FROM = "from"
        private const val PRACTICE_TEST = "practice"
        private const val CONTEST_TEST = "contest"
        private const val IS_WON = "isWon"
        fun getIntent(context: Context, fromPractice: Boolean, isWon: Boolean = false): Intent {
            val intent = Intent(context, ResultsActivity::class.java)
            if (fromPractice) {
                intent.putExtra(FROM, PRACTICE_TEST)
            } else {
                intent.putExtra(FROM, CONTEST_TEST)
                intent.putExtra(IS_WON, isWon)
            }
//            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP and Intent.FLAG_ACTIVITY_CLEAR_TASK)
            return intent
        }
    }

}