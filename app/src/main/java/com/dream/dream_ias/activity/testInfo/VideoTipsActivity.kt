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

class VideoTipsActivity : BaseActivity<ActivityVideoTipsBinding>() {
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


            finalTime =
                CommonUtil.convertDateeeeeToMilliseconds(startDate.toString(), startTime.toString())
                    .toString()

            var time =
                CommonUtil.convertDateeeeeToMilliseconds(startDate.toString(), startTime.toString())


            if (time + (2 * 60 * 1000) < System.currentTimeMillis()) {
                Toast.makeText(this, "Test already started....", Toast.LENGTH_SHORT).show()
                finish()
                return
            }

            println("===============vide0${finalTime}")
            simpleExoPlayer = ExoPlayer.Builder(this).build()


            var timeRemaining = finalTime.toLong() - System.currentTimeMillis()
            if (streamAvailabe == "yes") {
                executeTaskAtFixedTime(finalTime.toLong().plus(110000))
            }

            if (timeRemaining > (2 * 60 * 1000)) {
                // Execute Task A: Start the timer
                var strem = false
                if (streamAvailabe == "yes") {
                    strem = true
                    startTwoMinuteTimer(timeRemaining, strem)
                } else {
                    timeRemaining = timeRemaining + (2 * 60 * 1000)
                    startTwoMinuteTimer(timeRemaining, false)
                }
            } else {
                // Execute Task B: Perform other task
                setTimer()
                //performOtherTask()
            }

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

        // Condition1: If video is not availble then we needs to show the timer of the 2 minutes only

        //Condition2: If video is availble then needs to collect the video time an decrease from the toatla time
        try {
            Log.d("VideoDebug", "VideoTipsActivity - streamAvailabe: $streamAvailabe")
            Log.d("VideoDebug", "VideoTipsActivity - streamingLink: $streamingLink")
            Log.d("VideoDebug", "VideoTipsActivity - liveStreamingTime: $liveStreamingTime")
            if (streamAvailabe.equals("yes", ignoreCase = true)) {
                try {
                    val time1 = liveStreamingTime.split(" ")[0].toInt()
                    val time2 = "110 sec".split(" ")[0].toInt()
                    Log.e(TAG, "setTimerTimee: " + time1 + ".." + time2)
                    if (time1 >= time2) {
                        binding.progressBar.visibility = View.GONE
                        setExoPlayer()
                        Toast.makeText(this, "Video", Toast.LENGTH_SHORT).show()
                    } else {
                        // Convert finalTime to milliseconds and add 2 minutes
                        val finalTimeInLong = finalTime.toLong().plus(2 * 60 * 1000)

                        val streamTimeInSeconds =
                            liveStreamingTime.replace("sec", "").trim().toLong()
                        val streamingTimeInMillis = streamTimeInSeconds * 1000
                        val remainingTime = finalTimeInLong - System.currentTimeMillis()

                        if (remainingTime > streamingTimeInMillis) {
                            var temp = remainingTime - streamingTimeInMillis
                            startTwoMinuteTimer(temp, true)
                            Toast.makeText(this, "VideoTImerrr", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "VideoDirect", Toast.LENGTH_SHORT).show()
                            setExoPlayer()
                        }

                    }
                } catch (e: Exception) {
                    Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
                }
            } else {
                //here we needs to show the timer of two minutes for the startTest
                val finalTimeInMillis = finalTime.toLong()
                var timeEndTimer = finalTimeInMillis.plus(2 * 60 * 1000)
                var time = timeEndTimer.minus(System.currentTimeMillis())
                Toast.makeText(this, "2minutes timer", Toast.LENGTH_SHORT).show()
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
        if (isVideo) {
            binding.startTestTv.text = "Please wait..."
        }
        timer = object : CountDownTimer(timeDifferenceInMillis, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                try {
                    Log.d("TIMER_QUIZ_2MIN", "onTick: ${millisUntilFinished / 1000}")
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
                Log.d("TIMER_QUIZ_2MIN", "2-minute timer finished")
                try {
                    binding.tvTimer.text = "00:00"
                    binding.timerTv.text = "00:00"
                    binding.progressBar.visibility = View.GONE
                    binding.timerTv.visibility = View.GONE
                    binding.startTestTv.visibility = View.GONE
                    // Handle the end of the 2-minute timer
                    // Add any additional logic here if required
                    //StartVideoHere
                    if (isVideo) {
                        binding.progressBar.visibility = View.GONE
                        setTimer()
                    } else {
                        //Go to the test activity because video is not available
                        startActivity(
                            Intent(
                                this@VideoTipsActivity,
                                QuizMoneyActivity::class.java
                            ).putExtra("contestId", contestId).putExtra("testId", testId)
                        )
                        finish()
                        binding.progressBar.visibility = View.GONE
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
                Log.e("VideoDebug", "Player error: ${error.message}")
                // Show user-friendly error message
                Toast.makeText(this@VideoTipsActivity,
                    "Unable to play video. Please try again later.",
                    Toast.LENGTH_SHORT).show()

                // Skip to quiz if video fails
                startActivity(
                    Intent(
                        this@VideoTipsActivity,
                        QuizMoneyActivity::class.java
                    ).putExtra("contestId", contestId)
                        .putExtra("testId", testId)
                )
                finish()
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

}

