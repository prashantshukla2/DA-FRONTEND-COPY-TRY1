package com.dream.dream_ias.util

import android.app.ActivityManager
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.Vibrator
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.dream.dream_ias.activity.AlarmActivity
import java.util.concurrent.TimeUnit


class AlarmWorker(context: Context, workerParams: WorkerParameters) :
    Worker(context, workerParams) {

    @RequiresApi(Build.VERSION_CODES.P)
    override fun doWork(): Result {
        // Acquire WakeLock to prevent the device from sleeping
        val powerManager =
            applicationContext.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
            "AlarmManager:WakeLock"
        )
        wakeLock.acquire(10 * 60 * 1000L) // Lock for 10 minutes
        val message = inputData.getString("title") ?: "Default Message"
        val testId = inputData.getString("testId") ?: "Default TestId"
        val type = inputData.getString("type") ?: "contest"

        // Launch AlarmActivity
        launchAlarmActivity(message, testId, type)

        // Release WakeLock after a short delay
        Handler(Looper.getMainLooper()).postDelayed({
            wakeLock.release()
        }, 10_000)

        return Result.success()
    }

    private fun launchAlarmActivity(title: String, testId: String, type: String) {
        val activityManager = applicationContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val isAppRunning = activityManager.runningAppProcesses.any {
            it.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND &&
                    it.processName == applicationContext.packageName
        }

        /*val isUserSeeingApp = ProcessLifecycleOwner.get()
            .lifecycle
            .currentState == Lifecycle.State.RESUMED*/

        // Only launch alarm if app is NOT in foreground
        if (isAppIsInBackground(applicationContext)) {
            android.util.Log.d("AlarmWorker", "App not in foreground, launching alarm for: $title")
            val intent = Intent(applicationContext, AlarmActivity::class.java).apply {
                putExtra("title", title)
                putExtra("testId", testId)
                putExtra("type", type)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            applicationContext.startActivity(intent)
        } else {
            // App is in foreground, don't show alarm
            android.util.Log.d("AlarmWorker", "App is in foreground, skipping alarm for: $title")
            // User is already using the app, so they should see the button when it becomes visible
            // No need to interrupt their current session
        }
    }
}

class AlarmManagerHelper {
    companion object {
        fun setCustomAlarm(
            context: Context,
            targetTimeMillis: Long,
            title: String,
            contestId: String
        ) {
            val currentTimeMillis = System.currentTimeMillis()
            val initialDelay = targetTimeMillis - currentTimeMillis
            val finalTime = initialDelay.minus(20 * 1000)
            if (finalTime > 0) {
                // Pass data using WorkManager's Data object
                val inputData = workDataOf(
                    "title" to title,
                    "testId" to contestId,
                    "type" to "contest"
                )

                val alarmWorkRequest = OneTimeWorkRequest.Builder(AlarmWorker::class.java)
                    .setInitialDelay(finalTime, TimeUnit.MILLISECONDS)
                    .setInputData(inputData)  // Attach data
                    .build()

                WorkManager.getInstance(context).enqueue(alarmWorkRequest)
                android.util.Log.d("AlarmWorker", "setted alarm for: $title $finalTime")
            }
        }

        fun setPracticeTestAlarm(context: Context, targetTimeMillis: Long, title: String, testId: String) {
            val currentTimeMillis = System.currentTimeMillis()
            // Set alarm 20 seconds before practice test starts
            val alarmTime = targetTimeMillis - 20000 // 20 seconds before
            val initialDelay = alarmTime - currentTimeMillis

            if (initialDelay > 0) {
                val inputData = workDataOf(
                    "title" to title,
                    "testId" to testId,
                    "type" to "practice_test"
                )

                val alarmWorkRequest = OneTimeWorkRequest.Builder(AlarmWorker::class.java)
                    .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                    .setInputData(inputData)
                    .addTag("practice_test_$testId") // Add tag for cancellation
                    .build()

                WorkManager.getInstance(context).enqueue(alarmWorkRequest)
            }
        }

        fun cancelCustomAlarm(context: Context, testId: String) {
            // Cancel the specific work request for this test
            WorkManager.getInstance(context).cancelAllWorkByTag("practice_test_$testId")
        }
    }
}