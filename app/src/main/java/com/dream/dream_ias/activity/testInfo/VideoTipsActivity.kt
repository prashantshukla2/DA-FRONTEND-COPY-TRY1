package com.dream.dream_ias.activity.testInfo

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.ContentValues.TAG
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Toast
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.BaseActivity
import com.dream.dream_ias.activity.quiz.QuizMoneyActivity
import com.dream.dream_ias.activity.socket.SocketCallbacks
import com.dream.dream_ias.activity.socket.SocketConnection
import com.dream.dream_ias.activity.socket.SocketConstants
import com.dream.dream_ias.databinding.ActivityVideoTipsBinding
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import java.text.DecimalFormat
import java.text.NumberFormat
import com.google.gson.Gson
import com.dream.dream_ias.apiResponse.StartResult
import io.socket.client.Socket
import org.json.JSONObject

class VideoTipsActivity : BaseActivity<ActivityVideoTipsBinding>(), SocketCallbacks {
    private var timer: CountDownTimer? = null
    private var timer1: CountDownTimer? = null
    var simpleExoPlayer: ExoPlayer? = null
    private var dialog: Dialog? = null
    private val handle: () -> Unit = {}
    private lateinit var youTubePlayer: YouTubePlayer
    private var finalTime = ""
    private var liveStreamingTime = ""
    private var finalTwoMinuteTimer = 0L
    private var streamAvailabe: String = ""
    var playCount = 0
    val maxPlayCount = 5
    var fixedStopTimeInMillis = 0L
    var finalTimeInLong = 0L
    var startDate = ""
    var startTime = ""
    var streamingLink = ""
    var contestId = ""
    var testId = ""
    private var scheduledRunnable: Runnable? = null
    private val handler = Handler(Looper.getMainLooper())
    private var mSocket: Socket? = null
    private var userId: String = ""
    private var questionId: String = ""
    private var startTestId: String = ""


    override fun getLayout(): ActivityVideoTipsBinding {
        return ActivityVideoTipsBinding.inflate(layoutInflater)
    }

    private var isVideoStarted: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding.tvTittle.text =
                if (!App.app.prefManager.contestName.isNullOrEmpty()) App.app.prefManager.contestName else ""

            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

            //finalTime = intent.getStringExtra("finalTime") ?: ""
            startDate = intent.getStringExtra("startDate") ?: ""
            startTime = intent.getStringExtra("startTime") ?: ""
            liveStreamingTime = intent.getStringExtra("videoTime") ?: ""
            streamAvailabe = intent.getStringExtra("videoAvailabe") ?: ""
            streamingLink = intent.getStringExtra("streamLink") ?: ""
            contestId = intent.getStringExtra("contestId") ?: ""
            testId = intent.getStringExtra("testId") ?: ""
            val fromAlarm = intent.getStringExtra("from") == "alarm"
            Log.e(TAG, "onCreate: " + App.app.prefManager.liveStreamLink)

//            binding.tvTitleTips.setOnClickListener {
//                startActivity(
//                    Intent(
//                        this@VideoTipsActivity,
//                        QuizMoneyActivity::class.java
//                    ).putExtra("contestId", contestId).putExtra("testId", testId)
//                )
//                finish()
//            }

//            startDate = "2025-03-10T00:00:00.000Z"
//            startTime = "4:36 PM"

//            startTime = "06:08 PM"
//            startDate = "2025-02-28T00:00:00.000Z"
//            streamAvailabe = "no"


            finalTime = CommonUtil.epochSecondsToMillis(startTime).toString()
            var time = CommonUtil.epochSecondsToMillis(startTime)


            if (time + (2 * 60 * 1000) < System.currentTimeMillis()) {
                Toast.makeText(this, "Test already started....", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
            startTwoMinuteTimer(time + (2 * 60 * 1000) - System.currentTimeMillis(), false)

            simpleExoPlayer = ExoPlayer.Builder(this).build()



            /*if (fromAlarm) {
                var timeRemaining = finalTime.toLong() - System.currentTimeMillis()
                if (streamAvailabe == "yes") {
                    executeTaskAtFixedTime(finalTime.toLong().plus(110000))
                }

                if (timeRemaining > (2 * 60 * 1000)) {
                    startTwoMinuteTimer(timeRemaining, streamAvailabe == "yes")
                } else {
                    setTimer()
                }
            } else {
                var timeRemaining = finalTime.toLong() - System.currentTimeMillis()
                if (streamAvailabe == "yes") {
                    executeTaskAtFixedTime(finalTime.toLong().plus(110000))
                }

                if (timeRemaining > (2 * 60 * 1000)) {
                    startTwoMinuteTimer(timeRemaining, streamAvailabe == "yes")
                } else {
                    setTimer()
                }
            }*/

            binding.ivBack.setOnClickListener {
                finish()
            }
        } catch (e: Exception) {
            Log.e("CatchException", "${this::class.java.simpleName} " + e.message)
        }
    }

