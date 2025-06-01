package com.dream.dream_ias.util

import android.app.Application
import android.app.Activity
import android.content.ContentValues.TAG
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log

class App : Application() {

    lateinit var prefManager: PrefManager
    private lateinit var sharedPreferences: SharedPreferences
    private val backgroundKey = "app_background_state"

    override fun onCreate() {
        super.onCreate()
        app = this
        prefManager = PrefManager.get(this)
        sharedPreferences = getSharedPreferences("app_state", MODE_PRIVATE)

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

    companion object {
        lateinit var app: App
    }
}
