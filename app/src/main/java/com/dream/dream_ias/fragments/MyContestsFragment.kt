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
    private var countdownTimer: CountDownTimer? = null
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

        // Initialize timer display with a default value to ensure it's visible
        binding.tvCountdownTimer.text = "Loading..."
        Log.d("CountdownTimer", "Timer initialized with Loading...")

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
        myContestList()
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
                        contestList = it.value.data?.result ?: ArrayList()
                        Log.d(
                            "CountdownTimer",
                            "Joined contests updated: ${contestList?.size ?: 0}"
                        )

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
                            Log.d("SolutionDataDebug", "SolutionData PDF: ${contest.solutionData?.pdf}")
                            Log.d("SolutionDataDebug", "SolutionData Link: ${contest.solutionData?.link}")
                            Log.d("SolutionDataDebug", "SolutionData Available: ${contest.solutionData?.solAvailable}")
                        }
                        Log.d("SolutionDataDebug", "=== END SOLUTION DATA ===")
                        
                        // Keep individual contest totalPrizeAmount values (don't override with SumofAlltotalPrizeAmount)
                        // Each contest should use its own totalPrizeAmount from the API response
                        
                        Log.d(
                            "CountdownTimer",
                            "Available contests updated: ${availableContestList?.size ?: 0}"
                        )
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
        Log.d("ContestFiltering", "Joined contests: ${contestList?.size ?: 0}, Available contests: ${availableContestList?.size ?: 0}")

        adapter.set(combinedList)

        if (combinedList.isEmpty()) {
            binding.lottieEmpty.visibility = View.VISIBLE
            binding.rvList.visibility = View.GONE
        } else {
            binding.lottieEmpty.visibility = View.GONE
            binding.rvList.visibility = View.VISIBLE
        }

        // Update Start Test button visibility after setting up adapter
        Log.d("StartButton", "Calling updateStartTestButtonVisibility from setupAdapter")
        updateStartTestButtonVisibility()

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
                Log.d("JoinedContestCardDebug", "sumOfAllPrizeAmount: ${contest.contestData?.sumOfAllPrizeAmount}")
                Log.d("JoinedContestCardDebug", "prizeAmount: ${contest.contestData?.prizeAmount}")
                Log.d("JoinedContestCardDebug", "Displayed Amount: $totalAmount")
                Log.d("JoinedContestCardDebug", "=== END JOINED CONTEST CARD DEBUG ===")
            }

            if (contest.contestData?.studentEntrySpotsNo != null) {
                if (contest.contestData?.spots?.totalNoOfSpots == null) {
                    binding.indicator.visibility = View.GONE
                    binding.tvSpotLeft.visibility = View.GONE
                    binding.tvSpotCount.visibility = View.GONE
                } else {
                    binding.indicator.visibility = View.VISIBLE
                    binding.tvSpotLeft.visibility = View.VISIBLE
                    binding.tvSpotCount.visibility = View.VISIBLE
                    val totalSport = contest.contestData?.spots?.totalNoOfSpots ?: 0
                    val fillSport = contest.contestData?.studentEntrySpotsNo ?: 0
                    val leftSport = totalSport - fillSport
                    binding.tvSpotLeft.text = "$leftSport Spots Left"
                    binding.indicator.progress = updateProgress(
                        contest.contestData?.spots?.totalNoOfSpots ?: 0,
                        contest.contestData?.studentEntrySpotsNo ?: 0
                    )
                    binding.tvSpotCount.text =
                        "${contest.contestData?.spots?.totalNoOfSpots ?: 0} Spots"
                }
            } else {
                binding.tvSpotLeft.text =
                    "${contest.contestData?.spots?.totalNoOfSpots ?: 0} Spots Left"
                binding.indicator.progress = 0
                binding.tvSpotCount.text =
                    "${contest.contestData?.spots?.totalNoOfSpots ?: 0} Spots"
            }

            binding.tvTitle.text = contest.contestData?.testTitle ?: ""
            
            val entryFee = contest.contestData?.entryFee?.entryFee ?: 0
            val discount = contest.contestData?.entryFee?.discount ?: 0
            val finalPrice = entryFee - discount
            
            if (entryFee == 0) {
                // Free contest
                binding.tvEntry.text = "Entry: "
                binding.tvEntryAmount.text = "Free"
                binding.tvEntryAmount.setTextColor(androidx.core.content.ContextCompat.getColor(binding.root.context, com.dream.dream_ias.R.color.text_green))
                binding.tvEntryAmount.paintFlags = binding.tvEntryAmount.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvDiscountedPrice.visibility = View.GONE
            } else if (discount > 0) {
                // Contest with discount
                binding.tvEntry.text = "Entry: "
                binding.tvEntryAmount.text = "₹$entryFee"
                binding.tvEntryAmount.setTextColor(androidx.core.content.ContextCompat.getColor(binding.root.context, com.dream.dream_ias.R.color.text_green))
                binding.tvEntryAmount.paintFlags = binding.tvEntryAmount.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvDiscountedPrice.visibility = View.GONE
            } else {
                // Regular paid contest
                binding.tvEntry.text = "Entry: "
                binding.tvEntryAmount.text = "₹$entryFee"
                binding.tvEntryAmount.setTextColor(androidx.core.content.ContextCompat.getColor(binding.root.context, com.dream.dream_ias.R.color.text_green))
                binding.tvEntryAmount.paintFlags = binding.tvEntryAmount.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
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
            Log.d("DreamAspirantDebug", "Dream Candidate Prize Amount: ${contestData?.dreamCandidatePrizeAmount}")
            Log.d("DreamAspirantDebug", "Regular Prize Amount: ${contestData?.prizeAmount}")
            Log.d("DreamAspirantDebug", "Dream Candidate Prize Amount (int): ${contestData?.dreamCandidatePrizeAmount?.toIntOrNull()}")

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
                Log.d("DreamAspirantDebug", "SHOWING Dream Aspirant Prize: ₹${contestData?.dreamCandidatePrizeAmount ?: 0}")
            } else {
                binding.tvDreamCandidatePrize.visibility = View.GONE
                Log.d("DreamAspirantDebug", "HIDING Dream Aspirant Prize")
                // Show regular prize logic for non-dream contests
                if (contestData?.prizeType?.equals("crosscutOff") == true) {
                    if (contestData.dreamCandidatePrizeAmount.isNullOrEmpty()) {
                        binding.tvBottomPrice.text =
                            "₹${contestData.crosscutOff?.firstOrNull()?.prizeAmount ?: 0}"
                        Log.d("DreamAspirantDebug", "CrosscutOff - using crosscutOff prize: ₹${contestData.crosscutOff?.firstOrNull()?.prizeAmount ?: 0}")
                    } else {
                        binding.tvBottomPrice.text =
                            "₹${contestData.dreamCandidatePrizeAmount ?: 0}"
                        Log.d("DreamAspirantDebug", "CrosscutOff - using dream candidate prize: ₹${contestData.dreamCandidatePrizeAmount ?: 0}")
                    }
                } else if (contestData?.prizeType == "custom") {
                    // Custom Contest: Footer shows sumOfAllPrizeAmount for joined contests
                    val totalAmount = contestData.sumOfAllPrizeAmount ?: 0
                    binding.tvBottomPrice.text = "₹$totalAmount"
                    Log.d("DreamAspirantDebug", "Custom - using sumOfAllPrizeAmount: ₹$totalAmount")
                } else if (contestData?.prizeType == "dreamcandidate") {
                    // Dream Contest: Footer shows prizeAmount
                    binding.tvBottomPrice.text = "₹${contestData.prizeAmount ?: 0}"
                    Log.d("DreamAspirantDebug", "Dream Contest - using prizeAmount: ₹${contestData.prizeAmount ?: 0}")
                } else {
                    if (contestData?.dreamCandidatePrizeAmount.isNullOrEmpty()) {
                        binding.tvBottomPrice.text =
                            "₹${contestData?.rangeAmount?.firstOrNull()?.amount ?: 0}"
                        Log.d("DreamAspirantDebug", "Default - using range amount: ₹${contestData?.rangeAmount?.firstOrNull()?.amount ?: 0}")
                    } else {
                        binding.tvBottomPrice.text =
                            "₹${contestData?.dreamCandidatePrizeAmount ?: 0}"
                        Log.d("DreamAspirantDebug", "Default - using dream candidate prize: ₹${contestData?.dreamCandidatePrizeAmount ?: 0}")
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

            val spots = contest.spots
            val totalSpots = spots?.totalNoOfSpots
            if (totalSpots != null) {
                binding.indicator.visibility = View.VISIBLE
                binding.tvSpotLeft.visibility = View.VISIBLE
                binding.tvSpotCount.visibility = View.VISIBLE
                val fillSport = contest.studentEntrySpotsNo ?: 0
                val leftSport = totalSpots - fillSport
                binding.tvSpotLeft.text = "$leftSport Spots Left"
                binding.indicator.progress = updateProgress(totalSpots, fillSport)
                binding.tvSpotCount.text = "$totalSpots Spots"
            } else {
                binding.indicator.visibility = View.GONE
                binding.tvSpotLeft.visibility = View.GONE
                binding.tvSpotCount.visibility = View.GONE
            }

            binding.tvTitle.text = contest.testTitle ?: ""
            
            val entryFee = contest.entryFee?.entryFee ?: 0
            val discount = contest.entryFee?.discount ?: 0
            val finalPrice = entryFee - discount
            
            if (entryFee == 0) {
                // Free contest
                binding.tvEntry.text = "Entry: "
                binding.tvEntryAmount.text = "Free"
                binding.tvEntryAmount.setTextColor(androidx.core.content.ContextCompat.getColor(binding.root.context, com.dream.dream_ias.R.color.text_green))
                binding.tvEntryAmount.paintFlags = binding.tvEntryAmount.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvDiscountedPrice.visibility = View.GONE
            } else if (discount > 0) {
                // Contest with discount
                binding.tvEntry.text = "Entry: "
                binding.tvEntryAmount.text = "₹$entryFee"
                binding.tvEntryAmount.setTextColor(androidx.core.content.ContextCompat.getColor(binding.root.context, com.dream.dream_ias.R.color.text_green))
                binding.tvEntryAmount.paintFlags = binding.tvEntryAmount.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvDiscountedPrice.visibility = View.GONE
            } else {
                // Regular paid contest
                binding.tvEntry.text = "Entry: "
                binding.tvEntryAmount.text = "₹$entryFee"
                binding.tvEntryAmount.setTextColor(androidx.core.content.ContextCompat.getColor(binding.root.context, com.dream.dream_ias.R.color.text_green))
                binding.tvEntryAmount.paintFlags = binding.tvEntryAmount.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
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
            Log.d("DreamAspirantDebug", "Dream Candidate Prize Amount: ${contest.dreamCandidatePrizeAmount}")
            Log.d("DreamAspirantDebug", "Regular Prize Amount: ${contest.prizeAmount}")
            Log.d("DreamAspirantDebug", "Dream Candidate Prize Amount (int): ${contest.dreamCandidatePrizeAmount?.toIntOrNull()}")

            val shouldShowDreamPrize = isDreamContestForPrize
            Log.d("DreamAspirantDebug", "Should show dream prize: $shouldShowDreamPrize")

            if (shouldShowDreamPrize) {
                // Commented out for now - Dream Aspirant Prize should not be shown
                // binding.tvDreamCandidatePrize.visibility = View.VISIBLE
                // binding.tvDreamCandidatePrize.text = "₹${contest.dreamCandidatePrizeAmount ?: 0}"
                binding.tvBottomPrice.text = "₹${contest.prizeAmount ?: 0}"
                Log.d("DreamAspirantDebug", "✅ SHOWING Dream Aspirant Prize: ₹${contest.dreamCandidatePrizeAmount ?: 0}")
            } else {
                binding.tvDreamCandidatePrize.visibility = View.GONE
                Log.d("DreamAspirantDebug", "❌ HIDING Dream Aspirant Prize")
                if (contest.prizeType?.equals("crosscutOff") == true) {
                    if (contest.dreamCandidatePrizeAmount.isNullOrEmpty()) {
                        binding.tvBottomPrice.text =
                            "₹${contest.cutoffMarks?.firstOrNull()?.prizeAmount ?: 0}"
                        Log.d("DreamAspirantDebug", "CrosscutOff - using cutoffMarks prize: ₹${contest.cutoffMarks?.firstOrNull()?.prizeAmount ?: 0}")
                    } else {
                        binding.tvBottomPrice.text = "₹${contest.dreamCandidatePrizeAmount ?: 0}"
                        Log.d("DreamAspirantDebug", "CrosscutOff - using dream candidate prize: ₹${contest.dreamCandidatePrizeAmount ?: 0}")
                    }
                } else if (contest.prizeType == "custom") {
                    // Custom Contest: Footer shows prizeRanges[0].prizeAmount
                    binding.tvBottomPrice.text = "₹${contest.prizeRanges?.firstOrNull()?.prizeAmount ?: 0}"
                    Log.d("DreamAspirantDebug", "Custom - using prizeRanges[0].prizeAmount: ₹${contest.prizeRanges?.firstOrNull()?.prizeAmount ?: 0}")
                } else if (contest.prizeType == "dreamcandidate") {
                    // Dream Contest: Footer shows prizeAmount
                    binding.tvBottomPrice.text = "₹${contest.prizeAmount ?: 0}"
                    Log.d("DreamAspirantDebug", "Dream Contest - using prizeAmount: ₹${contest.prizeAmount ?: 0}")
                } else {
                    // Only show Dream Aspirant Prize for non-dream contests when there's a specific DA prize different from regular prize
                    if (contest.dreamCandidatePrizeAmount != null && contest.dreamCandidatePrizeAmount?.toInt() != 0 &&
                        contest.dreamCandidatePrizeAmount?.toInt() != contest.prizeAmount?.toIntOrNull()
                    ) {
                        binding.tvBottomPrice.text = "₹${contest.dreamCandidatePrizeAmount ?: 0}"
                        Log.d("DreamAspirantDebug", "Default - using dream candidate prize (different from regular): ₹${contest.dreamCandidatePrizeAmount ?: 0}")
                    } else {
                        binding.tvBottomPrice.text =
                            "₹${contest.prizeRanges?.firstOrNull()?.prizeAmount ?: 0}"
                        Log.d("DreamAspirantDebug", "Default - using prize ranges amount: ₹${contest.prizeRanges?.firstOrNull()?.prizeAmount ?: 0}")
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
                        Log.d("JoinedContestDebug", "totalPrizeAmount: ${testContest.totalPrizeAmount}")
                        Log.d("JoinedContestDebug", "prizeRanges: ${testContest.prizeRanges}")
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
        startTestTimer?.cancel()
        countdownTimer?.cancel()
        isButtonVisibilityTimerRunning = false
    }

    override fun onDestroy() {
        super.onDestroy()
        // Cancel timers when fragment is destroyed
        startTestTimer?.cancel()
        countdownTimer?.cancel()
        isButtonVisibilityTimerRunning = false
    }

    fun refreshData() {
        myContestList()
        observer()
    }

    private fun updateStartTestButtonVisibility() {
        Log.d("StartButton", "=== START BUTTON VISIBILITY DEBUG ===")
        
        // Check if user has joined at least one contest
        val hasJoinedContest = !contestList.isNullOrEmpty()
        Log.d("StartButton", "Has joined contest: $hasJoinedContest")
        Log.d("StartButton", "Contest list size: ${contestList?.size ?: 0}")
        Log.d("StartButton", "Available contest list size: ${availableContestList?.size ?: 0}")

        if (!hasJoinedContest) {
            // Hide button if no contests are joined
            Log.d("StartButton", "No contests joined, hiding button")
            binding.btnStartTest.visibility = View.GONE
            return
        }

        // Get the contest start time from the first joined contest
        val contest = contestList?.firstOrNull()
        val contestStartTime = contest?.finalTime?.toString()
        val formattedStartTime = contest?.testData?.conteststartTime
        
        Log.d("StartButton", "Contest title: ${contest?.testData?.testTitle}")
        Log.d("StartButton", "Formatted start time: $formattedStartTime")
        Log.d("StartButton", "Epoch start time from finalTime: $contestStartTime")
        
        // If finalTime is null, try to find the epoch timestamp from available contests
        var actualContestStartTime = contestStartTime
        if (actualContestStartTime.isNullOrEmpty()) {
            Log.d("StartButton", "finalTime is null, looking for epoch timestamp in available contests")
            // Find the same test in available contests to get the epoch timestamp
            val sameTestContest = availableContestList?.find { availableContest ->
                availableContest.testId == contest?.testId
            }
            actualContestStartTime = sameTestContest?.conteststartTime
            Log.d("StartButton", "Found epoch timestamp from available contest: $actualContestStartTime")
        }
        
        if (actualContestStartTime.isNullOrEmpty()) {
            Log.d("StartButton", "No valid start time found, trying to parse formatted time")
            // Try to parse the formatted time string as a last resort
            val parsedTime = parseFormattedTime(formattedStartTime)
            if (parsedTime != null) {
                actualContestStartTime = parsedTime.toString()
                Log.d("StartButton", "Parsed formatted time: $formattedStartTime -> $actualContestStartTime")
            } else {
                // If we can't determine the start time and available contest list is not loaded yet,
                // don't hide the button - wait for data to be loaded
                if (availableContestList.isNullOrEmpty()) {
                    Log.d("StartButton", "Could not parse formatted time and available contest list is empty, keeping current button state")
                    return
                } else {
                    Log.d("StartButton", "Could not parse formatted time and no available contests found, hiding button")
                    binding.btnStartTest.visibility = View.GONE
                    return
                }
            }
        }

        // Apply the same time-based logic as SubHomeFragment
        val currentMillis = System.currentTimeMillis()
        val startMillis = CommonUtil.epochSecondsToMillis(actualContestStartTime)
        val timeLeft = startMillis - currentMillis

        // Get test duration from the first joined contest
        val testDuration = contestList?.firstOrNull()?.testData?.duration

        // Calculate test end time and 2-minute buffer period
        val testDurationMillis = testDuration?.toLongOrNull()?.times(1000) ?: 0L
        val testEndTime = startMillis + testDurationMillis
        val bufferStartTime = testEndTime
        val bufferEndTime = testEndTime + (2 * 60 * 1000) // 2 minutes buffer
        val currentTime = currentMillis

        Log.d("StartButton", "Current time: $currentMillis")
        Log.d("StartButton", "Start time: $startMillis")
        Log.d("StartButton", "Time left: $timeLeft ms (${timeLeft / 60000} minutes)")
        Log.d("StartButton", "Test duration: $testDuration minutes")
        Log.d("StartButton", "Test duration in millis: $testDurationMillis")
        Log.d("StartButton", "Test end time: $testEndTime")
        Log.d("StartButton", "Buffer period: $bufferStartTime to $bufferEndTime")
        
        // Convert timestamps to readable format for debugging
        val currentTimeStr = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(currentMillis))
        val startTimeStr = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(startMillis))
        val endTimeStr = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(testEndTime))
        val bufferEndTimeStr = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(bufferEndTime))
        
        Log.d("StartButton", "Current time (readable): $currentTimeStr")
        Log.d("StartButton", "Start time (readable): $startTimeStr")
        Log.d("StartButton", "End time (readable): $endTimeStr")
        Log.d("StartButton", "Buffer end time (readable): $bufferEndTimeStr")

        // Use the same simple logic as SubHomeFragment
        // Show button if:
        // 1. 1-3 minutes before test starts, OR
        // 2. During 2-minute buffer period after test ends
        val isBeforeTestStart = timeLeft in 1..180000 // 3 minutes before start (same as SubHomeFragment)
        val isDuringBuffer = currentTime >= bufferStartTime && currentTime <= bufferEndTime

        Log.d("StartButton", "Is before test start (1-3 min): $isBeforeTestStart")
        Log.d("StartButton", "Is during buffer period: $isDuringBuffer")

        if (isBeforeTestStart || isDuringBuffer) {
            binding.btnStartTest.visibility = View.VISIBLE
            Log.d("StartButton", "✅ SHOWING Start Test button")
        } else {
            binding.btnStartTest.visibility = View.GONE
            Log.d("StartButton", "❌ HIDING Start Test button")
        }

        // Start timer to update button visibility in real-time
        startButtonVisibilityTimer(timeLeft)
    }

    private fun startButtonVisibilityTimer(timeLeft: Long) {
        // Cancel existing timer
        startTestTimer?.cancel()
        isButtonVisibilityTimerRunning = false

        // Get test duration to calculate total timer duration
        val contest = contestList?.firstOrNull()
        var contestStartTime = contest?.finalTime?.toString()
        
        // If finalTime is null, try to find the epoch timestamp from available contests
        if (contestStartTime.isNullOrEmpty()) {
            val sameTestContest = availableContestList?.find { availableContest ->
                availableContest.testId == contest?.testId
            }
            contestStartTime = sameTestContest?.conteststartTime
            
            // If still null, try to parse the formatted time string
            if (contestStartTime.isNullOrEmpty()) {
                val formattedStartTime = contest?.testData?.conteststartTime
                val parsedTime = parseFormattedTime(formattedStartTime)
                if (parsedTime != null) {
                    contestStartTime = parsedTime.toString()
                }
            }
        }
        
        val testDuration = contestList?.firstOrNull()?.testData?.duration
        val startMillis = CommonUtil.epochSecondsToMillis(contestStartTime)
        val testDurationMillis = testDuration?.toLongOrNull()?.times(1000) ?: 0L
        val testEndTime = startMillis + testDurationMillis
        val bufferEndTime = testEndTime + (2 * 60 * 1000) // 2 minutes buffer
        val currentTime = System.currentTimeMillis()

        // Calculate total timer duration: from now until end of 2-minute buffer
        val totalTimerDuration = bufferEndTime - currentTime

        Log.d("StartButton", "Button visibility timer - total duration: ${totalTimerDuration}ms")

        if (totalTimerDuration > 0) {
            isButtonVisibilityTimerRunning = true
            startTestTimer = object : CountDownTimer(totalTimerDuration, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    // Get current time for calculations
                    val currentTime = System.currentTimeMillis()
                    val contest = contestList?.firstOrNull()
                    var contestStartTime = contest?.finalTime?.toString()
                    
                    // If finalTime is null, try to find the epoch timestamp from available contests
                    if (contestStartTime.isNullOrEmpty()) {
                        val sameTestContest = availableContestList?.find { availableContest ->
                            availableContest.testId == contest?.testId
                        }
                        contestStartTime = sameTestContest?.conteststartTime
                        
                        // If still null, try to parse the formatted time string
                        if (contestStartTime.isNullOrEmpty()) {
                            val formattedStartTime = contest?.testData?.conteststartTime
                            val parsedTime = parseFormattedTime(formattedStartTime)
                            if (parsedTime != null) {
                                contestStartTime = parsedTime.toString()
                            }
                        }
                    }
                    
                    val testDuration = contestList?.firstOrNull()?.testData?.duration
                    val startMillis = CommonUtil.epochSecondsToMillis(contestStartTime)
                    val testDurationMillis = testDuration?.toLongOrNull()?.times(1000) ?: 0L
                    val testEndTime = startMillis + testDurationMillis
                    val bufferStartTime = testEndTime
                    val bufferEndTime = testEndTime + (2 * 60 * 1000)

                    // Calculate time until test starts
                    val timeUntilStart = startMillis - currentTime

                    // Use the same simple logic as SubHomeFragment
                    // Show button if:
                    // 1. 1-3 minutes before test starts, OR
                    // 2. During 2-minute buffer period after test ends
                    val isBeforeTestStart = timeUntilStart in 1..180000 // 3 minutes before start
                    val isDuringBuffer =
                        currentTime >= bufferStartTime && currentTime <= bufferEndTime

                    if (isBeforeTestStart || isDuringBuffer) {
                        binding.btnStartTest.visibility = View.VISIBLE
                    } else {
                        binding.btnStartTest.visibility = View.GONE
                    }
                }

                override fun onFinish() {
                    // Hide button when 2-minute buffer period ends
                    Log.d("StartButton", "Button visibility timer finished, hiding button")
                    isButtonVisibilityTimerRunning = false
                    binding.btnStartTest.visibility = View.GONE
                }
            }
            startTestTimer?.start()
        } else {
            // If timer duration is 0 or negative, hide the button immediately
            Log.d("StartButton", "Timer duration is 0 or negative, hiding button immediately")
            binding.btnStartTest.visibility = View.GONE
        }
    }

    private fun startCountdownTimer() {
        // Cancel existing timer
        countdownTimer?.cancel()

        Log.d("CountdownTimer", "Starting countdown timer...")
        Log.d("CountdownTimer", "Joined contests: ${contestList?.size ?: 0}")
        Log.d("CountdownTimer", "Available contests: ${availableContestList?.size ?: 0}")

        // Find the next upcoming contest (same logic as individual test cards)
        var nextContestStartTime: String? = null
        var nextContestTitle: String? = null
        var earliestTime = Long.MAX_VALUE

        // Check joined contests
        contestList?.forEach { contest ->
            // Use finalTime (epoch timestamp) for joined contests instead of conteststartTime (formatted string)
            val contestStartTime = contest.finalTime?.toString()
            val formattedStartTime = contest.testData?.conteststartTime
            Log.d("CountdownTimer", "Joined contest: ${contest.testData?.testTitle}")
            Log.d("CountdownTimer", "  - finalTime: ${contest.finalTime}")
            Log.d("CountdownTimer", "  - conteststartTime: $formattedStartTime")
            Log.d("CountdownTimer", "  - testId: ${contest.testId}")
            
            if (!contestStartTime.isNullOrEmpty()) {
                val startMillis = CommonUtil.epochSecondsToMillis(contestStartTime)
                Log.d("CountdownTimer", "  - Using finalTime: $contestStartTime, startMillis: $startMillis")
                if (startMillis < earliestTime) {
                    earliestTime = startMillis
                    nextContestStartTime = contestStartTime
                    nextContestTitle = contest.testData?.testTitle ?: "Test"
                    Log.d("CountdownTimer", "New earliest joined contest: $nextContestTitle")
                }
            } else {
                Log.d("CountdownTimer", "  - finalTime is null, looking for fallback")
                // Try to find the same test in available contests to get the epoch timestamp
                val sameTestContest = availableContestList?.find { availableContest ->
                    availableContest.testId == contest.testId
                }
                if (sameTestContest != null) {
                    val fallbackStartTime = sameTestContest.conteststartTime
                    Log.d("CountdownTimer", "  - Found fallback from available contest: $fallbackStartTime")
                    if (!fallbackStartTime.isNullOrEmpty()) {
                        val startMillis = CommonUtil.epochSecondsToMillis(fallbackStartTime)
                        Log.d("CountdownTimer", "  - Using fallback: $fallbackStartTime, startMillis: $startMillis")
                        if (startMillis < earliestTime) {
                            earliestTime = startMillis
                            nextContestStartTime = fallbackStartTime
                            nextContestTitle = contest.testData?.testTitle ?: "Test"
                            Log.d("CountdownTimer", "New earliest joined contest (fallback): $nextContestTitle")
                        }
                    }
                } else {
                    Log.d("CountdownTimer", "  - No fallback found, trying to parse formatted time")
                    // Try to parse the formatted time string as a last resort
                    val parsedTime = parseFormattedTime(formattedStartTime)
                    if (parsedTime != null) {
                        Log.d("CountdownTimer", "  - Parsed formatted time: $formattedStartTime -> $parsedTime")
                        val startMillis = parsedTime
                        if (startMillis < earliestTime) {
                            earliestTime = startMillis
                            nextContestStartTime = parsedTime.toString()
                            nextContestTitle = contest.testData?.testTitle ?: "Test"
                            Log.d("CountdownTimer", "New earliest joined contest (parsed): $nextContestTitle")
                        }
                    } else {
                        Log.d("CountdownTimer", "  - Could not parse formatted time, skipping this contest")
                    }
                }
            }
        }

        // Check available contests
        availableContestList?.forEach { contest ->
            val contestStartTime = contest.conteststartTime
            if (!contestStartTime.isNullOrEmpty()) {
                val startMillis = CommonUtil.epochSecondsToMillis(contestStartTime)
                Log.d("CountdownTimer", "Available contest: ${contest.testTitle}, startTime: $contestStartTime, startMillis: $startMillis")
                if (startMillis < earliestTime) {
                    earliestTime = startMillis
                    nextContestStartTime = contestStartTime
                    nextContestTitle = contest.testTitle ?: "Test"
                    Log.d("CountdownTimer", "New earliest available contest: $nextContestTitle")
                }
            }
        }

        // Use the same logic as SubHomeFragment individual test cards
        if (nextContestStartTime != null) {
            val startMillis = CommonUtil.epochSecondsToMillis(nextContestStartTime)
            val currentMillis = System.currentTimeMillis()
            val time = startMillis - currentMillis
            
            Log.d("CountdownTimer", "=== TIMER CALCULATION DEBUG ===")
            Log.d("CountdownTimer", "Contest start time (epoch): $nextContestStartTime")
            Log.d("CountdownTimer", "Start time in millis: $startMillis")
            Log.d("CountdownTimer", "Current time in millis: $currentMillis")
            Log.d("CountdownTimer", "Time difference: ${time}ms")
            Log.d("CountdownTimer", "Time difference in minutes: ${time / 60000} minutes")
            Log.d("CountdownTimer", "Contest title: $nextContestTitle")

            if (time > 0) {
                Log.d("CountdownTimer", "Starting countdown timer for: $nextContestTitle")
                startTimer1(time, nextContestTitle ?: "Test")
            } else {
                // If time is negative (contest has started), show "Live"
                Log.d("CountdownTimer", "Contest has started, showing Live")
                Log.d("CountdownTimer", "Time is negative: ${time}ms (${time / 60000} minutes ago)")
                binding.tvCountdownTimer.text = "Live"
                // Start a continuous timer to keep checking if we should show countdown again
                startContinuousTimer()
            }
        } else {
            Log.d("CountdownTimer", "No contests found, showing No Contest")
            binding.tvCountdownTimer.text = "No Contest"
        }
    }


    private fun startTimer1(time: Long, tit: String) {
        Log.d("CountdownTimer", "Starting timer1: ${time}ms for test: $tit")
        countdownTimer?.cancel()
        countdownTimer = object : CountDownTimer(time, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val f: NumberFormat = DecimalFormat("00")
                val hours = millisUntilFinished / 3600000
                val min = millisUntilFinished / 60000 % 60
                val sec = millisUntilFinished / 1000 % 60

                val timerText = if (hours > 0) {
                    binding.root.context.getString(
                        R.string.hour_min_sec,
                        f.format(hours),
                        f.format(min),
                        f.format(sec)
                    )
                } else {
                    // Show popup at 20 seconds before start (optional - can remove if not needed)
                    if (millisUntilFinished in 1..20000) {
                        Log.d("CountdownTimer", "20 seconds before start - test: $tit")
                    }

                    binding.root.context.getString(
                        R.string.min_sec,
                        f.format(min),
                        f.format(sec)
                    )
                }
                
                Log.d("CountdownTimer", "Updating timer text: $timerText")
                binding.tvCountdownTimer.text = timerText
            }

            override fun onFinish() {
                try {
                    Log.d("CountdownTimer", "Timer finished, showing Live")
                    binding.tvCountdownTimer.text = "Live"
                    // Start continuous timer to check for other contests
                    startContinuousTimer()
                } catch (e: Exception) {
                    Log.e("CountdownTimer", "Error in timer finish", e)
                    e.printStackTrace()
                }
            }
        }.start()
        Log.d("CountdownTimer", "Timer started successfully")
    }

    private fun startContinuousTimer() {
        // Cancel existing continuous timer
        countdownTimer?.cancel()
        
        // Start a timer that checks every 5 seconds for upcoming contests
        countdownTimer = object : CountDownTimer(Long.MAX_VALUE, 5000) {
            override fun onTick(millisUntilFinished: Long) {
                // Check if there's a contest that should show countdown instead of "Live"
                checkForUpcomingContests()
            }

            override fun onFinish() {
                // This should never be called since we're using Long.MAX_VALUE
            }
        }.start()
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
                val currentHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                if (currentHour >= 0 && currentHour < 6 && hour24 >= 0 && hour24 < 6) {
                    // If it's early morning (0-6 AM) and contest is also early morning, assume it's for today
                    // Don't add a day
                } else if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    // Only move to tomorrow if the time has clearly passed
                    calendar.add(java.util.Calendar.DAY_OF_MONTH, 1)
                }
                
                val result = calendar.timeInMillis
                Log.d("CountdownTimer", "Parsed time details:")
                Log.d("CountdownTimer", "  - Input: $formattedTime")
                Log.d("CountdownTimer", "  - Parsed hour: $hour24, minute: $minute")
                Log.d("CountdownTimer", "  - Current time: ${System.currentTimeMillis()}")
                Log.d("CountdownTimer", "  - Parsed time: $result")
                Log.d("CountdownTimer", "  - Time difference: ${result - System.currentTimeMillis()} ms")
                Log.d("CountdownTimer", "  - Time difference: ${(result - System.currentTimeMillis()) / 60000} minutes")
                
                return result
            }
        } catch (e: Exception) {
            Log.e("CountdownTimer", "Error parsing formatted time: $formattedTime", e)
        }
        
        return null
    }

    private fun checkForUpcomingContests() {
        var nextContestStartTime: String? = null
        var nextContestTitle: String? = null
        var earliestTime = Long.MAX_VALUE

        // Check joined contests
        contestList?.forEach { contest ->
            // Use finalTime (epoch timestamp) for joined contests instead of conteststartTime (formatted string)
            val contestStartTime = contest.finalTime?.toString()
            if (!contestStartTime.isNullOrEmpty()) {
                val startMillis = CommonUtil.epochSecondsToMillis(contestStartTime)
                if (startMillis < earliestTime) {
                    earliestTime = startMillis
                    nextContestStartTime = contestStartTime
                    nextContestTitle = contest.testData?.testTitle ?: "Test"
                }
                } else {
                    // Try to find the same test in available contests to get the epoch timestamp
                    val sameTestContest = availableContestList?.find { availableContest ->
                        availableContest.testId == contest.testId
                    }
                    if (sameTestContest != null) {
                        val fallbackStartTime = sameTestContest.conteststartTime
                        if (!fallbackStartTime.isNullOrEmpty()) {
                            val startMillis = CommonUtil.epochSecondsToMillis(fallbackStartTime)
                            if (startMillis < earliestTime) {
                                earliestTime = startMillis
                                nextContestStartTime = fallbackStartTime
                                nextContestTitle = contest.testData?.testTitle ?: "Test"
                            }
                        }
                    } else {
                        // Try to parse the formatted time string as a last resort
                        val formattedStartTime = contest.testData?.conteststartTime
                        val parsedTime = parseFormattedTime(formattedStartTime)
                        if (parsedTime != null) {
                            val startMillis = parsedTime
                            if (startMillis < earliestTime) {
                                earliestTime = startMillis
                                nextContestStartTime = parsedTime.toString()
                                nextContestTitle = contest.testData?.testTitle ?: "Test"
                            }
                        }
                    }
                }
        }

        // Check available contests
        availableContestList?.forEach { contest ->
            val contestStartTime = contest.conteststartTime
            if (!contestStartTime.isNullOrEmpty()) {
                val startMillis = CommonUtil.epochSecondsToMillis(contestStartTime)
                if (startMillis < earliestTime) {
                    earliestTime = startMillis
                    nextContestStartTime = contestStartTime
                    nextContestTitle = contest.testTitle ?: "Test"
                }
            }
        }

        if (nextContestStartTime != null) {
            val time = CommonUtil.epochSecondsToMillis(nextContestStartTime) - System.currentTimeMillis()
            
            if (time > 0) {
                // Found a contest that should show countdown, restart the countdown timer
                Log.d("CountdownTimer", "Found upcoming contest, restarting countdown: ${time}ms")
                startTimer1(time, nextContestTitle ?: "Test")
            }
        }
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
        Log.d("JoinedContestDebug", "sumOfAllPrizeAmount: ${joinedContest.contestData?.sumOfAllPrizeAmount}")
        Log.d("JoinedContestDebug", "prizeRanges from API: ${joinedContest.contestData?.prizeRanges}")
        Log.d("JoinedContestDebug", "prizeRanges size: ${joinedContest.contestData?.prizeRanges?.size ?: 0}")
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
            prizeAmount = joinedContest.contestData?.prizeAmount,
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
            totalPrizeAmount = if (joinedContest.contestData?.prizeType == "dreamcandidate") {
                // For dream contests, use individual prize amount
                joinedContest.contestData?.prizeAmount?.toIntOrNull().also { 
                    Log.d("JoinedContestDebug", "Setting totalPrizeAmount (dream contest individual prize): $it for contest: ${joinedContest.contestData?.testTitle}")
                }
            } else {
                // For custom contests, use sumOfAllPrizeAmount
                joinedContest.contestData?.sumOfAllPrizeAmount.also { 
                    Log.d("JoinedContestDebug", "Setting totalPrizeAmount (custom contest sum): $it for contest: ${joinedContest.contestData?.testTitle}")
                }
            },
            prizeRanges = joinedContest.contestData?.prizeRanges.also { 
                Log.d("JoinedContestDebug", "Setting prizeRanges: $it for contest: ${joinedContest.contestData?.testTitle}")
            } ?: ArrayList(),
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
                higherRange = rangeAmount.higerRange ?: 0, // Note: using higerRange (typo in original)
                sameAsLowerRange = false,
                prizeAmount = rangeAmount.amount ?: 0,
                _id = rangeAmount._id ?: ""
            )
            prizeRanges.add(prizeRange)
            Log.d("ConversionDebug", "Converted prize range: lowerRange=${prizeRange.lowerRange}, higherRange=${prizeRange.higherRange}, prizeAmount=${prizeRange.prizeAmount}")
        }
        
        Log.d("ConversionDebug", "Output prizeRanges size: ${prizeRanges.size}")
        Log.d("ConversionDebug", "Output prizeRanges: $prizeRanges")
        Log.d("ConversionDebug", "=== END CONVERSION ===")
        
        return prizeRanges
    }
}
