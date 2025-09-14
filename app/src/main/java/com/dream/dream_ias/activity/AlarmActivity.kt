package com.dream.dream_ias.activity

import android.content.ContentValues.TAG
import android.content.Intent
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.*
import android.util.Log
import android.view.WindowManager
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.dream.dream_ias.activity.testInfo.InstructionActivity
import com.dream.dream_ias.activity.testInfo.PracticeInstructionActivity
import com.dream.dream_ias.activity.testInfo.UnifiedTestActivity
import com.dream.dream_ias.activity.testInfo.VideoTipsActivity
import com.dream.dream_ias.databinding.ActivityAlarmBinding
import com.dream.dream_ias.util.App

class AlarmActivity : AppCompatActivity() {
    private lateinit var mBinding: ActivityAlarmBinding
    private var ringtone: Ringtone? = null
    private var vibrator: Vibrator? = null
    private val timeoutDuration: Long = 10000 // 10 seconds
    private lateinit var handler: Handler
    private lateinit var timeoutRunnable: Runnable

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityAlarmBinding.inflate(layoutInflater)
        setContentView(mBinding.root)

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )

        // Keep screen on and wake up the device
        val title = intent.getStringExtra("title")
        val testId = intent.getStringExtra("testId")
        val type = intent.getStringExtra("type") ?: "contest"
        mBinding.contestName.text = title
        Log.d("AlarmActivity", "Received Message: $title, TestId: $testId, Type: $type")

        Log.d(TAG, "AlarmActivity launched.")

        handler = Handler(Looper.getMainLooper())
        timeoutRunnable = Runnable {
            stopAlarmSound()
            stopVibration()
            finish() // Finish activity after 10 seconds
        }
        // Start alarm sound and vibration

        Log.e(TAG, "onCreateAlarm: "+App.app.prefManager.alarmChoice )

        if (App.app.prefManager.alarmChoice!="Vibration only"){
            playAlarmSound()
        }
        startVibration()

        handler.postDelayed(timeoutRunnable, timeoutDuration)

        // Stop button
        mBinding.stopBtn.setOnClickListener {
            stopAlarmSound()
            stopVibration()
            handler.postDelayed(timeoutRunnable, timeoutDuration)
            onBackPressed()
        }

        // Start button - handle both contest and practice test
        mBinding.startbtn.setOnClickListener {
            stopAlarmSound()
            stopVibration()
            handler.postDelayed(timeoutRunnable, timeoutDuration)
            
            if (type == "practice_test") {
                // Navigate to unified test activity for practice test
                startActivity(
                    Intent(this, UnifiedTestActivity::class.java)
                        .putExtra("testId", testId)
                        .putExtra("isPracticeTest", true)
                        .putExtra("from", "alarm")
                )
            } else {
                // Navigate to unified test activity for contest
                startActivity(
                    Intent(this, UnifiedTestActivity::class.java)
                        .putExtra("contestId", testId)
                        .putExtra("isPracticeTest", false)
                        .putExtra("from", "alarm")
                )
            }
            finish()
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun playAlarmSound() {
        try {
            // Use custom sound from raw folder
            var alarmUri : Uri? = null
            if (App.app.prefManager.alarmChoice=="Sound & Vibration"){
                 alarmUri = Uri.parse("android.resource://${packageName}/raw/alarm")
            }else{
              alarmUri = Uri.parse("android.resource://${packageName}/raw/beep")
            }
            ringtone = RingtoneManager.getRingtone(applicationContext, alarmUri)
            ringtone?.isLooping = true
            ringtone?.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopAlarmSound() {
        ringtone?.stop()
        ringtone = null
    }

    private fun startVibration() {
        try {
            vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
            val pattern = longArrayOf(0, 500, 1000) // Vibrate 500ms, pause 1000ms, repeat
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                vibrator?.vibrate(pattern, 0)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopVibration() {
        vibrator?.cancel()
        vibrator = null
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAlarmSound()
        stopVibration()
        handler.postDelayed(timeoutRunnable, timeoutDuration)

    }
}
