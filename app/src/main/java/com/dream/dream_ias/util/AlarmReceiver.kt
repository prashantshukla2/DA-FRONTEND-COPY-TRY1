package com.dream.dream_ias.util

import android.app.ActivityManager
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.AlarmActivity
import java.util.concurrent.TimeUnit


class AlarmWorker(context: Context, workerParams: WorkerParameters) :
    Worker(context, workerParams) {

    @RequiresApi(Build.VERSION_CODES.P)
    override fun doWork(): Result {
        // Only launch alarm if app is NOT in foreground
        if (isAppIsInBackground(applicationContext)) {
            // Acquire WakeLock to prevent the device from sleeping
            val powerManager =
                applicationContext.getSystemService(Context.POWER_SERVICE) as PowerManager
            val wakeLock = powerManager.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
                "AlarmManager:WakeLock"
            )
            wakeLock.acquire(10 * 60 * 1000L) // Lock for 10 minutes
            val title = inputData.getString("title") ?: "Default Message"
            val testId = inputData.getString("testId") ?: "Default TestId"
            val type = inputData.getString("type") ?: "contest"

//Create an intent to launch the HomeScreen activity when the notification is tapped
            val homeIntent = Intent(applicationContext, AlarmActivity::class.java).apply {
                putExtra("title", title)
                putExtra("testId", testId)
                putExtra("type", type)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
//        launchAlarmActivity("", "", "", context)


            try {
                /* homeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                 context.startActivity(homeIntent)*/
                launchAlarmActivity(title, testId, type, applicationContext, homeIntent)
                Log.d("AlarmReceiver", "HomeScreen activity launched.")
            } catch (e: Exception) {
                Log.e("AlarmReceiver", "Error launching activity: ${e.message}")
            }

            val pendingIntent: PendingIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.getActivity(
                    applicationContext,
                    randomHunderNumber(),
                    homeIntent,
                    PendingIntent.FLAG_MUTABLE
                )
            } else {
                PendingIntent.getActivity(
                    applicationContext,
                    randomHunderNumber(),
                    homeIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT
                )
            }

            val notificationManager =
                applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            Log.e("Notification", "Default ringtone URI: $defaultSound")


            val channelId = CommonUtil.FlagAlarmNotificationChannel


            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                val builder = Notification.Builder(applicationContext, channelId).apply {
                    setSmallIcon(R.mipmap.ic_launcher_round)
                    setContentTitle("Contest Alarm")
                    setContentText("The contest is starting, please be ready.")
                    setAutoCancel(true)
                    setSound(
                        defaultSound, AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setContentIntent(pendingIntent)
                    setFullScreenIntent(pendingIntent, true)
                }

                notificationManager.notify(12345, builder.build())
            } else {
                // For API levels below 26, use NotificationCompat.Builder
                val compatBuilder =
                    NotificationCompat.Builder(applicationContext, channelId).apply {
                        setSmallIcon(R.mipmap.ic_launcher_round)
                        setContentTitle("Contest Alarm")
                        setContentText("The contest is starting, please be ready.")
                        setAutoCancel(true)
                        setSound(defaultSound, AudioManager.STREAM_ALARM)
                        setContentIntent(pendingIntent)
                        setFullScreenIntent(pendingIntent, true)
                    }

                notificationManager.notify(12345, compatBuilder.build())
            }

            // Release WakeLock after a short delay
            Handler(Looper.getMainLooper()).postDelayed({
                wakeLock.release()
            }, 10_000)
        } else {
            // App is in foreground, don't show alarm
            Log.d("AlarmWorker", "App is in foreground, skipping alarm for:")
            // User is already using the app, so they should see the button when it becomes visible
            // No need to interrupt their current session
        }

        return Result.success()
    }

//    private fun launchAlarmActivity(title: String, testId: String, type: String) {
//        val activityManager = applicationContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
//        val isAppRunning = activityManager.runningAppProcesses.any {
//            it.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND &&
//                    it.processName == applicationContext.packageName
//        }
//
//        /*val isUserSeeingApp = ProcessLifecycleOwner.get()
//            .lifecycle
//            .currentState == Lifecycle.State.RESUMED*/
//
//        // Only launch alarm if app is NOT in foreground
//        if (isAppIsInBackground(applicationContext)) {
//            android.util.Log.d("AlarmWorker", "App not in foreground, launching alarm for: $title")
//            val intent = Intent(applicationContext, AlarmActivity::class.java).apply {
//                putExtra("title", title)
//                putExtra("testId", testId)
//                putExtra("type", type)
//                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//            }
//            applicationContext.startActivity(intent)
//        } else {
//            // App is in foreground, don't show alarm
//            android.util.Log.d("AlarmWorker", "App is in foreground, skipping alarm for: $title")
//            // User is already using the app, so they should see the button when it becomes visible
//            // No need to interrupt their current session
//        }
//    }
}

private fun launchAlarmActivity(
    title: String,
    testId: String,
    type: String,
    context: Context,
    intent: Intent
) {
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val isAppRunning = activityManager.runningAppProcesses.any {
        it.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND &&
                it.processName == context.packageName
    }

    /*val isUserSeeingApp = ProcessLifecycleOwner.get()
        .lifecycle
        .currentState == Lifecycle.State.RESUMED*/
    context.startActivity(intent)
}


class AlarmManagerHelper {
    companion object {
        fun setCustomAlarm(
            context: Context,
            targetTimeMillis: Long,
            title: String,
            contestId: String,
            testId: String
        ) {
            if (!App.app.prefManager.isAlarmAlreadyScheduled(testId) && testId.isNotEmpty()) {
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
                    Log.d("AlarmWorker", "setted alarm for: $title $finalTime")
                }
                Log.e("Alarm", "Alarm set for $finalTime timestamp")
                ToastUtils.showToast(
                    context,
                    "Alarm set for $finalTime seconds from now."
                )
                App.app.prefManager.addScheduledAlarmTestId(testId)
            } else {
                Log.e("Alarm", "Alarm already scheduled")
            }
        }

        fun setPracticeTestAlarm(
            context: Context,
            targetTimeMillis: Long,
            title: String,
            testId: String
        ) {
            val currentTimeMillis = System.currentTimeMillis()
            // Set alarm 20 seconds before practice test starts
            val alarmTime = targetTimeMillis - 20000 // 20 seconds before
            val initialDelay = alarmTime - currentTimeMillis
            if (!App.app.prefManager.isAlarmAlreadyScheduled(testId) && testId.isNotEmpty()) {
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
                    Log.e("Alarm", "Alarm set for $alarmTime timestamp")
                    /*ToastUtils.showToast(
                        context,
                        "Alarm set for $alarmTime seconds from now."
                    )*/
                    App.app.prefManager.addScheduledAlarmTestId(testId)
                } else {
                    Log.e("Alarm", "Alarm already scheduled")
                }
            }
        }

        fun cancelCustomAlarm(context: Context, testId: String) {
            // Cancel the specific work request for this test
            WorkManager.getInstance(context).cancelAllWorkByTag("practice_test_$testId")
        }
    }
}