    private fun executeTaskAtFixedTime(executionTime: Long) {
        val currentTime = System.currentTimeMillis()
        val delayTime = executionTime - currentTime // Time left until execution

        scheduledRunnable = Runnable {
            val remainingTime = (executionTime + 10 * 1000) - System.currentTimeMillis()
            val playTime = if (remainingTime > 0) remainingTime else 0 // Ensure non-negative time

            startTenSecondTimer(playTime) // Start timer for the remaining time
        }

        if (delayTime > 0) {
            // Schedule the task to run at the fixed time
            scheduledRunnable?.let { handler.postDelayed(it, delayTime) }
        } else {
            // If the fixed time has already passed, calculate remaining time dynamically
            val remainingTime = (executionTime + 10 * 1000) - System.currentTimeMillis()
            val playTime = if (remainingTime > 0) remainingTime else 0

            startTenSecondTimer(playTime)
        }
    }


    private fun setTimer() {
        try {
            if (streamAvailabe == "yes") {
                try {
                    val videoTimeSeconds = try {
                        liveStreamingTime.replace("sec", "").trim().toInt()
                    } catch (e: Exception) {
                        0
                    }

                    if (videoTimeSeconds >= 110) {
                        binding.progressBar.visibility = View.GONE
                        setExoPlayer()
                    } else {
                        val finalTimeInLong = finalTime.toLong().plus(2 * 60 * 1000)
                        val streamingTimeInMillis = videoTimeSeconds * 1000L
                        val remainingTime = finalTimeInLong - System.currentTimeMillis()

                        if (remainingTime > streamingTimeInMillis) {
                            startTwoMinuteTimer(remainingTime - streamingTimeInMillis, true)
                        } else {
                            setExoPlayer()
                        }
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
                }
            } else {
                val finalTimeInMillis = finalTime.toLong()
                var timeEndTimer = finalTimeInMillis.plus(2 * 60 * 1000)
                var time = timeEndTimer.minus(System.currentTimeMillis())
                startTwoMinuteTimer(time, false)
            }
        } catch (e: Exception) {
            Toast.makeText(this, "errrorCatch" + e.message, Toast.LENGTH_SHORT).show()
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
        timer = null
        /* timer1?.cancel()
         timer1 = null*/
    }


    private fun startTimerQuizStart(timeValue: Long) {
        timer?.cancel()
        binding.timerTv.visibility = View.VISIBLE
        binding.progressBar.visibility = View.VISIBLE
        binding.startTestTv.visibility = View.VISIBLE
        binding.startTestTv.text = "Please wait..."
        val totalTime = 3600000L // 1 hour in milliseconds

        timer = object : CountDownTimer(timeValue, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                try {
                    // Calculate the progress based on the elapsed time from the total time (1 hour)
                    val elapsedTime = totalTime - millisUntilFinished // Already elapsed time
                    val progress = ((elapsedTime * 100) / totalTime).toInt()

                    // Update the progress bar
                    binding.progressBar.progress = progress

                    // Format the remaining time to display it in hours, minutes, and seconds
                    val f: NumberFormat = DecimalFormat("00")
                    val hours = millisUntilFinished / 3600000
                    val min = millisUntilFinished / 60000 % 60
                    val sec = millisUntilFinished / 1000 % 60

                    // Display the time remaining in the timer text views
                    if (hours > 0) {
                        binding.timerTv.text = binding.root.context.getString(
                            R.string.hour_min_sec,
                            f.format(hours),
                            f.format(min),
                            f.format(sec)
                        )
                        binding.tvTimer.text = binding.root.context.getString(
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
                        binding.tvTimer.text = binding.root.context.getString(
                            R.string.min_sec,
                            f.format(min),
                            f.format(sec)
                        )
                    }
                } catch (exception: Exception) {
                    exception.printStackTrace()
                }
            }

            override fun onFinish() {
                timer?.cancel()
                timer = null
                Log.d("TIMER_QUIZ", "fiished: ")
                try {
                    Log.d("TIMER_QUIZ", "try: ")
                    binding.tvTimer.text = "00:00"
                    binding.timerTv.text = "00:00"
                    binding.timerTv.visibility = View.GONE
                    binding.progressBar.visibility = View.GONE
                    binding.startTestTv.visibility = View.GONE
                    setTimer()
                } catch (exception: Exception) {
                    exception.printStackTrace()
                }
            }
        }
        timer?.start()
    }


    private fun startTenSecondTimer(time: Long) {
        connectSocket()
        binding.progressBar.visibility = View.VISIBLE
        binding.videoView.visibility = View.GONE
        binding.timerTv.visibility = View.VISIBLE
        binding.startTestTv.visibility = View.VISIBLE
        simpleExoPlayer?.stop()
        //Toast.makeText(this@VideoTipsActivity, "TenSecondTimer Starts", Toast.LENGTH_SHORT).show()
        val tenSeconds = 10 * 1000L // 10 seconds in milliseconds
        timer = object : CountDownTimer(tenSeconds, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                try {
                    Log.d("TIMER_QUIZ_10SEC", "onTick: ${millisUntilFinished / 1000}")

                    // Calculate the progress (this will give the correct progress as timer ticks)
                    val progress =
                        (10 + ((tenSeconds - millisUntilFinished) * 100 / tenSeconds)).toInt()
                    binding.progressBar.progress = progress

                    // Update the timer text (in seconds)
                    val sec = millisUntilFinished / 1000
                    binding.timerTv.text = "$sec sec"
                    binding.tvTimer.text = "$sec sec"
                } catch (exception: Exception) {
                    exception.printStackTrace()
                }
            }

            override fun onFinish() {
                Log.d("TIMER_QUIZ_10SEC", "10-second timer finished")
                try {
                    binding.tvTimer.text = "00:00"
                    binding.timerTv.text = "00:00"
                    binding.timerTv.visibility = View.GONE
                    binding.startTestTv.visibility = View.GONE
                    binding.progressBar.visibility = View.GONE
                    // Add any additional logic for the end of the 10-second timer here
//                    Toast.makeText(this@VideoTipsActivity, "Test Started", Toast.LENGTH_SHORT)
//                        .show()
                    startActivity(
                        Intent(
                            this@VideoTipsActivity,
                            QuizMoneyActivity::class.java
                        ).putExtra("contestId", contestId).putExtra("testId", testId)
                    )
                    finish()
                } catch (exception: Exception) {
                    exception.printStackTrace()
                }
            }
        }
        timer?.start()
    }


    @SuppressLint("SetTextI18n")
    private fun startTwoMinuteTimer(timeDifferenceInMillis: Long, isVideo: Boolean) {
        val twoMinutes = 2 * 60 * 1000L
        binding.progressBar.visibility = View.VISIBLE
        binding.timerTv.visibility = View.VISIBLE
        binding.startTestTv.visibility = View.VISIBLE
        binding.startTestTv.text = "Please wait..."

        timer = object : CountDownTimer(timeDifferenceInMillis, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                try {
                    val f: NumberFormat = DecimalFormat("00")
                    val min = millisUntilFinished / 60000
                    val sec = millisUntilFinished / 1000 % 60
                    val progress = ((twoMinutes - millisUntilFinished) * 100 / twoMinutes).toInt()
                    binding.progressBar.progress = progress

                    binding.timerTv.text = binding.root.context.getString(
                        R.string.min_sec,
                        f.format(min),
                        f.format(sec)
                    )
                    binding.tvTimer.text = binding.root.context.getString(
                        R.string.min_sec,
                        f.format(min),
                        f.format(sec)
                    )
                } catch (exception: Exception) {
                    exception.printStackTrace()
                }
            }

            override fun onFinish() {
                try {
                    binding.tvTimer.text = "00:00"
                    binding.timerTv.text = "00:00"
                    binding.progressBar.visibility = View.GONE
                    binding.timerTv.visibility = View.GONE
                    binding.startTestTv.visibility = View.GONE
                    if (isVideo) {
                        setExoPlayer()
                    } else {
                        //Go to the test activity because video is not available
                        startActivity(
                            Intent(
                                this@VideoTipsActivity,
                                QuizMoneyActivity::class.java
                            ).putExtra("contestId", contestId)
                                .putExtra("testId", testId)
                        )
                        finish()
                    }
                } catch (exception: Exception) {
                    exception.printStackTrace()
                }
            }
        }
        timer?.start()
    }

