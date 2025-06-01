package com.dream.dream_ias.util

import android.app.Application
import android.util.Log

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Global initialization, e.g., initializing a logging library
        Log.d("MyApplication", "Application started")
        //AppStateHelper.setAppForegroundState(true)

    }

    override fun onTerminate() {
        super.onTerminate()
        //AppStateHelper.setAppForegroundState(false)

    }
}