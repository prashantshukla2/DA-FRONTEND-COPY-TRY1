package com.dream.dream_ias.alarmutil


import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat.getSystemService
import com.dream.dream_ias.R
import com.dream.dream_ias.activity.AlarmActivity
import com.dream.dream_ias.util.App
import com.dream.dream_ias.util.CommonUtil
import com.dream.dream_ias.util.ToastUtils
import com.dream.dream_ias.util.isAppIsInBackground
import com.dream.dream_ias.util.randomHunderNumber

class AlarmReceiverNew : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Wake up the device if it is in a deep sleep state
         val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
         val wakeLock = powerManager.newWakeLock(
             PowerManager.PARTIAL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
             "AlarmReceiver:WakeLock"
         )
         wakeLock.acquire(5000) // Wake for 3 seconds

        val title = intent.getStringExtra("title") ?: ""
        val testId = intent.getStringExtra("testId") ?: ""
        val type = intent.getStringExtra("type") ?: ""

        //Create an intent to launch the HomeScreen activity when the notification is tapped
        val homeIntent = Intent(context, AlarmActivity::class.java).apply {
            putExtra("title", title)
            putExtra("testId", testId)
            putExtra("type", type)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
//        launchAlarmActivity("", "", "", context)

        // Check if the app has the permission to display over other apps
        if (!Settings.canDrawOverlays(context)) {
            // If not, show a notification asking for permission (or guide the user to settings)
            val permissionIntent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
            permissionIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(permissionIntent)
            Log.d(
                "AlarmReceiver",
                "Permission not granted to draw over other apps. Requesting permission."
            )
            return
        }
        try {
            /* homeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
             context.startActivity(homeIntent)*/
            launchAlarmActivity(title, testId, type, context, homeIntent)
            Log.d("AlarmReceiver", "HomeScreen activity launched.")
        } catch (e: Exception) {
            Log.e("AlarmReceiver", "Error launching activity: ${e.message}")
        }

        val pendingIntent: PendingIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.getActivity(
                context,
                randomHunderNumber(),
                homeIntent,
                PendingIntent.FLAG_MUTABLE
            )
        } else {
            PendingIntent.getActivity(
                context,
                randomHunderNumber(),
                homeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT
            )
        }

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        Log.e("Notification", "Default ringtone URI: $defaultSound")


        val channelId = CommonUtil.FlagAlarmNotificationChannel


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val builder = Notification.Builder(context, channelId).apply {
                setSmallIcon(R.mipmap.ic_launcher_round)
                setContentTitle("Alarm Notification Channel")
                setContentText("Channel for alarm triggered notifications")
                setAutoCancel(true)
                setSound(defaultSound, null)
                setContentIntent(pendingIntent)
                setFullScreenIntent(pendingIntent, true)
            }

            notificationManager.notify(12345, builder.build())
        } else {
            // For API levels below 26, use NotificationCompat.Builder
            val compatBuilder = NotificationCompat.Builder(context, channelId).apply {
                setSmallIcon(R.mipmap.ic_launcher_round)
                setContentTitle("Alarm Notification Channel")
                setContentText("Channel for alarm triggered notifications")
                setAutoCancel(true)
                setSound(defaultSound)
                setContentIntent(pendingIntent)
                setFullScreenIntent(pendingIntent, true)
            }

            notificationManager.notify(12345, compatBuilder.build())
        }

        wakeLock.release()
    }

    companion object {
        const val CHANNEL_ID = "ALARM_NOTIFICATION_CHANNEL"
        fun setAlarm(
            context: Context,
            targetTimeMillis: Long,
            title: String,
            contestId: String,
            testId: String,
        ) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            // Set alarm 20 seconds before practice test starts
            val alarmTime = targetTimeMillis/* - 20000*/ // 20 seconds before

            val intent = Intent(context, AlarmReceiverNew::class.java).apply {
                action = "com.dream.dream_ias.ALARM_TRIGGERED"
                putExtra("title", title)
                putExtra("testId", contestId)
                putExtra("type", "contest")
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                testId.hashCode(),
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    if (!App.app.prefManager.isAlarmAlreadyScheduled(testId) && testId.isNotEmpty()) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            alarmTime,
                            pendingIntent
                        )
                        Log.e("Alarm", "Alarm set for $alarmTime timestamp")
                        ToastUtils.showToast(
                            context,
                            "Alarm set for $alarmTime seconds from now."
                        )
                        App.app.prefManager.addScheduledAlarmTestId(testId)
                    } else {
                        Log.e("Alarm", "Alarm already scheduled")
                    }
                } else {
                    Log.e("Alarm", "Alarm Not Scheduled")
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    alarmTime,
                    pendingIntent
                )
                ToastUtils.showToast(context, "Alarm set for $alarmTime timestamps.")
                Log.e("Alarm", "Alarm set for $alarmTime seconds from now.")
            }
        }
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

        // Only launch alarm if app is NOT in foreground
        if (isAppIsInBackground(context)) {
            android.util.Log.d("AlarmWorker", "App not in foreground, launching alarm for: $title")
            context.startActivity(intent)
        } else {
            // App is in foreground, don't show alarm
            android.util.Log.d("AlarmWorker", "App is in foreground, skipping alarm for: $title")
            // User is already using the app, so they should see the button when it becomes visible
            // No need to interrupt their current session
        }
    }

}
