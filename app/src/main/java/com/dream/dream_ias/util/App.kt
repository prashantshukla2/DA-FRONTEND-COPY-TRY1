package com.dream.dream_ias.util

import android.app.Application
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentValues.TAG
import android.content.SharedPreferences
import android.graphics.Color
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import com.google.android.gms.common.internal.service.Common

class App : Application() {

    lateinit var prefManager: PrefManager
    private lateinit var sharedPreferences: SharedPreferences
    private val backgroundKey = "app_background_state"

    override fun onCreate() {
        super.onCreate()
        app = this
        prefManager = PrefManager.get(this)
        sharedPreferences = getSharedPreferences("app_state", MODE_PRIVATE)
        createChannels()
        // Register the lifecycle callback to track app state
        registerActivityLifecycleCallbacks(AppLifecycleCallbacks())
    }

    private class AppLifecycleCallbacks : Application.ActivityLifecycleCallbacks {
        private var activityReferences = 0

        override fun onActivityResumed(activity: Activity) {
            // App came to the foreground
            if (activityReferences == 0) {
                Log.e(TAG, "App resumed - from background")
                //AppStateHelper.setAppForegroundState(true)
                // Here, you can set flag to mark app as not killed
            }
            activityReferences++
        }

        override fun onActivityPaused(activity: Activity) {
            // App moved to the background
            activityReferences--
            if (activityReferences == 0) {
                // App is now in the background
                //AppStateHelper.setAppForegroundState(false)
                Log.e(TAG, "App paused - moving to background")
                // Save the state here (flag indicating the app is in the background)
            }
        }

        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
        override fun onActivityStarted(activity: Activity) {}
        override fun onActivityDestroyed(activity: Activity) {}
        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
        override fun onActivityStopped(activity: Activity) {}
    }

    override fun onTerminate() {
        super.onTerminate()
        // Here you cannot detect if the app was killed, but you can mark a flag
        Log.e(TAG, "Application Terminated (this is not always called)")
    }

    private fun createChannels() {
        val defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        Log.e("Notification", "Default ringtone URI: $defaultSound")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

            // Normal Notifications Channel
            val notificationChannel1 = NotificationChannel(
                CommonUtil.FlagNormalNotificationChannel,
                "Normal Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                enableLights(true)
                lightColor = Color.GREEN
                enableVibration(false)
                description = "Normal Notifications"
//                setSound(defaultSound, null)
            }
            notificationManager.createNotificationChannel(notificationChannel1)

            // Alarm Notifications Channel
            val notificationChannel2 = NotificationChannel(
                CommonUtil.FlagAlarmNotificationChannel,
                "Order Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                enableLights(true)
                lightColor = Color.GREEN
                enableVibration(true)
                description = "Order Notifications"
                setSound(
                    defaultSound, AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(notificationChannel2)
        }
    }


    companion object {
        lateinit var app: App
    }
}
