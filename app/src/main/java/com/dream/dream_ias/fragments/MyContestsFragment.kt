package com.dream.dream_ias.fragments

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.dream.dream_ias.activity.ContestsListActivity
import com.dream.dream_ias.activity.InformationActivity
import com.dream.dream_ias.activity.testInfo.InstructionActivity
import com.dream.dream_ias.activity.testInfo.TestInfoActivity
import com.dream.dream_ias.activity.testInfo.UnifiedTestActivity
import com.dream.dream_ias.adapter.BaseAdapter
import com.dream.dream_ias.apiResponse.MyTestMainFragListRes
import com.dream.dream_ias.apiResponse.TestContestListRes
import com.dream.dream_ias.databinding.FragmentMyContestsListBinding
import com.dream.dream_ias.databinding.ItemMyContestListBinding
import com.dream.dream_ias.util.*
import com.dream.dream_ias.util.CommonUtil.showTooltip
import com.dream.dream_ias.util.updateProgress
import com.dream.dream_ias.util.BundleKey
import com.dream.dream_ias.viewModel.AuthViewModel
import androidx.core.content.ContextCompat
import com.dream.dream_ias.R
import com.dream.dream_ias.util.App
import java.text.DecimalFormat
import java.text.NumberFormat


class MyContestsFragment : BaseFragment<FragmentMyContestsListBinding>() {
    // No need for request code - using ViewModel communication instead

    private lateinit var adapter: ContestsListAdapter
    private var examId: String = ""
    private var contestId: String = ""
    private val finalTime: String = ""
    var contestList: ArrayList<MyTestMainFragListRes.Data.Result>? = ArrayList()
    var availableContestList: ArrayList<TestContestListRes.Data.Result>? = ArrayList()
    private var startTestTimer: CountDownTimer? = null
    private var isButtonVisibilityTimerRunning = false
    private val activity: ContestsListActivity by lazy {
        requireActivity() as ContestsListActivity
    }
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }

    override fun getLayout(): FragmentMyContestsListBinding {
        return FragmentMyContestsListBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            examId = arguments?.getString("examId").toString()
            contestId = arguments?.getString("contestId").toString()
            println("=======examId$examId")
        } catch (e: Exception) {
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} " + e.message)
        }

        // Initialize timer display - let ContestsListActivity handle it
        binding.tvCountdownTimer.text = "00:00"

        // Initialize start button as hidden - will be shown based on timing
        binding.btnStartTest.visibility = View.GONE

        // Request timer update from ContestsListActivity when fragment is created
        requestTimerUpdateFromActivity()

        // Set up click listener for start test button
        binding.btnStartTest.setOnClickListener {
            // Start the test for the joined contest using unified activity
            contestList?.firstOrNull()?.let { contest ->
                val context = requireContext()
                val intent = Intent(context, UnifiedTestActivity::class.java)
                intent.putExtra("contestId", contest.contestId)
                intent.putExtra("testId", contest.testId)
                intent.putExtra("isPracticeTest", false)
                intent.putExtra("finalTime", contest.finalTime ?: "")
                intent.putExtra("videoTime", contest.contestData?.liveStreamingTime ?: "")
                intent.putExtra("videoAvailabe", contest.contestData?.liveStreaming ?: "")
                context.startActivity(intent)
                App.app.prefManager.contestId = contest.contestId ?: ""
                App.app.prefManager.testId = contest.testId ?: ""
                App.app.prefManager.questionId = contest.questionId ?: ""
                App.app.prefManager.userId = contest.userId ?: ""
            }
        }

        // Set up observer and load data
        observer()
