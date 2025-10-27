package com.dream.dream_ias.activity.testInfo

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.text.Html
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.RecyclerView
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.activity.quiz.QuizActivity
import com.dream.dream_ias.activity.quiz.QuizMoneyActivity
import com.dream.dream_ias.activity.wallet.WalletActivity
import com.dream.dream_ias.adapter.BaseAdapter
import com.dream.dream_ias.apiResponse.DetailsQuestionList
import com.dream.dream_ias.apiResponse.practiceTest.DetailPracticeTestRes
import com.dream.dream_ias.databinding.ActivityUnifiedTestBinding
import com.dream.dream_ias.databinding.ItemInstructionsBinding
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil
import com.dream.dream_ias.util.CommonUtil.shortToast
import com.dream.dream_ias.util.Constants
import com.dream.dream_ias.util.ErrorUtil
import com.dream.dream_ias.util.ErrorUtil.getError
import com.dream.dream_ias.util.Loaders
import com.dream.dream_ias.util.Resource
import com.dream.dream_ias.util.convertMinutesStringToMillis
import com.dream.dream_ias.util.convertTimeStringToMillis
import com.dream.dream_ias.util.getCurrentMillisSinceStartOfDay
import com.dream.dream_ias.viewModel.AuthViewModel
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import java.text.DecimalFormat
import java.text.NumberFormat

class UnifiedTestActivity : BaseActivity<ActivityUnifiedTestBinding>() {
    private val viewModel: AuthViewModel by viewModels()
    private var list = ArrayList<DetailsQuestionList.Data.Result>()
    private var practiceList = ArrayList<DetailPracticeTestRes.Data.Result>()
    private lateinit var adapter: InstructionsAdapter
    private var timer: CountDownTimer? = null
    private var simpleExoPlayer: ExoPlayer? = null
    private var finalTime: String = ""
    private var liveStreamTime: String = ""
    private var streamAvailabe: String = ""
    private var contestId: String = ""
    private var testId: String = ""
    private var isPracticeTest: Boolean = false
    private var fromAlarm: Boolean = false
    private var scheduledRunnable: Runnable? = null
    private val handler = Handler(Looper.getMainLooper())

    // Header timer variables
    private var headerTimer: CountDownTimer? = null
    private var isHeaderTimerRunning = false

