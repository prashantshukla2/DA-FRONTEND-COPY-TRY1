package com.dream.dream_ias.fragments

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.ContentValues.TAG
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.*
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.ContestsListActivity
import com.dream.dream_ias.activity.HomeActivity
import com.dream.dream_ias.activity.InformationActivity
import com.dream.dream_ias.activity.testInfo.InstructionActivity
import com.dream.dream_ias.activity.testInfo.UnifiedTestActivity
import com.dream.dream_ias.adapter.BaseAdapter
import com.dream.dream_ias.apiResponse.MyTestListRes
import com.dream.dream_ias.databinding.FragmentSubHomeBinding
import com.dream.dream_ias.databinding.ItemMyContestsBinding
import com.dream.dream_ias.databinding.ItemUpcomingContestBinding
import com.dream.dream_ias.databinding.ItemUpcomingPracticeBinding
import com.dream.dream_ias.databinding.OngoingPracticeItemBinding
import com.dream.dream_ias.util.*
import com.dream.dream_ias.viewModel.AuthViewModel
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class SubHomeFragment : BaseFragment<FragmentSubHomeBinding>() {
    private var id: String = ""
    private var subscribed: Boolean = false
    private var dialog: Dialog? = null
    private val viewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }
    private val activity: HomeActivity by lazy {
        requireActivity() as HomeActivity
    }
    var megaPrice = 0.0
    private var contestlist = ArrayList<MyTestListRes.Data.Mycontest>()
    private var upcomingContestlist = ArrayList<MyTestListRes.Data.UpComingContest>()

    // private var upcomingPracticelist = ArrayList<MyTestListRes.Data.UpComingPractice>()
    private val myContestAdapter: MyContestsAdapter by lazy {
        MyContestsAdapter()
    }
    private val upcomingContestAdapter: UpcomingContestsAdapter by lazy {
        UpcomingContestsAdapter()
    }
    // private val upcomingPracticeContestAdapter: UpcomingPracticeContestsAdapter by lazy {
    //     UpcomingPracticeContestsAdapter()
    // }

    override fun getLayout(): FragmentSubHomeBinding {
        return FragmentSubHomeBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            id = arguments?.getString("id").toString()
            observer()
            println("=======$id")
            binding.rvMyContests.adapter = myContestAdapter
            binding.rvUpcomingContests.adapter = upcomingContestAdapter
//            binding.rvUpcomingTests.adapter = upcomingPracticeContestAdapter
//        myContestAdapter.add((0..1).toList())
            // upcomingPracticeContestAdapter.add((0..1).toList())

        } catch (e: Exception) {
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} " + e.message)
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            myTestList()
        } catch (e: Exception) {
            Log.e("CatchException", "CurrentFragment+${this::class.java.simpleName} " + e.message)
        }
    }

    private fun myTestList() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel._myTest(token, id)
    }

    // Helper function to format amount
    private fun formatAmount(amount: Int): String {
        return when {
            amount >= 100000 -> "${amount / 100000}.${(amount % 100000) / 10000} Lakhs"
            amount >= 1000 -> "${amount / 1000}K"
            else -> amount.toString()
        }
    }

    private fun observer() {
        viewModel._myTestLiveData.observe(requireActivity()) {
            when (it) {
                is Resource.Loading -> {
                    Loaders.show(requireContext())
                    Log.d("TAG", "observer: Loading")
                }

                is Resource.Success -> {
                    Loaders.hide()
                    if (it.value?.status == Constants.SUCCESS) {
                        val now = System.currentTimeMillis()
                        contestlist.clear()
                        contestlist.addAll(
                            it.value.data?.mycontest?.filter { mytest ->
                                CommonUtil.epochSecondsToMillis(
                                    mytest.testData?.conteststartTime.plus(
                                        2 * 60 * 1000
                                    )
                                ) > now
                            } ?: emptyList()
                        )
                        upcomingContestlist.clear()
                        upcomingContestlist.addAll(
                            it.value.data?.upComingContest?.filter { contest ->
                                CommonUtil.epochSecondsToMillis(
                                    contest.conteststartTime.plus(
                                        2 * 60 * 1000
                                    )
                                ) > now
                            } ?: emptyList()
                        )
                        // upcomingPracticelist.clear()
                        // upcomingPracticelist.addAll(
                        //     it.value.data?.upComingPractice?.filter { practice ->
                        //         CommonUtil.epochSecondsToMillis(practice.teststartTime) > now
                        //     } ?: emptyList()
                        // )
                        myContestAdapter.set(contestlist)
                        upcomingContestAdapter.set(upcomingContestlist)
                        //println("----------UpcomingPractice$upcomingPracticelist")
                        // upcomingPracticeContestAdapter.set(upcomingPracticelist)
                        subscribed = it.value.data?.subscribed == true
                        App.app.prefManager.isPracticeSubS = it.value.data?.subscribed == true
                        println("======subscribed$subscribed")
                        if (contestlist.isEmpty()) {
                            binding.tvMyContests.visibility = View.GONE
                            binding.lottieEmpty.visibility = View.GONE
                        } else {
                            binding.lottieEmpty.visibility = View.GONE
                            binding.tvMyContests.visibility = View.VISIBLE
                        }
                        if (upcomingContestlist.isEmpty()) {
                            binding.lottieEmptyUpcoming.visibility = View.VISIBLE
                        } else {
                            binding.lottieEmptyUpcoming.visibility = View.GONE
                        }
                        // if (upcomingPracticelist.isEmpty()) {
                        //     binding.lottieEmptyPractice.visibility = View.VISIBLE
                        // } else {
                        //     binding.lottieEmptyPractice.visibility = View.GONE
                        // }
                    } else {
                        Loaders.hide()
                        binding.lottieEmpty.visibility = View.VISIBLE
                        binding.lottieEmptyUpcoming.visibility = View.VISIBLE
                        // binding.lottieEmptyPractice.visibility = View.VISIBLE
                        CommonUtil.showSnackBar(
                            requireContext(),
                            it.value?.message.toString(),
                            android.R.color.holo_red_light
                        )
                    }
                }

                is Resource.Failure -> {
                    Loaders.hide()
                    binding.lottieEmpty.visibility = View.VISIBLE
                    binding.lottieEmptyUpcoming.visibility = View.VISIBLE
                    // binding.lottieEmptyPractice.visibility = View.VISIBLE
                    ErrorUtil.handlerGeneralError(binding.root, it.throwable)
                }

                else -> {
                    Loaders.hide()
                    binding.lottieEmpty.visibility = View.VISIBLE
                    binding.lottieEmptyUpcoming.visibility = View.VISIBLE
                    // binding.lottieEmptyPractice.visibility = View.VISIBLE
                    "Something Went Wrong".show(binding, R.color.red)
//                    CommonUtil.showSnackBar(
//                        requireContext(),
//                        "Something Went Wrong",
//                        android.R.color.holo_red_light
//                    )
                }
            }
        }
    }

    inner class MyContestsAdapter : BaseAdapter<MyTestListRes.Data.Mycontest>() {
        override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
            super.onViewAttachedToWindow(holder)
            println("-------MyContestTimer${get(holder.absoluteAdapterPosition)?.testData?.conteststartTime ?: ""}")

            val time = CommonUtil.epochSecondsToMillis(
                (get(holder.absoluteAdapterPosition)?.testData?.conteststartTime ?: 0L).toString()
            ) - System.currentTimeMillis()
            println("-------MyContestTimer$time")
            if (time > 0) {
                val title =
                    get(holder.absoluteAdapterPosition)?.testData?.testTitle.toString() ?: ""
                (holder as ContestsViewHolder).startTimer1(time, title)
            } else {
                (holder as ContestsViewHolder).apply {
                    binding.tvTimeLeft.text = "Live"
                }
            }
            val anim =
                AnimationUtils.loadAnimation(holder.itemView.context, android.R.anim.slide_in_left)
            holder.itemView.startAnimation(anim)
        }

        override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
            super.onViewDetachedFromWindow(holder)
            holder.itemView.clearAnimation()
            (holder as ContestsViewHolder).cancelTimer()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return ContestsViewHolder(
                ItemMyContestsBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            (holder as ContestsViewHolder).apply {
                val epoch = get(position).testData?.conteststartTime
                Log.d(
                    "EPOCH_DEBUG_MY_CONTEST",
                    "Contest: ${get(position).testData?.testTitle}, Epoch: $epoch"
                )
                binding.tvTitle.text = get(position).testData?.testTitle ?: ""
                binding.tvContestCount.text = "${get(position).conData?.contestCount ?: 0} Contests"
                binding.tvDesi.text = get(position).testData?.testsubTitle ?: ""
                binding.tvTime.text = CommonUtil.formatEpochSeconds(epoch)
                binding.tvTimeLeft.text = get(position).testData?.conteststartTime ?: ""
                // Info bar
                binding.textView80.text =
                    "MEGA ₹ ${formatAmount(get(position).sumofallprize ?: 0)}"
                binding.tvBottomQuestion.text = "${get(position).testData?.questions ?: 0} MCQs"
                // Info icon click can be set here if needed
                // Start Test button logic
                val contestStartTime = (get(position)?.testData?.finalTime ?: 0L).toString()
                val currentMillis = System.currentTimeMillis()
                val startMillis = CommonUtil.epochSecondsToMillis(contestStartTime)
                val timeLeft = startMillis - currentMillis
                if (timeLeft in 1..180000) {
                    binding.btnStartQuiz.visibility = View.VISIBLE
                } else {
                    binding.btnStartQuiz.visibility = View.GONE
                }
            }
        }

        inner class ContestsViewHolder(val binding: ItemMyContestsBinding) :
            RecyclerView.ViewHolder(binding.root) {
            private var timer: CountDownTimer? = null
            private var hasShownPopup = false

            init {
                binding.root.setOnClickListener {
                    it.context.startActivity(
                        Intent(
                            it.context,
                            ContestsListActivity::class.java
                        ).putExtra(
                            "id", get(absoluteAdapterPosition).testData?._id
                        ).putExtra("list_size", itemCount)
                            .putExtra(
                                "time_value",
                                get(absoluteAdapterPosition).testData?.conteststartTime ?: ""
                            )
                            .putExtra("tabPos", "1")
                            .putExtra("title", get(absoluteAdapterPosition).testData?.testTitle)
                            .putExtra("examId", get(absoluteAdapterPosition).testData?.examId)
                    )

                }

                binding.tvInformation.setOnClickListener {
                    it.context.startActivity(
                        Intent(
                            it.context,
                            InformationActivity::class.java
                        )
                            .putExtra(
                                "id",
                                get(absoluteAdapterPosition).conData?._id ?: ""
                            )
                            .putExtra(
                                "instruction",
                                get(absoluteAdapterPosition).testData?.instructions
                            )
                            .putExtra(
                                "test_id",
                                get(absoluteAdapterPosition)._id ?: ""
                            )
                            .putExtra("list_size", if (position == 0) position + 1 else position)
                            .putExtra("examId", get(absoluteAdapterPosition).examId ?: "")
                            .putExtra(
                                "time_value",
                                get(absoluteAdapterPosition)?.testData?.conteststartTime ?: ""
                            )
                    )
                }

                binding.btnStartQuiz.setOnClickListener {
                    val contestStartTime = get(absoluteAdapterPosition).testData?.conteststartTime
                    val startMillis = CommonUtil.epochSecondsToMillis(contestStartTime)
                    val currentMillis = System.currentTimeMillis()
                    val conData = get(absoluteAdapterPosition).conData
                    val testId = get(absoluteAdapterPosition).testId

                    it.context.startActivity(
                        Intent(
                            it.context,
                            UnifiedTestActivity::class.java
                        ).putExtra("contestId", conData?._id)
                            .putExtra("testId", testId)
                            .putExtra("isPracticeTest", false)
                            .putExtra("videoTime", conData?.liveStreamingTime ?: "")
                            .putExtra("videoAvailabe", conData?.liveStreaming ?: "")
                            .putExtra("finalTime", contestStartTime ?: "")
                    )

                    println("========${get(absoluteAdapterPosition).contestId ?: ""}")
                    App.app.prefManager.contestId = get(absoluteAdapterPosition).contestId ?: ""
                    App.app.prefManager.testId = get(absoluteAdapterPosition).testId ?: ""
                    App.app.prefManager.questionId = get(absoluteAdapterPosition).questionId ?: ""
                    App.app.prefManager.userId = get(absoluteAdapterPosition).userId ?: ""
                }
            }

            fun startTimer1(time: Long, tit: String) {
                timer?.cancel()
                timer = object : CountDownTimer(time, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        Log.e("timer", "${millisUntilFinished.div(1000)}")
                        val f: NumberFormat = DecimalFormat("00")
                        val hours = millisUntilFinished / 3600000
                        val min = millisUntilFinished / 60000 % 60
                        val sec = millisUntilFinished / 1000 % 60
                        if (hours > 0) {
                            binding.tvTimeLeft.post {
                                binding.tvTimeLeft.text = binding.root.context.getString(
                                    R.string.hour_min_sec,
                                    f.format(hours),
                                    f.format(min),
                                    f.format(sec)
                                )
                            }
                        } else {
                            // Show popup at 2 minutes (120,000 ms) before start, only once
                            if (millisUntilFinished in 1..20000) {
                                if (!hasShownPopup) {
                                    hasShownPopup = true
                                    contestStartPopup()
                                }
                                var test = dialog?.findViewById<TextView>(R.id.tvLiveStream1)
                                test?.text = binding.root.context.getString(
                                    R.string.min_sec,
                                    f.format(min),
                                    f.format(sec)
                                )
                                var title = dialog?.findViewById<TextView>(R.id.contestNameTv)
                                title?.text = tit
                            }

                            // Show button from 3 minutes before to 2 minutes after test starts
                            val currentTime = System.currentTimeMillis()
                            val contestStartTime =
                                get(absoluteAdapterPosition).testData?.conteststartTime
                            val startMillis = contestStartTime?.toLongOrNull() ?: 0L
                            val testStartTime = startMillis
                            val time = get(absoluteAdapterPosition).conData?.liveStreamingTime
                            val bufferEndTime =
                                (time ?: "0 sec").replace(" sec", "").trim().toLong()
                            val isBeforeTestStart =
                                millisUntilFinished <= 180000 && millisUntilFinished > 0 // Within 3 minutes before start
                            val isDuringBuffer =
                                currentTime >= testStartTime && currentTime <= bufferEndTime
                            Log.e("timer", "BufferTimer$bufferEndTime")

                            if (isBeforeTestStart) {
                                binding.btnStartQuiz.visibility = View.VISIBLE
                            } else {
                                binding.btnStartQuiz.visibility = View.GONE
                            }
                            // --- End new logic ---
                            binding.tvTimeLeft.post {
                                binding.tvTimeLeft.text = binding.root.context.getString(
                                    R.string.min_sec,
                                    f.format(min),
                                    f.format(sec)
                                )
                            }
                        }
                    }

                    override fun onFinish() {
                        try {
                            // Show "Live" when timer finishes (contest has started)
                            binding.tvTimeLeft.post {
                                binding.tvTimeLeft.text = "Live"
                                binding.tvTimeLeft.setTextColor(
                                    ContextCompat.getColor(
                                        binding.root.context,
                                        android.R.color.white
                                    )
                                )
                            }

                            // Start a new timer to hide the button after buffer period
                            val contestStartTime =
                                get(absoluteAdapterPosition).testData?.conteststartTime
                            val startMillis = contestStartTime?.toLongOrNull() ?: 0L
                            val time = get(absoluteAdapterPosition).conData?.liveStreamingTime
                            val bufferTime =
                                if (get(absoluteAdapterPosition)?.conData?.liveStreamingTime.isNullOrEmpty()) {
                                    2 * 60 * 1000L // 2 minutes in milliseconds
                                } else {
                                    (time ?: "0 sec").replace(" sec", "").trim().toLong() * 1000L
                                }
//                            val bufferEndTime = startMillis + bufferTime
                            val remainingBufferTime = get(absoluteAdapterPosition)?.testData?.finalTime ?: 0L - System.currentTimeMillis()
                            Log.e("timer", "remainingBufferTime$remainingBufferTime")

                            if (remainingBufferTime > 0) {
                                // Keep button visible during buffer period
                                binding.btnStartQuiz.visibility = View.VISIBLE

                                // Start timer to hide button after buffer period
                                object : CountDownTimer(remainingBufferTime, 1000) {
                                    override fun onTick(millisUntilFinished: Long) {
                                        Log.e(
                                            "timer",
                                            "bufferTimee${millisUntilFinished.div(1000)}"
                                        )
                                        // Keep showing "Live" and button visible during buffer period
                                        binding.btnStartQuiz.visibility = View.VISIBLE
                                    }

                                    override fun onFinish() {
                                        // Hide button when buffer period ends
                                        binding.btnStartQuiz.visibility = View.GONE
                                    }
                                }.start()
                            } else {
                                // Buffer period already ended, hide button immediately
                                binding.btnStartQuiz.visibility = View.GONE
                            }

                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }.start()
            }

            fun cancelTimer() {
                timer?.cancel()
            }
        }
    }

    inner class UpcomingContestsAdapter : BaseAdapter<MyTestListRes.Data.UpComingContest>() {

        @RequiresApi(Build.VERSION_CODES.O)
        override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
            super.onViewAttachedToWindow(holder)

            val time = CommonUtil.epochSecondsToMillis(
                get(holder.absoluteAdapterPosition).conteststartTime ?: ""
            ) - System.currentTimeMillis()
            println("-------timr$time")
            if (time > 0) {
                (holder as ContestsViewHolder).startTimer(time)
            } else {
                (holder as ContestsViewHolder).apply {
                    binding.tvTimeLeft.text = "Live"
                }
            }
            val anim =
                AnimationUtils.loadAnimation(holder.itemView.context, android.R.anim.fade_in)
            holder.itemView.startAnimation(anim)
        }

        override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
            super.onViewDetachedFromWindow(holder)
            holder.itemView.clearAnimation()
            (holder as ContestsViewHolder).cancelTimer()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return ContestsViewHolder(
                ItemUpcomingContestBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }

        private fun sumDreamAmountAndRangeAmount(data: MyTestListRes.Data.UpComingContest?): Int {
            var dreamTotal = 0
            var rangeAmount = 0
            try {
                data?.contestData?.forEach { contest ->
                    contest.prizeRanges.firstOrNull()?.prizeAmount?.let {
                        dreamTotal += it
                    }
                    Log.e("megaamt", "Dream Total: $dreamTotal")
                    contest.rangeAmount?.forEach { range ->
                        rangeAmount += range.amount ?: 0
                    }
                    Log.e("megaamt", "Range Amount: $rangeAmount")
                }

                val dreamCandidatePrize =
                    data?.contestData?.firstOrNull()?.dreamCandidatePrizeAmount ?: 0
                Log.e("megaamt", "Final Amount: ${dreamTotal + dreamCandidatePrize}")
                return dreamTotal + dreamCandidatePrize
            } catch (e: Exception) {
                Log.e("Error", "Exception in sumDreamAmountAndRangeAmount", e)
            }
            return 0
        }


        @SuppressLint("LongLogTag")
        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            Log.d(
                "EPOCH_DEBUG_UPCOMING_CONTEST",
                "Contest: ${get(position).testTitle}, Epoch: ${get(position).conteststartTime}"
            )
            (holder as UpcomingContestsAdapter.ContestsViewHolder).apply {
                val mega = get(position).sumofallprize ?: 0
                binding.textView80.text = "MEGA ₹ ${formatAmount(mega)}"
                binding.tvContestCount.text = "${get(position).addedContest ?: 0} Contests"
                binding.tvTitle.text = get(position).testTitle ?: ""
                binding.tvBottomTitle.text = get(position).testsubTitle ?: ""
                binding.tvTime.text = CommonUtil.formatEpochSeconds(get(position).conteststartTime)
                binding.tvTitle.text = get(position).testTitle ?: ""
                binding.tvBottomQuestion.text = "${get(position).questions ?: 0} MCQs"
            }
        }


        inner class ContestsViewHolder(val binding: ItemUpcomingContestBinding) :
            RecyclerView.ViewHolder(binding.root) {


            private var timer: CountDownTimer? = null

            init {
                binding.root.setOnClickListener {
                    it.context.startActivity(
                        Intent(
                            it.context,
                            ContestsListActivity::class.java
                        ).putExtra(
                            "id", get(absoluteAdapterPosition)._id ?: ""
                        ).putExtra("list_size", if (position == 0) position + 1 else position)
                            .putExtra(
                                "examId",
                                get(absoluteAdapterPosition).contestData?.get(0)?.examId ?: ""
                            )
                            .putExtra(
                                "time_value",
                                get(absoluteAdapterPosition).conteststartTime ?: ""
                            )
                    )
                }
                binding.tvInformation.setOnClickListener {
                    it.context.startActivity(
                        Intent(
                            it.context,
                            InformationActivity::class.java
                        )
                            .putExtra(
                                "id",
                                get(absoluteAdapterPosition).contestData?.get(0)?._id ?: ""
                            )
                            .putExtra(
                                "instruction",
                                get(absoluteAdapterPosition).instructions
                            )
                            .putExtra(
                                "test_id",
                                get(absoluteAdapterPosition)._id ?: ""
                            )
                            .putExtra("list_size", if (position == 0) position + 1 else position)
                            .putExtra("examId", get(absoluteAdapterPosition).examId ?: "")
                            .putExtra(
                                "time_value",
                                get(absoluteAdapterPosition).conteststartTime ?: ""
                            )
                    )
                }

                /*binding.btnStartQuiz.setOnClickListener {
                    it.context.startActivity(
                        Intent(
                            it.context,
                            ContestsListActivity::class.java
                        ).putExtra(
                            "id", get(absoluteAdapterPosition)._id ?: ""
                        ).putExtra("list_size", if (position == 0) position + 1 else position)
                            .putExtra("examId", get(absoluteAdapterPosition).examId ?: "")
                            .putExtra(
                                "time_value",
                                get(absoluteAdapterPosition).conteststartTime ?: ""
                            )
                            .putExtra("tabPos", "1")
                    )
                }*/
            }

            fun startTimer(time: Long) {
                timer?.cancel()
                timer = object : CountDownTimer(time, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        val f: NumberFormat = DecimalFormat("00")
                        val hours = millisUntilFinished / 3600000
                        val min = millisUntilFinished / 60000 % 60
                        val sec = millisUntilFinished / 1000 % 60
                        if (hours > 0) {
                            binding.tvTimeLeft.post {
                                binding.tvTimeLeft.text = binding.root.context.getString(
                                    R.string.hour_min_sec,
                                    f.format(hours),
                                    f.format(min),
                                    f.format(sec)
                                )
                            }
                        } else {
                            binding.tvTimeLeft.post {
                                binding.tvTimeLeft.text = binding.root.context.getString(
                                    R.string.min_sec,
                                    f.format(min),
                                    f.format(sec)
                                )
                            }
                        }
                    }

                    override fun onFinish() {
                        try {
//                            binding.btnStartQuiz.visibility = View.GONE
                            binding.tvTimeLeft.post {
                                binding.tvTimeLeft.text = "Live"
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }.start()
            }

            fun cancelTimer() {
                timer?.cancel()
            }
        }
    }

    inner class UpcomingPracticeContestsAdapter :
        BaseAdapter<MyTestListRes.Data.UpComingPractice>() {

        override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
            super.onViewAttachedToWindow(holder)
            val time = CommonUtil.epochSecondsToMillis(
                get(holder.absoluteAdapterPosition).teststartTime ?: ""
            ) - System.currentTimeMillis()
            println("-------timrUpTimeeee${get(holder.absoluteAdapterPosition).startDate ?: ""}")
            if (time > 0) {
                (holder as UpcomingPracticeContestsAdapter.ContestsViewHolder).startTimer(time)
            } else {
                (holder as UpcomingPracticeContestsAdapter.ContestsViewHolder).apply {
                    binding.tvTimeLeft.text = "Live"
                }
            }
            val anim = AnimationUtils.loadAnimation(holder.itemView.context, android.R.anim.fade_in)
            holder.itemView.startAnimation(anim)
        }

        override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
            super.onViewDetachedFromWindow(holder)
            holder.itemView.clearAnimation()
            (holder as UpcomingPracticeContestsAdapter.ContestsViewHolder).cancelTimer()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return ContestsViewHolder(
                ItemUpcomingPracticeBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }

        @SuppressLint("LongLogTag")
        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val epoch = get(position).teststartTime
            Log.d(
                "EPOCH_DEBUG_UPCOMING_PRACTICE",
                "Contest: ${get(position).testTitle}, Epoch: $epoch"
            )
            (holder as UpcomingPracticeContestsAdapter.ContestsViewHolder).apply {
                binding.tvTitle.text = get(position).testTitle ?: ""
                binding.tvBottomTitle.text = get(position).testsubTitle ?: ""
                binding.tvTime.text = CommonUtil.formatEpochSeconds(epoch)
                //binding.tvTimeLeft.text = get(position).testData?.conteststartTime ?: ""
                binding.tvTitle.text = get(position).testTitle ?: ""
                binding.tvBottomQuestion.text = "${get(position).questions ?: 0} Question"
                binding.tvBottomTime.text = "${get(position).duration ?: ""}"
                if (App.app.prefManager.userDetail?.Subscription == true) {
                    binding.flPremium.setBackgroundResource(0)
                    binding.tvPremium.visibility = View.INVISIBLE
                } else if (subscribed) {
                    binding.flPremium.setBackgroundResource(0)
                    binding.tvPremium.visibility = View.INVISIBLE
                } else {
                    binding.flPremium.background =
                        ContextCompat.getDrawable(requireContext(), R.drawable.blur_drawable)
                    binding.tvPremium.visibility = View.VISIBLE
                }
            }
        }

        inner class ContestsViewHolder(val binding: ItemUpcomingPracticeBinding) :
            RecyclerView.ViewHolder(binding.root) {
            private var timer: CountDownTimer? = null

            init {
                binding.tvPremium.setOnClickListener {
                    activity.binding.viewPagerHome.setCurrentItem(2, false)
                    activity.binding.bottomNavigation.selectedItemId = R.id.menuNewSub
                }

                binding.tvInformation.setOnClickListener {
                    it.context.startActivity(
                        Intent(
                            it.context,
                            InformationActivity::class.java
                        )
                            .putExtra(
                                "id",
                                get(absoluteAdapterPosition)._id ?: ""
                            )
                            .putExtra(
                                "test_id",
                                get(absoluteAdapterPosition).examId ?: ""
                            )
                            .putExtra("list_size", if (position == 0) position + 1 else position)
                            .putExtra("examId", get(absoluteAdapterPosition).examId ?: "")
                            .putExtra(
                                "time_value",
                                get(absoluteAdapterPosition).conteststartTime ?: ""
                            )
                    )
                }
                /* binding.root.setOnClickListener {
                     *//*it.context.startActivity(
                        Intent(
                            it.context,
                            ContestsListActivity::class.java
                        ).putExtra(
                            "id", get(absoluteAdapterPosition).testData?._id
                        ).putExtra("list_size", if (position == 0) position + 1 else position)
                    )*//*
                }*/
            }

            fun startTimer(time: Long) {
                timer?.cancel()
                timer = object : CountDownTimer(time, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        val f: NumberFormat = DecimalFormat("00")
                        val hours = millisUntilFinished / 3600000
                        val min = millisUntilFinished / 60000 % 60
                        val sec = millisUntilFinished / 1000 % 60
                        if (hours > 0) {
                            println("=======timerr$millisUntilFinished")
                            binding.tvTimeLeft.post {
                                binding.tvTimeLeft.text = binding.root.context.getString(
                                    R.string.hour_min_sec,
                                    f.format(hours),
                                    f.format(min),
                                    f.format(sec)
                                )
                            }
                        } else {

                            binding.tvTimeLeft.post {
                                binding.tvTimeLeft.text = binding.root.context.getString(
                                    R.string.min_sec,
                                    f.format(min),
                                    f.format(sec)
                                )
                            }
                        }
                    }

                    override fun onFinish() {
                        try {
                            binding.tvTimeLeft.post {
                                binding.tvTimeLeft.text = "Live"
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }.start()
            }

            fun cancelTimer() {
                timer?.cancel()
            }
        }
    }

    private fun contestStartPopup() {
        if (dialog == null) {
            dialog = Dialog(requireContext())
            dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog?.setContentView(R.layout.video_timer_hide_popup)
            dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog?.setCanceledOnTouchOutside(false)
            dialog?.show()
            var crossImg = dialog?.findViewById<ImageView>(R.id.imageView22)
            crossImg?.setOnClickListener {
                dialog?.dismiss()
            }
            val window = dialog?.window
            if (window != null) {
                window.setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT
                )
            }
        }
    }
}