    private fun setExoPlayer() {
        binding.progressBar.visibility = View.GONE
        binding.timerTv.visibility = View.GONE
        binding.startTestTv.visibility = View.GONE
        if (simpleExoPlayer == null) {
            simpleExoPlayer = ExoPlayer.Builder(this).build()
        }

        simpleExoPlayer?.stop()
        simpleExoPlayer?.seekTo(0)
        binding.videoView.visibility = View.VISIBLE
        binding.timerTv.visibility = View.GONE
        val mediaItem = MediaItem.fromUri(streamingLink)
        simpleExoPlayer?.setMediaItem(mediaItem)
        simpleExoPlayer?.repeatMode = Player.REPEAT_MODE_OFF // Disable auto-repeat

        // Add an event listener to track playback completion
        simpleExoPlayer?.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    monitorPlaybackPosition()
                }
                if (playbackState == Player.STATE_ENDED) {
                    // Stop the player and hide the video view once the video ends
                    simpleExoPlayer!!.stop()
                    binding.videoView.visibility = View.GONE
                    startTenSecondTimer(10 * 1000)
                    // Start the timer after stopping the video
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                super.onPlayerError(error)
                Log.e("ExoPlayerError", "Error occurred: ${error.message}")

            }
        })

        try {
            simpleExoPlayer?.prepare()
            simpleExoPlayer?.play()
            Log.e("ExoPlayerError", "Playing The Video")

        } catch (exception: Exception) {
            Log.e("ExoPlayerError", "Error preparing or playing the video", exception)
            // Show some error feedback to the user
        }

        // Attach the player to the view
        binding.videoView.player = simpleExoPlayer
    }

    fun stopExoPlayer() {
        simpleExoPlayer?.stop() // Stop the player
    }


    private fun monitorPlaybackPosition() {
        val handler = Handler(Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                if (System.currentTimeMillis() == System.currentTimeMillis().minus(10 * 1000)) {
                    simpleExoPlayer?.stop()
                    binding.videoView.visibility = View.GONE
                    startTenSecondTimer(11 * 1000)
                    Toast.makeText(
                        this@VideoTipsActivity,
                        "Playback stopped at fixed time",
                        Toast.LENGTH_SHORT
                    ).show()
                    handler.removeCallbacks(this) // Stop the periodic check
                } else {
                    handler.postDelayed(this, 500) // Check every 500ms
                }
            }
        }
        handler.post(runnable)
    }

    private fun notifyPopup() {
        if (dialog == null) {
            dialog = Dialog(this)
            dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog?.setContentView(R.layout.video_timer_hide_popup)
            dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog?.setCanceledOnTouchOutside(false)
            dialog?.show()
            val window = dialog?.window
            if (window != null) {
                window.setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT
                )
            }
        }
    }


    override fun onPause() {
        super.onPause()
        try {
            if (simpleExoPlayer?.isPlaying == true) {
                simpleExoPlayer?.stop()
            }
        } catch (e: Exception) {
        }
    }

    override fun onStop() {
        super.onStop()
        scheduledRunnable?.let { handler.removeCallbacks(it) }

    }

    // Add socket connection logic
    private fun connectSocket() {
        try {
            mSocket = SocketConnection.connectSocket(this)
            if (mSocket?.connected() != true) {
                mSocket?.connect()
                val `object` = JSONObject()
                `object`.put(SocketConstants.ROOM_ID, contestId)
                `object`.put(SocketConstants.CONTEST_ID, contestId)
                `object`.put(SocketConstants.USER_ID, userId)
                `object`.put(SocketConstants.QUESTION_ID, questionId)
                `object`.put(SocketConstants.TEST_ID, testId)
                Log.d("socket", "connectSocket: $`object`")
                mSocket?.emit(SocketConstants.EVENT_ROOM_JOIN, `object`)
            }
        } catch (e: Exception) {
            Log.e("TAG", "connectSocket: ${e.printStackTrace()}")
            e.printStackTrace()
        }
    }

    // Add socket callback methods
    override fun onConnect(vararg args: Any?) {
        Log.d("TAG", "onConnect: .......")
    }

    override fun onDisconnect(vararg args: Any?) {
        Log.d("TAG", "onDisconnect: ..........")
    }

    override fun onConnectError(vararg args: Any?) {
        Log.e("TAG", "onConnectError:" + args[0].toString())
    }

    override fun onRoomJoin(vararg args: Any?) {
        Log.d("TAG", "onRoomJoin: .............. "+args[0].toString())
        val `object` = JSONObject()
        `object`.put(SocketConstants.ROOM_ID, contestId)
        `object`.put(SocketConstants.CONTEST_ID, contestId)
        `object`.put(SocketConstants.USER_ID, userId)
        `object`.put(SocketConstants.QUESTION_ID, questionId)
        `object`.put(SocketConstants.TEST_ID, testId)
        Log.d("socket", "RessultsSocket: $`object`")
        mSocket?.emit(SocketConstants.START_CONTEST_RESULTS, `object`)
    }

    override fun onMessage(vararg args: Any?) {
        Log.e("TAG", "onMessage: ........." + args[0].toString())
    }

    override fun onRoomLeave(vararg args: Any?) {
        Log.d("TAG", "onRoomLeave: ........." + args[0].toString())
    }

    override fun onStartResults(vararg args: Any?) {
        Log.d("SOCKET_QUESTIONS", "onStartResults: ${args[0].toString()}")
        val json = args[0].toString()
        if (json.isNotEmpty()) {
            val resultData = Gson().fromJson<StartResult>(json, StartResult::class.java)
            startTestId = resultData.data?._id ?: ""
        }
    }

}