    override fun getLayout(): ActivityUnifiedTestBinding {
        return ActivityUnifiedTestBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            
            // Get intent data
            contestId = intent.getStringExtra("contestId") ?: ""
            testId = intent.getStringExtra("testId") ?: ""
            isPracticeTest = intent.getBooleanExtra("isPracticeTest", false)
            fromAlarm = intent.getStringExtra("from") == "alarm"
            finalTime = intent.getStringExtra("finalTime") ?: ""
            streamAvailabe = intent.getStringExtra("videoAvailabe") ?: ""

            initView()

            if (isPracticeTest) {
                loadPracticeTestData()
            } else {
                loadContestData()
            }
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)
        }
    }

    private fun initView() {
        // Setup header functionality
        setupHeader()
        
        // Initialize ExoPlayer for video
        simpleExoPlayer = ExoPlayer.Builder(this).build()
        simpleExoPlayer?.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_ENDED -> {
                        // Video ended, start 10-second countdown
//                        startTenSecondTimer(10 * 1000L)
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.e("ExoPlayer", "Error: ${error.message}")
                // If video fails, start 10-second countdown
//                startTenSecondTimer(10 * 1000L)
            }
        })

        binding.videoView.player = simpleExoPlayer
    }

    private fun setupHeader() {
        // Set title
        binding.tvTittle.text = if (!App.app.prefManager.contestName.isNullOrEmpty()) {
            App.app.prefManager.contestName
        } else {
            "Test Information"
        }

/*
        // Set wallet amount
        val walletAmount = App.app.prefManager.wallect_amt
        binding.tvWallet.text = "₹ $walletAmount"
*/

        // Back button click listener
        binding.ivBack.setOnClickListener {
            finish()
        }

        // Add wallet button click listener
        /*binding.btnAddWallet.setOnClickListener {
            startActivity(Intent(this, WalletActivity::class.java))
        }*/

        // Wallet section click listener
        /*binding.llEndOptions.setOnClickListener {
            startActivity(Intent(this, WalletActivity::class.java))
        }*/
    }

    private fun loadPracticeTestData() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel.practiceDetails(token, testId)
        
        viewModel._practiceDetailsliveData.observe(this) { result ->
            when (result) {
                is Resource.Loading -> {
                    Loaders.show(this)
                }
                is Resource.Error -> {
                    Loaders.hide()
                    shortToast(result.throwable?.getError(this)?.message?.toString() ?: "Error occurred")
                }
                is Resource.Success -> {
                    Loaders.hide()
                    if (result.value?.status == Constants.SUCCESS) {
                        practiceList.clear()
                        practiceList.addAll(result.value.data?.result!!)
                        
                        if (practiceList.isNotEmpty()) {
                            setupPracticeTestUI()
                            startPracticeTestTimer()
                        }
                    }
                }
                is Resource.Failure -> {
                    Loaders.hide()
                    shortToast(result.throwable?.message ?: "Network error")
                }
                else -> {
                    Loaders.hide()
                }
            }
        }
    }

    private fun loadContestData() {
        val token = App.app.prefManager.loginData?.jwtToken.toString()
        viewModel._detailsQuestion(token, contestId)
        
        viewModel._detailsQuestionLiveData.observe(this) { result ->
            when (result) {
                is Resource.Loading -> {
                    Loaders.show(this)
                }
                is Resource.Error -> {
                    Loaders.hide()
                    shortToast(result.throwable?.getError(this)?.message?.toString() ?: "Error occurred")
                }
                is Resource.Success -> {
                    Loaders.hide()
                    if (result.value?.status == Constants.SUCCESS) {
                        list.clear()
                        list.addAll(result.value.data?.result!!)
                        
                        if (list.isNotEmpty()) {
                            setupContestUI()
                            startContestTimer()
                        }
                    }
                }
                is Resource.Failure -> {
                    Loaders.hide()
                    shortToast(result.throwable?.message ?: "Network error")
                }
                else -> {
                    Loaders.hide()
                }
            }
        }
    }

    private fun setupPracticeTestUI() {
        val testData = practiceList[0]
        // Removed toolbar and blue section UI elements - no longer needed
        
        adapter = InstructionsAdapter()
        binding.rvInstuction.adapter = adapter
        adapter.set(practiceList)
    }

    private fun setupContestUI() {
        val testData = list[0]
        // Removed toolbar and blue section UI elements - no longer needed
        
        adapter = InstructionsAdapter()
        binding.rvInstuction.adapter = adapter
        adapter.set(list)
    }

    private fun startPracticeTestTimer() {
        val testData = practiceList[0]
        val startTimeString = testData.testData?.teststartTime ?: ""
        val startDateString = testData.testData?.startDate ?: ""

        try {
            val startTimeMillis =
                CommonUtil.convertDateeeeeToMilliseconds(startDateString, startTimeString)
            val currentTimeMillis = System.currentTimeMillis()

            if (startTimeMillis > 0) {
                val timeUntilStart = startTimeMillis - currentTimeMillis
                if (timeUntilStart > 0) {
                    startCountdownTimer(timeUntilStart)
                } else {
                    // Test should start immediately
                    startTest()
                }
            } else {
                // Fallback: start test immediately
                startTest()
            }
        } catch (e: Exception) {
            Log.e("Timer", "Error starting timer: ${e.message}")
            startTest()
        }
    }

    private fun startContestTimer() {
        val testData = list[0]
        val startMillis = CommonUtil.epochSecondsToMillis(testData.testData?.conteststartTime)
        val currentMillis = System.currentTimeMillis()
        val timeUntilStart = startMillis - currentMillis

        // Buffer time for non-video flow (2 mins)
        val bufferTime = 2 * 60 * 1000L

        // Live stream duration (if available)
        val timeString = testData.testData?.liveStreamingTime?.replace(" sec", "")?.trim()

        val seconds = timeString?.toLongOrNull() ?: 0L
        val liveStreamMillis = seconds * 1000L

        Log.d(
            "UnifiedTimer",
            "Test start: $startMillis, current: $currentMillis, timeUntilStart: $timeUntilStart"
        )

        if (testData.testData?.liveStreaming == "yes") {
            // --------- VIDEO FLOW -----------
            if (timeUntilStart > 0) {
                // User came before contest start -> show countdown till contest start
                startFullDurationTimer(timeUntilStart, startMillis)
            } else {
                // Contest already started -> directly play video
                if (liveStreamMillis > 0) {
                    val startMillis = CommonUtil.epochSecondsToMillis(list.get(0)?.finalTime)
                    val currentMillis = System.currentTimeMillis()
                    val timeUntilStart = startMillis - currentMillis
                    setupVideo()
                    startVideoTimer(timeUntilStart, startMillis)
                } else {
                    // Video time over -> start test
                    startTest()
                }
            }
        } else {
            // --------- NON-VIDEO FLOW -----------
            val totalTimerDuration = timeUntilStart + bufferTime
            if (totalTimerDuration > 0) {
                startFullDurationTimer(totalTimerDuration, startMillis)
            } else {
                // Contest and buffer over
                startTest()
            }
        }
    }

    private fun startCountdownTimer(timeUntilStart: Long) {
        binding.progressBar.visibility = View.VISIBLE
        binding.timerTv.visibility = View.VISIBLE
        binding.videoView.visibility = View.GONE

        timer?.cancel()
        timer = object : CountDownTimer(timeUntilStart, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val f: NumberFormat = DecimalFormat("00")
                val hours = millisUntilFinished / 3600000
                val min = millisUntilFinished / 60000 % 60
                val sec = millisUntilFinished / 1000 % 60

                if (hours > 0) {
                    binding.timerTv.text = binding.root.context.getString(
                        R.string.hour_min_sec,
                        f.format(hours),
                        f.format(min),
                        f.format(sec)
                    )
                } else {
                    binding.timerTv.text = binding.root.context.getString(
                        R.string.min_sec,
                        f.format(min),
                        f.format(sec)
                    )
                }

                // Update progress
                val totalTime = timeUntilStart
                val progress = ((totalTime - millisUntilFinished) * 100 / totalTime).toInt()
                binding.progressBar.progress = progress
            }

            override fun onFinish() {
                binding.progressBar.visibility = View.GONE
                binding.timerTv.visibility = View.GONE
                startTest()
            }
        }
        timer?.start()
    }

    private fun startFullDurationTimer(totalDuration: Long, testStartTime: Long) {
        binding.progressBar.visibility = View.VISIBLE
        binding.timerTv.visibility = View.VISIBLE
        binding.videoView.visibility = View.GONE

        timer?.cancel()
        timer = object : CountDownTimer(totalDuration, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val currentTime = System.currentTimeMillis()
                val timeUntilTestStart = testStartTime - currentTime
                
                val f: NumberFormat = DecimalFormat("00")
                val hours = millisUntilFinished / 3600000
                val min = millisUntilFinished / 60000 % 60
                val sec = millisUntilFinished / 1000 % 60
                
                if (hours > 0) {
                    binding.timerTv.text = binding.root.context.getString(
                        R.string.hour_min_sec,
                        f.format(hours),
                        f.format(min),
                        f.format(sec)
                    )
                } else {
                    binding.timerTv.text = binding.root.context.getString(
                        R.string.min_sec,
                        f.format(min),
                        f.format(sec)
                    )
                }
                
                // Update progress
                val progress = ((totalDuration - millisUntilFinished) * 100 / totalDuration).toInt()
                binding.progressBar.progress = progress
            }

            override fun onFinish() {
                binding.progressBar.visibility = View.GONE
                binding.timerTv.visibility = View.GONE
                if (list[0].testData?.liveStreaming == "yes") {
                    val startMillis = CommonUtil.epochSecondsToMillis(list.get(0)?.finalTime)
                    val currentMillis = System.currentTimeMillis()
                    val timeUntilStart = startMillis - currentMillis
                    setupVideo()
                    startVideoTimer(timeUntilStart, startMillis)
                } else {
                    startTest()
                }
            }
        }
        timer?.start()
    }

    private fun startVideoTimer(totalDuration: Long, testStartTime: Long) {

        timer?.cancel()
        timer = object : CountDownTimer(totalDuration, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val currentTime = System.currentTimeMillis()
                val timeUntilTestStart = testStartTime - currentTime

                val f: NumberFormat = DecimalFormat("00")
                val hours = millisUntilFinished / 3600000
                val min = millisUntilFinished / 60000 % 60
                val sec = millisUntilFinished / 1000 % 60

                if (hours > 0) {
                    binding.tvCountdownTimer.text = binding.root.context.getString(
                        R.string.hour_min_sec,
                        f.format(hours),
                        f.format(min),
                        f.format(sec)
                    )
                } else {
                    binding.tvCountdownTimer.text = binding.root.context.getString(
                        R.string.min_sec,
                        f.format(min),
                        f.format(sec)
                    )
                }

                // Update progress
                val progress = ((totalDuration - millisUntilFinished) * 100 / totalDuration).toInt()
                binding.progressBar.progress = progress
            }

            override fun onFinish() {
                startTest()
            }
        }
        timer?.start()
    }

    private fun setupVideo() {
        val testData = list[0]
        val videoUrl = testData.testData?.liveStreamingLink ?: ""
        val startMillis = CommonUtil.epochSecondsToMillis(testData.testData?.conteststartTime)
        val timeString = testData?.testData?.liveStreamingTime ?: ""
        val seconds = timeString.replace(" sec", "").trim().toLong()
        val millis = seconds * 1000L
        val duration = millis
        val currentMillis = System.currentTimeMillis()
        val elapsed = currentMillis - startMillis

        if (videoUrl.isNotEmpty()) {
            if (elapsed < 0) {

            } else if (elapsed in 0..duration) {
                binding.videoView.visibility = View.VISIBLE
                binding.progressBar.visibility = View.GONE
                binding.timerTv.visibility = View.GONE

                val mediaItem = MediaItem.fromUri(videoUrl)
                simpleExoPlayer?.setMediaItem(mediaItem)
                simpleExoPlayer?.prepare()
                simpleExoPlayer?.seekTo(elapsed) // Important: jump to global position
                simpleExoPlayer?.playWhenReady = true
                simpleExoPlayer?.volume = 1f
            } else {
                startTest()
            }
        } else {
            val currentMillis = System.currentTimeMillis()
            val timeUntilStart = startMillis - currentMillis
            val bufferTime = 2 * 60 * 1000L // 2 min
            val totalTimerDuration = timeUntilStart + bufferTime
            startFullDurationTimer(totalTimerDuration, startMillis)
        }
    }

    private fun startTenSecondTimer(duration: Long) {
        binding.progressBar.visibility = View.VISIBLE
        binding.timerTv.visibility = View.VISIBLE
        binding.videoView.visibility = View.GONE
        simpleExoPlayer?.stop()

        timer?.cancel()
        timer = object : CountDownTimer(duration, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val sec = millisUntilFinished / 1000
                binding.timerTv.text = "$sec sec"

                // Update progress
                val progress = ((duration - millisUntilFinished) * 100 / duration).toInt()
                binding.progressBar.progress = progress
            }

            override fun onFinish() {
                binding.progressBar.visibility = View.GONE
                binding.timerTv.visibility = View.GONE
                startTest()
            }
        }
        timer?.start()
    }

    private fun startTest() {
        if (isPracticeTest) {
            startActivity(
                Intent(this, QuizActivity::class.java)
                    .putExtra("id", testId)
                    .putExtra("endTest", "")
            )
        } else {
            startActivity(
                Intent(this, QuizMoneyActivity::class.java)
                    .putExtra("contestId", contestId)
                    .putExtra("testId", testId)
            )
        }
        finish()
    }

    class InstructionsAdapter : BaseAdapter<Any>() {
        inner class InstructionViewHolder(val binding: ItemInstructionsBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return InstructionViewHolder(
                ItemInstructionsBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            (holder as InstructionViewHolder).apply {
                val item = get(absoluteAdapterPosition)
                val htmlAsString = when (item) {
                    is DetailPracticeTestRes.Data.Result -> item.testData?.instructions ?: ""
                    is DetailsQuestionList.Data.Result -> item.testData?.instructions ?: ""
                    else -> ""
                }
                val htmlAsSpanned = Html.fromHtml(htmlAsString)
                binding.tvInstruction.text = htmlAsSpanned
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Update wallet amount in case it changed
        /*val walletAmount = App.app.prefManager.wallect_amt
        binding.tvWallet.text = "₹ $walletAmount"*/
    }

    private fun startHeaderTimer() {
        // Cancel existing timer
        headerTimer?.cancel()

        Log.d("HeaderTimer", "Starting header timer...")

        // Find the next upcoming contest time
        var nextContestStartTime: String? = null
        var nextContestTitle: String? = null
        var earliestTime = Long.MAX_VALUE

        if (isPracticeTest && practiceList.isNotEmpty()) {
            val testData = practiceList[0]
            val startTimeString = testData.testData?.teststartTime ?: ""
            val startDateString = testData.testData?.startDate ?: ""

            try {
                val startTimeMillis = CommonUtil.convertDateeeeeToMilliseconds(startDateString, startTimeString)
                if (startTimeMillis > 0 && startTimeMillis < earliestTime) {
                    earliestTime = startTimeMillis
                    nextContestStartTime = startTimeMillis.toString()
                    nextContestTitle = testData.testData?.testTitle ?: "Test"
                }
            } catch (e: Exception) {
                Log.e("HeaderTimer", "Error parsing practice test time: ${e.message}")
            }
        } else if (list.isNotEmpty()) {
            val testData = list[0]
            val contestStartTime = testData.testData?.conteststartTime
            if (!contestStartTime.isNullOrEmpty()) {
                val startMillis = CommonUtil.epochSecondsToMillis(contestStartTime)
                if (startMillis > 0 && startMillis < earliestTime) {
                    earliestTime = startMillis
                    nextContestStartTime = contestStartTime
                    nextContestTitle = testData.testData?.testTitle ?: "Test"
                }
            }
        }

        // Start timer if we have a valid start time
        if (nextContestStartTime != null) {
            val startMillis = if (isPracticeTest) {
                CommonUtil.convertDateeeeeToMilliseconds(
                    practiceList[0].testData?.startDate ?: "",
                    practiceList[0].testData?.teststartTime ?: ""
                )
            } else {
                CommonUtil.epochSecondsToMillis(nextContestStartTime)
            }

            val currentMillis = System.currentTimeMillis()
            val timeUntilStart = startMillis - currentMillis

            // Add 2 minutes buffer time, same as circular timer
            val bufferTime = 2 * 60 * 1000L // 2 minutes in milliseconds
            val totalTimerDuration = timeUntilStart + bufferTime

            Log.d("HeaderTimer", "=== HEADER TIMER CALCULATION ===")
            Log.d("HeaderTimer", "Contest start time: $startMillis")
            Log.d("HeaderTimer", "Current time: $currentMillis")
            Log.d("HeaderTimer", "Time until start: ${timeUntilStart}ms")
            Log.d("HeaderTimer", "Buffer time: ${bufferTime}ms")
            Log.d("HeaderTimer", "Total timer duration: ${totalTimerDuration}ms")
            Log.d("HeaderTimer", "Contest title: $nextContestTitle")

            if (totalTimerDuration > 0) {
                Log.d("HeaderTimer", "Starting header countdown timer with buffer")
                startHeaderCountdownTimer(totalTimerDuration, nextContestTitle ?: "Test")
            } else {
                // Contest and buffer period are over, show "Live"
                Log.d("HeaderTimer", "Contest and buffer period are over, showing Live")
                binding.tvCountdownTimer.text = "Live"
            }
        } else {
            Log.d("HeaderTimer", "No contest found, showing No Contest")
            binding.tvCountdownTimer.text = "No Contest"
        }
    }

    private fun startHeaderCountdownTimer(totalDuration: Long, contestTitle: String) {
        Log.d("HeaderTimer", "Starting header countdown: ${totalDuration}ms for $contestTitle")

        headerTimer?.cancel()
        headerTimer = object : CountDownTimer(totalDuration, 1000) {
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
                    binding.root.context.getString(
                        R.string.min_sec,
                        f.format(min),
                        f.format(sec)
                    )
                }

                Log.d("HeaderTimer", "Updating header timer: $timerText")
                binding.tvCountdownTimer.text = timerText
            }

            override fun onFinish() {
                try {
                    Log.d("HeaderTimer", "Header timer finished, showing Live")
                    binding.tvCountdownTimer.text = "Live"
                } catch (e: Exception) {
                    Log.e("HeaderTimer", "Error in header timer finish", e)
                }
            }
        }.start()

        Log.d("HeaderTimer", "Header timer started successfully")
    }


    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
        headerTimer?.cancel()
        headerTimer = null
        timer = null
        simpleExoPlayer?.release()
        simpleExoPlayer = null
        scheduledRunnable?.let { handler.removeCallbacks(it) }
    }
}
