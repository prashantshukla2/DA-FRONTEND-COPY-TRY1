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
        val title = inputData.getString("contestId") ?: "Default Title"

        // Launch AlarmActivity
        launchAlarmActivity(message, title)

        // Release WakeLock after a short delay
        Handler(Looper.getMainLooper()).postDelayed({
            wakeLock.release()
        }, 10_000)

        return Result.success()
    }

    private fun launchAlarmActivity(title: String, contestId: String) {
        val activityManager =
            applicationContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val isAppRunning = activityManager.runningAppProcesses.any {
            it.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND &&
                    it.processName == applicationContext.packageName
        }

        val intent = Intent(applicationContext, AlarmActivity::class.java).apply {
            putExtra("title", title)
            putExtra("contestId", contestId)
            flags = if (isAppRunning) {
                Intent.FLAG_ACTIVITY_NEW_TASK
            } else {
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        }
        applicationContext.startActivity(intent)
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
            val finalTime = initialDelay.minus(60 * 1000)
            if (finalTime > 0) {
                // Pass data using WorkManager's Data object
                val inputData = workDataOf(
                    "title" to title,
                    "contestId" to contestId
                )

                val alarmWorkRequest = OneTimeWorkRequest.Builder(AlarmWorker::class.java)
                    .setInitialDelay(finalTime, TimeUnit.MILLISECONDS)
                    .setInputData(inputData)  // Attach data
                    .build()

                WorkManager.getInstance(context).enqueue(alarmWorkRequest)
            }
        }
    }
}