//        myContestList()

        // Update start button visibility after a short delay to ensure data is loaded
        binding.root.postDelayed({
//            startButtonVisibilityTimer()
        }, 1000)
    }

    private fun myContestList() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel._getMyContest(token, null, examId, contestId)
    }

    private fun getAvailableContests() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel._myTestContest(token, contestId)
    }

    private fun observer() {
        // Observe joined contests
        viewModel._getMyContestLiveData.observe(viewLifecycleOwner) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(requireContext())
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        if (it.value.data?.result?.isNotEmpty() == true) {
                            contestList = it.value.data?.result ?: ArrayList()
                            startButtonVisibilityTimer()
                        }


                        // Always fetch available contests to show both joined and available
                        getAvailableContests()
                    } else {
                        // If API fails, try to fetch available contests
                        getAvailableContests()
                    }
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    // If API fails, try to fetch available contests
                    getAvailableContests()
                }

                else -> {
                    Loaders.hide()
                    // If API fails, try to fetch available contests
                    getAvailableContests()
                }
            }
        }

        // Observe available contests
        viewModel._myTestContestLiveData.observe(viewLifecycleOwner) {
            when (it) {
                is Resource.Loading -> {
                    if (contestList.isNullOrEmpty()) {
                        Loaders.show(requireContext())
                    }
                    Log.d("TAG", "Available contests observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        availableContestList = it.value.data?.result ?: ArrayList()

                        // Debug logging for solutionData
                        Log.d("SolutionDataDebug", "=== AVAILABLE CONTESTS SOLUTION DATA ===")
                        it.value.data?.result?.forEach { contest ->
                            Log.d("SolutionDataDebug", "Contest: ${contest.testTitle}")
                            Log.d(
                                "SolutionDataDebug",
                                "SolutionData PDF: ${contest.solutionData?.pdf}"
                            )
                            Log.d(
                                "SolutionDataDebug",
                                "SolutionData Link: ${contest.solutionData?.link}"
                            )
                            Log.d(
                                "SolutionDataDebug",
                                "SolutionData Available: ${contest.solutionData?.solAvailable}"
                            )
                        }
                        Log.d("SolutionDataDebug", "=== END SOLUTION DATA ===")

                        // Keep individual contest totalPrizeAmount values (don't override with SumofAlltotalPrizeAmount)
                        // Each contest should use its own totalPrizeAmount from the API response

                        setupAdapter()
                        // Restart countdown timer after available contests are updated
                        startCountdownTimer()
                    } else {
                        setupAdapter()
                        // Restart countdown timer even on failure
                        startCountdownTimer()
                        CommonUtil.showSnackBar(
                            requireContext(),
                            it.value?.message.toString(),
                            android.R.color.holo_red_light
                        )
                    }
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    setupAdapter()
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                else -> {
                    Loaders.hide()
                    setupAdapter()
                    CommonUtil.showSnackBar(
                        requireContext(), "Something Went Wrong", android.R.color.holo_red_light
                    )
                }
            }
        }
    }

    private fun setupAdapter() {
        adapter = ContestsListAdapter()
        binding.rvList.adapter = adapter

        // Combine joined and available contests
        val combinedList = ArrayList<ContestItem>()

        // Add joined contests first
        contestList?.forEach { contest ->
            Log.d(
                "ContestFiltering",
                "Joined contest: ${contest.contestId}, testId: ${contest.testId}"
            )
            combinedList.add(ContestItem(contest, true))
        }

        // Add available contests - filter out only the exact same contest
        availableContestList?.forEach { contest ->
            // Check if this specific contest is already joined by comparing contestId
            val isAlreadyJoined = contestList?.any { joinedContest ->
                joinedContest.contestId == contest._id
            } ?: false

            Log.d(
                "ContestFiltering",
                "Available contest: ${contest._id}, testId: ${contest.testId}, isAlreadyJoined: $isAlreadyJoined"
            )

            // Only add if not already joined
            if (!isAlreadyJoined) {
                combinedList.add(ContestItem(contest, false))
                Log.d("ContestFiltering", "Added available contest: ${contest._id}")
            } else {
                Log.d(
                    "ContestFiltering",
                    "Skipped available contest (already joined): ${contest._id}"
                )
            }
        }

        Log.d("ContestFiltering", "Final combined list size: ${combinedList.size}")
        Log.d(
            "ContestFiltering",
            "Joined contests: ${contestList?.size ?: 0}, Available contests: ${availableContestList?.size ?: 0}"
        )

        adapter.set(combinedList)

        if (combinedList.isEmpty()) {
            binding.lottieEmpty.visibility = View.VISIBLE
            binding.rvList.visibility = View.GONE
        } else {
            binding.lottieEmpty.visibility = View.GONE
            binding.rvList.visibility = View.VISIBLE
        }

        // Update Start Test button visibility after setting up adapter
//        startButtonVisibilityTimer()

        // Start countdown timer
        startCountdownTimer()
    }

    // Data class to hold both types of contests
    data class ContestItem(
        val contest: Any,
        val isJoined: Boolean
    )

    inner class ContestsListAdapter : BaseAdapter<ContestItem>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return ViewHolder(
                ItemMyContestListBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
            )
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            (holder as ViewHolder).apply {
                val item = get(position)

                if (item.isJoined) {
                    // Handle joined contest
                    val contest = item.contest as MyTestMainFragListRes.Data.Result
                    bindJoinedContest(contest)
                } else {
                    // Handle available contest
                    val contest = item.contest as TestContestListRes.Data.Result
                    bindAvailableContest(contest)
                }
            }
        }

        private fun ViewHolder.bindJoinedContest(contest: MyTestMainFragListRes.Data.Result) {
            // Show prize amount above progress bar based on contest type
            if (contest.contestData?.prizeType == "dreamcandidate") {
                // Dream Contest: Above progress bar shows prizeAmount (same as footer)
                binding.tvTotalAmount.text = "₹ ${contest.contestData?.prizeAmount ?: 0}"
            } else {
                // For custom contests, use sumOfAllPrizeAmount for joined contests
                val totalAmount = if (contest.contestData?.prizeType == "custom") {
                    contest.contestData?.sumOfAllPrizeAmount ?: 0
                } else {
                    contest.contestData?.prizeAmount?.toIntOrNull() ?: 0
                }
                binding.tvTotalAmount.text = "₹ $totalAmount"

                // Debug logging for joined contest cards
                Log.d("JoinedContestCardDebug", "=== JOINED CONTEST CARD DEBUG ===")
                Log.d("JoinedContestCardDebug", "Contest: ${contest.contestData?.testTitle}")
                Log.d("JoinedContestCardDebug", "Prize Type: ${contest.contestData?.prizeType}")
                Log.d(
                    "JoinedContestCardDebug",
                    "sumOfAllPrizeAmount: ${contest.contestData?.sumOfAllPrizeAmount}"
                )
                Log.d("JoinedContestCardDebug", "prizeAmount: ${contest.contestData?.prizeAmount}")
                Log.d("JoinedContestCardDebug", "Displayed Amount: $totalAmount")
                Log.d("JoinedContestCardDebug", "=== END JOINED CONTEST CARD DEBUG ===")
            }

            // Always show progress bar and spots info
            binding.indicator.visibility = View.VISIBLE
            binding.tvSpotLeft.visibility = View.VISIBLE
            binding.tvSpotCount.visibility = View.VISIBLE

            val totalSport = contest.contestData?.spots?.totalNoOfSpots ?: 0
            val fillSport = contest.contestData?.studentEntrySpotsNo ?: 0

            if (totalSport > 0) {
                binding.tvSpotLeft.text = "$fillSport Spots Filled"
                binding.tvSpotCount.text = "$totalSport Spots"
                binding.indicator.progress = updateProgress(totalSport, fillSport)
            } else {
                // Show filled spots even when totalSpots is null
                binding.tvSpotLeft.text = "$fillSport Spots Filled"
                binding.tvSpotCount.text = "Open to All"
                binding.indicator.progress = 0
            }

            binding.tvTitle.text = contest.contestData?.testTitle ?: ""

            val entryFee = contest.contestData?.entryFee?.entryFee ?: 0
            val discount = contest.contestData?.entryFee?.discount ?: 0
            val finalPrice = entryFee - discount

            if (entryFee == 0) {
                // Free contest
                binding.tvEntry.text = "Entry: "
                binding.tvEntryAmount.text = "Free"
                binding.tvEntryAmount.setTextColor(
                    androidx.core.content.ContextCompat.getColor(
                        binding.root.context,
                        com.dream.dream_ias.R.color.text_green
                    )
                )
                binding.tvEntryAmount.paintFlags =
                    binding.tvEntryAmount.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvDiscountedPrice.visibility = View.GONE
            } else if (discount > 0) {
                // Contest with discount
                binding.tvEntry.text = "Entry: "
                binding.tvEntryAmount.text = "₹$entryFee"
                binding.tvEntryAmount.setTextColor(
                    androidx.core.content.ContextCompat.getColor(
                        binding.root.context,
                        com.dream.dream_ias.R.color.text_green
                    )
                )
                binding.tvEntryAmount.paintFlags =
                    binding.tvEntryAmount.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvDiscountedPrice.visibility = View.GONE
            } else {
                // Regular paid contest
                binding.tvEntry.text = "Entry: "
                binding.tvEntryAmount.text = "₹$entryFee"
                binding.tvEntryAmount.setTextColor(
                    androidx.core.content.ContextCompat.getColor(
                        binding.root.context,
                        com.dream.dream_ias.R.color.text_green
                    )
                )
                binding.tvEntryAmount.paintFlags =
                    binding.tvEntryAmount.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvDiscountedPrice.visibility = View.GONE
            }

            // Show "Joined" badge with price for joined contests
            binding.tvOfferPrice.text = "₹$finalPrice Joined"
            binding.tvOfferPrice.background =
                ContextCompat.getDrawable(binding.root.context, R.drawable.joined_badge_bg)
            binding.tvOfferPrice.setTextColor(
                ContextCompat.getColor(
                    binding.root.context,
                    android.R.color.white
                )
            )

            // Handle prize display logic
            val contestData = contest.contestData
            val isDreamContestForPrize = contestData?.prizeType?.equals("dreamcandidate") == true

            // Log contest details for debugging
            Log.d("DreamAspirantDebug", "=== JOINED CONTEST DEBUG ===")
            Log.d("DreamAspirantDebug", "Contest: ${contest.testData?.testTitle}")
            Log.d("DreamAspirantDebug", "Prize Type: ${contestData?.prizeType}")
            Log.d("DreamAspirantDebug", "Is Dream Contest: $isDreamContestForPrize")
            Log.d(
                "DreamAspirantDebug",
                "Dream Candidate Prize Amount: ${contestData?.dreamCandidatePrizeAmount}"
            )
            Log.d("DreamAspirantDebug", "Regular Prize Amount: ${contestData?.prizeAmount}")
            Log.d(
                "DreamAspirantDebug",
                "Dream Candidate Prize Amount (int): ${contestData?.dreamCandidatePrizeAmount?.toIntOrNull()}"
            )

            // Show dream candidate prize in middle only if it's a dream contest
            val shouldShowDreamPrize = isDreamContestForPrize
            Log.d("DreamAspirantDebug", "Should show dream prize: $shouldShowDreamPrize")

            if (shouldShowDreamPrize) {
                // Commented out for now - Dream Aspirant Prize should not be shown
                // binding.tvDreamCandidatePrize.visibility = View.VISIBLE
                // binding.tvDreamCandidatePrize.text =
                //     "₹${contestData?.dreamCandidatePrizeAmount ?: 0}"
                // Show regular prize amount on the left
                binding.tvBottomPrice.text = "₹${contestData?.prizeAmount ?: 0}"
                Log.d(
                    "DreamAspirantDebug",
                    "SHOWING Dream Aspirant Prize: ₹${contestData?.dreamCandidatePrizeAmount ?: 0}"
                )
            } else {
                binding.tvDreamCandidatePrize.visibility = View.GONE
                Log.d("DreamAspirantDebug", "HIDING Dream Aspirant Prize")
                // Show regular prize logic for non-dream contests
                if (contestData?.prizeType?.equals("crosscutOff") == true) {
                    if (contestData.dreamCandidatePrizeAmount.isNullOrEmpty()) {
                        binding.tvBottomPrice.text =
                            "₹${contestData.crosscutOff?.firstOrNull()?.prizeAmount ?: 0}"
                        Log.d(
                            "DreamAspirantDebug",
                            "CrosscutOff - using crosscutOff prize: ₹${contestData.crosscutOff?.firstOrNull()?.prizeAmount ?: 0}"
                        )
                    } else {
                        binding.tvBottomPrice.text =
                            "₹${contestData.dreamCandidatePrizeAmount ?: 0}"
                        Log.d(
                            "DreamAspirantDebug",
                            "CrosscutOff - using dream candidate prize: ₹${contestData.dreamCandidatePrizeAmount ?: 0}"
                        )
                    }
                } else if (contestData?.prizeType == "custom") {
                    // Custom Contest: Footer shows first prize from prizeRanges (API already provides this)
                    val firstPrize = contestData.prizeRanges?.firstOrNull()?.prizeAmount
                        ?: contestData.rangeAmount?.firstOrNull()?.amount
                        ?: 0
                    binding.tvBottomPrice.text = "₹$firstPrize"
                    Log.d(
                        "DreamAspirantDebug",
                        "Custom - using prizeRanges/rangeAmount first prize: ₹$firstPrize"
                    )
                } else if (contestData?.prizeType == "dreamcandidate") {
                    // Dream Contest: Footer shows prizeAmount
                    binding.tvBottomPrice.text = "₹${contestData.prizeAmount ?: 0}"
                    Log.d(
                        "DreamAspirantDebug",
                        "Dream Contest - using prizeAmount: ₹${contestData.prizeAmount ?: 0}"
                    )
                } else {
                    if (contestData?.dreamCandidatePrizeAmount.isNullOrEmpty()) {
                        binding.tvBottomPrice.text =
                            "₹${contestData?.rangeAmount?.firstOrNull()?.amount ?: 0}"
                        Log.d(
                            "DreamAspirantDebug",
                            "Default - using range amount: ₹${contestData?.rangeAmount?.firstOrNull()?.amount ?: 0}"
                        )
                    } else {
                        binding.tvBottomPrice.text =
                            "₹${contestData?.dreamCandidatePrizeAmount ?: 0}"
                        Log.d(
                            "DreamAspirantDebug",
                            "Default - using dream candidate prize: ₹${contestData?.dreamCandidatePrizeAmount ?: 0}"
                        )
                    }
                }
            }
        }

        private fun ViewHolder.bindAvailableContest(contest: TestContestListRes.Data.Result) {
            // Show prize amount above progress bar based on contest type
            if (contest.prizeType == "dreamcandidate") {
                // Dream Contest: Above progress bar shows prizeAmount (same as footer)
                binding.tvTotalAmount.text = "₹ ${contest.prizeAmount ?: 0}"
            } else {
                // Other contests: Show individual contest prize amount
                binding.tvTotalAmount.text = "₹ ${contest.totalPrizeAmount ?: 0}"
            }

            // Always show progress bar and spots info
            binding.indicator.visibility = View.VISIBLE
            binding.tvSpotLeft.visibility = View.VISIBLE
            binding.tvSpotCount.visibility = View.VISIBLE

            val spots = contest.spots
            val totalSpots = spots?.totalNoOfSpots ?: 0
            val fillSport = contest.studentEntrySpotsNo ?: 0

            if (totalSpots > 0) {
                binding.tvSpotLeft.text = "$fillSport Spots Filled"
                binding.tvSpotCount.text = "$totalSpots Spots"
                binding.indicator.progress = updateProgress(totalSpots, fillSport)
            } else {
                // Show filled spots even when totalSpots is null
                binding.tvSpotLeft.text = "$fillSport Spots Filled"
                binding.tvSpotCount.text = "Open to All"
                binding.indicator.progress = 0
            }

            binding.tvTitle.text = contest.testTitle ?: ""

            val entryFee = contest.entryFee?.entryFee ?: 0
            val discount = contest.entryFee?.discount ?: 0
            val finalPrice = entryFee - discount

            if (entryFee == 0) {
                // Free contest
                binding.tvEntry.text = "Entry: "
                binding.tvEntryAmount.text = "Free"
                binding.tvEntryAmount.setTextColor(
                    androidx.core.content.ContextCompat.getColor(
                        binding.root.context,
                        com.dream.dream_ias.R.color.text_green
                    )
                )
                binding.tvEntryAmount.paintFlags =
                    binding.tvEntryAmount.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvDiscountedPrice.visibility = View.GONE
            } else if (discount > 0) {
                // Contest with discount
                binding.tvEntry.text = "Entry: "
                binding.tvEntryAmount.text = "₹$entryFee"
                binding.tvEntryAmount.setTextColor(
                    androidx.core.content.ContextCompat.getColor(
                        binding.root.context,
                        com.dream.dream_ias.R.color.text_green
                    )
                )
                binding.tvEntryAmount.paintFlags =
                    binding.tvEntryAmount.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvDiscountedPrice.visibility = View.GONE
            } else {
                // Regular paid contest
                binding.tvEntry.text = "Entry: "
                binding.tvEntryAmount.text = "₹$entryFee"
                binding.tvEntryAmount.setTextColor(
                    androidx.core.content.ContextCompat.getColor(
                        binding.root.context,
                        com.dream.dream_ias.R.color.text_green
                    )
                )
                binding.tvEntryAmount.paintFlags =
                    binding.tvEntryAmount.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvDiscountedPrice.visibility = View.GONE
            }

            // Show "Join" badge for available contests
            binding.tvOfferPrice.text = "₹$finalPrice Join"
            binding.tvOfferPrice.background =
                ContextCompat.getDrawable(binding.root.context, R.drawable.join_badge_green_bg)
            binding.tvOfferPrice.setTextColor(
                ContextCompat.getColor(
                    binding.root.context,
                    android.R.color.white
                )
            )

            // Handle prize display logic for available contests
            val isDreamContestForPrize = contest.prizeType?.equals("dreamcandidate") == true

            // Log contest details for debugging
            Log.d("DreamAspirantDebug", "=== AVAILABLE CONTEST DEBUG ===")
            Log.d("DreamAspirantDebug", "Contest: ${contest.testTitle}")
            Log.d("DreamAspirantDebug", "Prize Type: ${contest.prizeType}")
            Log.d("DreamAspirantDebug", "Is Dream Contest: $isDreamContestForPrize")
            Log.d(
                "DreamAspirantDebug",
                "Dream Candidate Prize Amount: ${contest.dreamCandidatePrizeAmount}"
            )
            Log.d("DreamAspirantDebug", "Regular Prize Amount: ${contest.prizeAmount}")
            Log.d(
                "DreamAspirantDebug",
                "Dream Candidate Prize Amount (int): ${contest.dreamCandidatePrizeAmount?.toIntOrNull()}"
            )

            val shouldShowDreamPrize = isDreamContestForPrize
            Log.d("DreamAspirantDebug", "Should show dream prize: $shouldShowDreamPrize")

            if (shouldShowDreamPrize) {
                // Commented out for now - Dream Aspirant Prize should not be shown
                // binding.tvDreamCandidatePrize.visibility = View.VISIBLE
                // binding.tvDreamCandidatePrize.text = "₹${contest.dreamCandidatePrizeAmount ?: 0}"
                binding.tvBottomPrice.text = "₹${contest.prizeAmount ?: 0}"
                Log.d(
                    "DreamAspirantDebug",
                    "✅ SHOWING Dream Aspirant Prize: ₹${contest.dreamCandidatePrizeAmount ?: 0}"
                )
            } else {
                binding.tvDreamCandidatePrize.visibility = View.GONE
                Log.d("DreamAspirantDebug", "❌ HIDING Dream Aspirant Prize")
                if (contest.prizeType?.equals("crosscutOff") == true) {
                    if (contest.dreamCandidatePrizeAmount.isNullOrEmpty()) {
                        binding.tvBottomPrice.text =
                            "₹${contest.cutoffMarks?.firstOrNull()?.prizeAmount ?: 0}"
                        Log.d(
                            "DreamAspirantDebug",
                            "CrosscutOff - using cutoffMarks prize: ₹${contest.cutoffMarks?.firstOrNull()?.prizeAmount ?: 0}"
                        )
                    } else {
                        binding.tvBottomPrice.text = "₹${contest.dreamCandidatePrizeAmount ?: 0}"
                        Log.d(
                            "DreamAspirantDebug",
                            "CrosscutOff - using dream candidate prize: ₹${contest.dreamCandidatePrizeAmount ?: 0}"
                        )
                    }
                } else if (contest.prizeType == "custom") {
                    // Custom Contest: Footer shows prizeRanges[0].prizeAmount
                    binding.tvBottomPrice.text =
                        "₹${contest.prizeRanges?.firstOrNull()?.prizeAmount ?: 0}"
                    Log.d(
                        "DreamAspirantDebug",
                        "Custom - using prizeRanges[0].prizeAmount: ₹${contest.prizeRanges?.firstOrNull()?.prizeAmount ?: 0}"
                    )
                } else if (contest.prizeType == "dreamcandidate") {
                    // Dream Contest: Footer shows prizeAmount
                    binding.tvBottomPrice.text = "₹${contest.prizeAmount ?: 0}"
                    Log.d(
                        "DreamAspirantDebug",
                        "Dream Contest - using prizeAmount: ₹${contest.prizeAmount ?: 0}"
                    )
                } else {
                    // Only show Dream Aspirant Prize for non-dream contests when there's a specific DA prize different from regular prize
                    if (contest.dreamCandidatePrizeAmount != null && contest.dreamCandidatePrizeAmount?.toInt() != 0 &&
                        contest.dreamCandidatePrizeAmount?.toInt() != contest.prizeAmount?.toIntOrNull()
                    ) {
                        binding.tvBottomPrice.text = "₹${contest.dreamCandidatePrizeAmount ?: 0}"
                        Log.d(
                            "DreamAspirantDebug",
                            "Default - using dream candidate prize (different from regular): ₹${contest.dreamCandidatePrizeAmount ?: 0}"
                        )
                    } else {
                        binding.tvBottomPrice.text =
                            "₹${contest.prizeRanges?.firstOrNull()?.prizeAmount ?: 0}"
                        Log.d(
                            "DreamAspirantDebug",
                            "Default - using prize ranges amount: ₹${contest.prizeRanges?.firstOrNull()?.prizeAmount ?: 0}"
                        )
                    }
                }
            }
        }

        inner class ViewHolder(val binding: ItemMyContestListBinding) :
            RecyclerView.ViewHolder(binding.root) {
            init {

                /*binding.tvWinPercentage.setOnClickListener {
                    it.showTooltip("Chances of winning is 60 %")
                }*/

                binding.root.setOnClickListener {
                    val item = get(absoluteAdapterPosition)
                    if (item.isJoined) {
                        Log.e("TEST_LOG", "Joined contest clicked - THIS SHOULD APPEAR")
                        // Handle joined contest click
                        val contest = item.contest as MyTestMainFragListRes.Data.Result
                        // Navigate to test info for joined contest
                        // Convert joined contest to TestContestListRes format for TestInfoActivity
                        val testContest = convertJoinedToTestContest(contest)

                        // Debug: Log the converted data
                        Log.d("JoinedContestDebug", "=== CONVERTED DATA FOR TESTINFO ===")
                        Log.d("JoinedContestDebug", "Contest: ${testContest.testTitle}")
                        Log.d(
                            "JoinedContestDebug",
                            "totalPrizeAmount: ${testContest.totalPrizeAmount}"
                        )
                        Log.d("JoinedContestDebug", "prizeRanges: ${testContest.prizeRanges}")
                        Log.d("JoinedContestDebug", "spots: ${testContest.spots}")
                        Log.d(
                            "JoinedContestDebug",
                            "spots.totalNoOfSpots: ${testContest.spots?.totalNoOfSpots}"
                        )
                        Log.d(
                            "JoinedContestDebug",
                            "studentEntrySpotsNo: ${testContest.studentEntrySpotsNo}"
                        )
                        Log.d("JoinedContestDebug", "=== END CONVERTED DATA ===")

                        val intent = Intent(
                            it.context, TestInfoActivity::class.java
                        ).apply {
                            putExtra(BundleKey.TYPE.name, BundleKey.JOINED.name)
                            putExtra("list", testContest as java.io.Serializable)
                        }
                        it.context.startActivity(intent)
                    } else {
                        // Handle available contest click
                        val contest = item.contest as TestContestListRes.Data.Result
                        // Navigate to test info for available contest
                        val intent = Intent(
                            it.context, TestInfoActivity::class.java
                        ).apply {
                            putExtra(BundleKey.TYPE.name, BundleKey.NOT_JOINED.name)
                            putExtra("list", contest as java.io.Serializable)
                        }
                        it.context.startActivity(intent)
                    }
                }

                binding.tvInfo.setOnClickListener {
                    val item = get(absoluteAdapterPosition)
                    if (item.isJoined) {
                        // Joined contest - show contest instructions
                        val contest = item.contest as MyTestMainFragListRes.Data.Result
                        it.context.startActivity(
                            Intent(
                                it.context, InformationActivity::class.java
                            ).putExtra(
                                "instruction",
                                contest.contestData?.Instructions ?: ""
                            ).putExtra(
                                "test_id",
                                contest.testId ?: ""
                            ).putExtra(
                                "list_size",
                                if (absoluteAdapterPosition == 0) absoluteAdapterPosition + 1 else absoluteAdapterPosition
                            )
                                .putExtra("examId", contest.examId ?: "")
                        )
                    } else {
                        // Available contest - show contest instructions
                        val contest = item.contest as TestContestListRes.Data.Result
                        it.context.startActivity(
                            Intent(
                                it.context, InformationActivity::class.java
                            ).putExtra(
                                "instruction",
                                contest.Instructions ?: ""
                            ).putExtra(
                                "test_id",
                                contest.testId ?: ""
                            ).putExtra(
                                "list_size",
                                if (absoluteAdapterPosition == 0) absoluteAdapterPosition + 1 else absoluteAdapterPosition
                            )
                                .putExtra("examId", contest.examId ?: "")
                        )
                    }
                }
            }
        }

    }

    override fun onResume() {
        super.onResume()
        try {
            // Refresh data when fragment becomes visible
            refreshData()
            // Note: updateStartTestButtonVisibility() will be called from setupAdapter() after data is loaded
            // This prevents race conditions where button visibility is updated before data is available
        } catch (e: Exception) {
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} " + e.message)
        }
    }

    override fun onPause() {
        super.onPause()
        // Cancel timers when fragment is paused
//        startTestTimer?.cancel()
//        isButtonVisibilityTimerRunning = false
    }

    override fun onDestroy() {
        super.onDestroy()
        // Cancel timers when fragment is destroyed
        startTestTimer?.cancel()
        isButtonVisibilityTimerRunning = false
    }

    fun refreshData() {
        myContestList()
//        observer()
    }

    fun updateTimerDisplay(timerText: String) {
        try {
            binding.tvCountdownTimer.post {
                binding.tvCountdownTimer.text = timerText
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun requestTimerUpdateFromActivity() {
        try {
            // Get the parent activity and request timer update
            val activity = requireActivity()
            if (activity is ContestsListActivity) {
                // The activity should update the fragment timer when it receives this request
                activity.updateFragmentTimer()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateStartTestButtonVisibility() {
        Log.d("StartButtonDebug", "=== SIMPLE BUTTON LOGIC ===")

        // Check if user has joined any contest
        if (contestList.isNullOrEmpty()) {
            Log.d("StartButtonDebug", "No contests joined, hiding button")
            binding.btnStartTest.visibility = View.GONE
            return
        }

        // Get contest start time - use contestStartEpoch from API response
        val contest = contestList?.firstOrNull()

        Log.d("StartButtonDebug", "Raw contestStartEpoch: ${contest?.testData?.contestStartEpoch}")
        Log.d("StartButtonDebug", "Raw conteststartTime: ${contest?.testData?.conteststartTime}")
        Log.d("StartButtonDebug", "Raw finalTime: ${contest?.finalTime}")

        val currentMillis = System.currentTimeMillis()
        var startMillis = 0L

        // Use contestStartEpoch if available (preferred method)
        val contestStartEpoch = contest?.testData?.contestStartEpoch
        if (!contestStartEpoch.isNullOrEmpty()) {
            // Convert from microseconds to milliseconds
            startMillis = contestStartEpoch.toLongOrNull()?.div(1000) ?: 0L
            Log.d("StartButtonDebug", "Using contestStartEpoch: $startMillis")
        } else {
            // Fallback to other methods
            val contestStartTime =
                contest?.testData?.conteststartTime ?: contest?.finalTime?.toString()

            if (contestStartTime.isNullOrEmpty()) {
                Log.d("StartButtonDebug", "No start time found, hiding button")
                binding.btnStartTest.visibility = View.GONE
                return
            }

            if (contestStartTime.matches(Regex("\\d+"))) {
                // It's a numeric string (epoch)
                startMillis = CommonUtil.epochSecondsToMillis(contestStartTime)
                Log.d("StartButtonDebug", "Using epoch conversion: $startMillis")
            } else {
                // It's a formatted time string, try to parse it
                val parsedTime = parseFormattedTime(contestStartTime)
                if (parsedTime != null) {
                    startMillis = parsedTime
                    Log.d("StartButtonDebug", "Using parsed formatted time: $startMillis")
                } else {
                    Log.d("StartButtonDebug", "Could not parse time, hiding button")
                    binding.btnStartTest.visibility = View.GONE
                    return
                }
            }
        }

        val timeLeft = startMillis - currentMillis

        Log.d("StartButtonDebug", "Contest start: $startMillis")
        Log.d("StartButtonDebug", "Current time: $currentMillis")
        Log.d("StartButtonDebug", "Time left: $timeLeft ms (${timeLeft / 60000} minutes)")

        // Use same logic as home screen: Show button if within 3 minutes (180,000 ms)
        if (timeLeft in 1..180000) {
            binding.btnStartTest.visibility = View.VISIBLE
            Log.d("StartButtonDebug", "✅ SHOWING button (within 3 minutes)")
        } else {
            binding.btnStartTest.visibility = View.GONE
            Log.d("StartButtonDebug", "❌ HIDING button")
        }

        // Start timer for real-time updates
//        startButtonVisibilityTimer()
    }

    private fun startButtonVisibilityTimer() {
        // Cancel existing timer
        startTestTimer?.cancel()
        isButtonVisibilityTimerRunning = false

        // Get contest start time - use contestStartEpoch from API response
        val contest = contestList?.firstOrNull()

        val bufferTime = contest?.finalTime ?: 0L
        val bufferEndTime = bufferTime.minus(System.currentTimeMillis())
        Log.e("endTimee", "$bufferEndTime")

//        if (bufferEndTime > 0) {
        // Contest hasn't started yet - start countdown timer
        isButtonVisibilityTimerRunning = true
        startTestTimer = object : CountDownTimer(bufferEndTime, 1000) {
            override fun onTick(millisUntilFinished: Long) {

                val liveStreamingSec =
                    (contest?.contestData?.liveStreamingTime ?: "${2 * 60} sec").replace(" sec", "")
                        .trim().toLong()

                millisUntilFinished?.div(1000)?.let {
                    Log.e("timer", "$it")
                    if (contest?.contestData?.liveStreamingTime.isNullOrEmpty()) {
                        if (it < 5 * 60) {
                            binding.btnStartTest.visibility = View.VISIBLE
                        } else binding.btnStartTest.visibility = View.GONE
                    } else {
                        if (it < ((3 * 60).plus(liveStreamingSec))) {
                            binding.btnStartTest.visibility = View.VISIBLE
                        } else binding.btnStartTest.visibility = View.GONE
                    }
                }

                // Use same logic as home screen
                /*val isBeforeTestStart = millisUntilFinished <= 180000 && millisUntilFinished > 0 // Within 3 minutes before start
                val isDuringBuffer = currentTime >= startMillis && currentTime <= bufferEndTime

                if (isBeforeTestStart || isDuringBuffer) {
                    binding.btnStartTest.visibility = View.VISIBLE
                } else {
                    binding.btnStartTest.visibility = View.GONE
                }*/
            }

            override fun onFinish() {
                binding.btnStartTest.visibility = View.GONE
                isButtonVisibilityTimerRunning = false
            }
        }
        startTestTimer?.start()
        /*} else {
            // Contest has already started - check if in buffer period
            val currentTime = System.currentTimeMillis()
            val isInBufferPeriod = currentTime >= startMillis && currentTime <= bufferEndTime

            if (isInBufferPeriod) {
                binding.btnStartTest.visibility = View.VISIBLE

                val remainingBufferTime = bufferEndTime - currentTime
                if (remainingBufferTime > 0) {
                    object : CountDownTimer(remainingBufferTime, 1000) {
                        override fun onTick(millisUntilFinished: Long) {
                            binding.btnStartTest.visibility = View.VISIBLE
                        }

                        override fun onFinish() {
                            binding.btnStartTest.visibility = View.GONE
                            isButtonVisibilityTimerRunning = false
                        }
                    }.start()
                }
            } else {
                binding.btnStartTest.visibility = View.GONE
            }
        }*//*} else {
            // Contest has already started - check if in buffer period
            val currentTime = System.currentTimeMillis()
            val isInBufferPeriod = currentTime >= startMillis && currentTime <= bufferEndTime

            if (isInBufferPeriod) {
                binding.btnStartTest.visibility = View.VISIBLE

                val remainingBufferTime = bufferEndTime - currentTime
                if (remainingBufferTime > 0) {
                    object : CountDownTimer(remainingBufferTime, 1000) {
                        override fun onTick(millisUntilFinished: Long) {
                            binding.btnStartTest.visibility = View.VISIBLE
                        }

                        override fun onFinish() {
                            binding.btnStartTest.visibility = View.GONE
                            isButtonVisibilityTimerRunning = false
                        }
                    }.start()
                }
            } else {
                binding.btnStartTest.visibility = View.GONE
            }
        }*/
    }

    private fun startCountdownTimer() {
        // DISABLED: Let ContestsListActivity timer handle everything
        // The ContestsListActivity timer is properly implemented with 2-minute buffer

        // Don't start any timer - let ContestsListActivity handle it
        return
    }


    private fun parseFormattedTime(formattedTime: String?): Long? {
        if (formattedTime.isNullOrEmpty()) return null

        try {
            // Parse time like "4:00 AM" or "4:00 PM"
            val timePattern = Regex("(\\d{1,2}):(\\d{2})\\s*(AM|PM)", RegexOption.IGNORE_CASE)
            val match = timePattern.find(formattedTime)

            if (match != null) {
                val hour = match.groupValues[1].toInt()
                val minute = match.groupValues[2].toInt()
                val ampm = match.groupValues[3].uppercase()

                // Convert to 24-hour format
                var hour24 = hour
                if (ampm == "PM" && hour != 12) {
                    hour24 += 12
                } else if (ampm == "AM" && hour == 12) {
                    hour24 = 0
                }

                // Get today's date and set the time
                val calendar = java.util.Calendar.getInstance()
                calendar.set(java.util.Calendar.HOUR_OF_DAY, hour24)
                calendar.set(java.util.Calendar.MINUTE, minute)
                calendar.set(java.util.Calendar.SECOND, 0)
                calendar.set(java.util.Calendar.MILLISECOND, 0)

                // For contests, assume they are for today unless it's very early morning
                // Only move to tomorrow if it's past midnight and the contest time is early morning
                val currentHour =
                    java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                if (currentHour >= 0 && currentHour < 6 && hour24 >= 0 && hour24 < 6) {
                    // If it's early morning (0-6 AM) and contest is also early morning, assume it's for today
                    // Don't add a day
                } else if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    // Only move to tomorrow if the time has clearly passed
                    calendar.add(java.util.Calendar.DAY_OF_MONTH, 1)
                }

                val result = calendar.timeInMillis
                // Don't add buffer here - the buffer is handled in the button visibility logic
                return result
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return null
    }


    fun convertCrosscutOffList(sourceList: ArrayList<MyTestMainFragListRes.Data.Result.ContestData.CrosscutOff>?): ArrayList<TestContestListRes.Data.Result.CrosscutOff>? {
        return sourceList?.map { source ->
            TestContestListRes.Data.Result.CrosscutOff(
                _id = source._id,
                candidateAmount = source.candidateAmount as? Int,
                cutoffMarks = source.cutoffMarks as? Int,
                prizeAmount = source.prizeAmount as? Int
            )
        }?.let { ArrayList(it) }
    }

    fun convertRangeAmountList(sourceList: ArrayList<MyTestMainFragListRes.Data.Result.ContestData.RangeAmount>?): ArrayList<TestContestListRes.Data.Result.RangeAmount>? {
        return sourceList?.map { source ->
            TestContestListRes.Data.Result.RangeAmount(
                _id = source._id,
                amount = source.amount,
                higerRange = source.higerRange,
                lowerRange = source.lowerRange
            )
        }?.let { ArrayList(it) }
    }

    fun convertJoinedToTestContest(joinedContest: MyTestMainFragListRes.Data.Result): TestContestListRes.Data.Result {
        // Debug: Log the raw data from joined contest
        Log.d("JoinedContestDebug", "=== RAW JOINED CONTEST DATA ===")
        Log.d("JoinedContestDebug", "Contest: ${joinedContest.contestData?.testTitle}")
        Log.d(
            "JoinedContestDebug",
            "sumOfAllPrizeAmount: ${joinedContest.contestData?.sumOfAllPrizeAmount}"
        )
        Log.d(
            "JoinedContestDebug",
            "prizeRanges from API: ${joinedContest.contestData?.prizeRanges}"
        )
        Log.d(
            "JoinedContestDebug",
            "prizeRanges size: ${joinedContest.contestData?.prizeRanges?.size ?: 0}"
        )
        Log.d("JoinedContestDebug", "spots: ${joinedContest.contestData?.spots}")
        Log.d(
            "JoinedContestDebug",
            "spots.totalNoOfSpots: ${joinedContest.contestData?.spots?.totalNoOfSpots}"
        )
        Log.d(
            "JoinedContestDebug",
            "studentEntrySpotsNo: ${joinedContest.contestData?.studentEntrySpotsNo}"
        )
        Log.d("JoinedContestDebug", "=== END RAW DATA ===")

        // Create a TestContestListRes.Data.Result from the joined contest data
        return TestContestListRes.Data.Result(
            Guide1 = ArrayList(),
            Instructions = joinedContest.contestData?.Instructions,
            __v = joinedContest.__v,
            _id = joinedContest.contestId,
            addedId = joinedContest.contestData?.addedId,
            configureGuide = ArrayList(),
            contestCount = joinedContest.contestData?.contestCount,
            contestNo = joinedContest.contestData?.contestNo,
            conteststartTime = joinedContest.testData?.conteststartTime,
            contestStatus = null,
            createdAt = joinedContest.createdAt,
            crosscutOff = convertCrosscutOffList(joinedContest.contestData?.crosscutOff),
            cutofMarks = joinedContest.contestData?.cutofMarks as? Int,
            dreamCandidateAmount = joinedContest.contestData?.dreamCandidateAmount?.toIntOrNull(),
            dreamCandidatePrizeAmount = joinedContest.contestData?.dreamCandidatePrizeAmount,
            cutoffMarks = emptyList(),
            entryFee = TestContestListRes.Data.Result.EntryFee(
                discount = joinedContest.contestData?.entryFee?.discount,
                entryFee = joinedContest.contestData?.entryFee?.entryFee,
                noEntryFee = joinedContest.contestData?.entryFee?.noEntryFee
            ),
            examCategory = null,
            examId = joinedContest.examId,
            instruction = joinedContest.testData?.instructions,
            isActive = joinedContest.contestData?.isActive,
            isDeleted = joinedContest.contestData?.isDeleted,
            liveStreaming = joinedContest.contestData?.liveStreaming,
            liveStreamingLink = joinedContest.contestData?.liveStreamingLink,
            maxRank = joinedContest.contestData?.maxRank as? Int,
            minRank = joinedContest.contestData?.minRank as? Int,
            prizeAmount = if (joinedContest.contestData?.prizeType == "custom") {
                // For custom contests, use sumOfAllPrizeAmount as the main prize amount
                joinedContest.contestData?.sumOfAllPrizeAmount?.toString()
            } else {
                // For other contest types, use prizeAmount
                joinedContest.contestData?.prizeAmount
            },
            prizeType = joinedContest.contestData?.prizeType,
            quesPaperId = joinedContest.questionId,
            rangeAmount = convertRangeAmountList(joinedContest.contestData?.rangeAmount),
            repeatContestDaily = joinedContest.contestData?.repeatContestDaily,
            spots = TestContestListRes.Data.Result.Spots(
                openToAll = joinedContest.contestData?.spots?.openToAll,
                totalNoOfSpots = joinedContest.contestData?.spots?.totalNoOfSpots
            ),
            testDuration = joinedContest.testData?.duration,
            testId = joinedContest.testId,
            testStartTime = null,
            startDate = joinedContest.testData?.startDate,
            testSubTitle = joinedContest.testData?.testsubTitle,
            testTitle = joinedContest.contestData?.testTitle,
            totalMarks = joinedContest.testData?.totalMarks?.toString(),
            totalQuestion = joinedContest.testData?.questions?.toString(),
            questions = joinedContest.testData?.questions,
            duration = joinedContest.testData?.duration,
            updatedAt = joinedContest.updatedAt,
            testData = TestContestListRes.Data.Result.TestData(
                _id = joinedContest.testId ?: "",
                addedId = joinedContest.testData?.addedId ?: "",
                examId = joinedContest.examId ?: "",
                testNo = joinedContest.testData?.testNo ?: "",
                testTitle = joinedContest.testData?.testTitle ?: "",
                testsubTitle = joinedContest.testData?.testsubTitle ?: "",
                duration = joinedContest.testData?.duration ?: "",
                questions = joinedContest.testData?.questions ?: 0,
                totalMarks = joinedContest.testData?.totalMarks ?: 0,
                startDate = joinedContest.testData?.startDate ?: "",
                teststartTime = joinedContest.testData?.teststartTime ?: "",
                conteststartTime = joinedContest.testData?.conteststartTime ?: "",
                repeat = joinedContest.testData?.repeat ?: "",
                instructions = joinedContest.testData?.instructions ?: "",
                configureGuide = emptyList<TestContestListRes.Data.Result.ConfigureGuide>(),
                negativeMarks = 0,
                addedContest = joinedContest.testData?.addedContest ?: 0,
                contestIsadded = joinedContest.testData?.contestIsadded ?: false,
                contestStatus = joinedContest.testData?.contestStatus ?: "",
                practiceStatus = joinedContest.testData?.practiceStatus ?: "",
                isActive = joinedContest.testData?.isActive ?: true,
                isDeleted = joinedContest.testData?.isDeleted ?: false,
                createdAt = joinedContest.testData?.createdAt ?: "",
                updatedAt = joinedContest.testData?.updatedAt ?: "",
                __v = joinedContest.testData?.__v ?: 0
            ),
            studentEntrySpotsNo = joinedContest.contestData?.studentEntrySpotsNo,
            hasUserEntered = true,
            totalPrizeAmount = if (joinedContest.contestData?.prizeType == "custom") {
                // For custom contests, use sumOfAllPrizeAmount
                joinedContest.contestData?.sumOfAllPrizeAmount.also {
                    Log.d(
                        "JoinedContestDebug",
                        "Setting totalPrizeAmount (custom contest sum): $it for contest: ${joinedContest.contestData?.testTitle}"
                    )
                }
            } else {
                // For other contest types, use prizeAmount
                joinedContest.contestData?.prizeAmount?.toIntOrNull().also {
                    Log.d(
                        "JoinedContestDebug",
                        "Setting totalPrizeAmount (dream/other contest): $it for contest: ${joinedContest.contestData?.testTitle}"
                    )
                }
            },
            prizeRanges = (joinedContest.contestData?.prizeRanges
                ?: convertRangeAmountToPrizeRanges(joinedContest.contestData?.rangeAmount)).also {
                Log.d(
                    "JoinedContestDebug",
                    "Setting prizeRanges: $it for contest: ${joinedContest.contestData?.testTitle}"
                )
            },
            solutionData = null // Joined contests don't have solutionData from this API
        )
    }

    private fun convertRangeAmountToPrizeRanges(rangeAmountList: ArrayList<MyTestMainFragListRes.Data.Result.ContestData.RangeAmount>?): ArrayList<TestContestListRes.Data.Result.PrizeRange> {
        val prizeRanges = ArrayList<TestContestListRes.Data.Result.PrizeRange>()

        Log.d("ConversionDebug", "=== CONVERTING RANGE AMOUNT TO PRIZE RANGES ===")
        Log.d("ConversionDebug", "Input rangeAmountList size: ${rangeAmountList?.size ?: 0}")
        Log.d("ConversionDebug", "Input rangeAmountList: $rangeAmountList")

        rangeAmountList?.forEach { rangeAmount ->
            val prizeRange = TestContestListRes.Data.Result.PrizeRange(
                lowerRange = rangeAmount.lowerRange ?: 0,
                higherRange = rangeAmount.higerRange
                    ?: 0, // Note: using higerRange (typo in original)
                sameAsLowerRange = false,
                prizeAmount = rangeAmount.amount ?: 0,
                _id = rangeAmount._id ?: ""
            )
            prizeRanges.add(prizeRange)
            Log.d(
                "ConversionDebug",
                "Converted prize range: lowerRange=${prizeRange.lowerRange}, higherRange=${prizeRange.higherRange}, prizeAmount=${prizeRange.prizeAmount}"
            )
        }

        Log.d("ConversionDebug", "Output prizeRanges size: ${prizeRanges.size}")
        Log.d("ConversionDebug", "Output prizeRanges: $prizeRanges")
        Log.d("ConversionDebug", "=== END CONVERSION ===")

        return prizeRanges
    }
}
