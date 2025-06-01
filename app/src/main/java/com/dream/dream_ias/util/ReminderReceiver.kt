package com.dream.dream_ias.util

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.CalendarContract.Reminders
import androidx.annotation.RequiresApi
import com.dream.dream_ias.activity.AlarmActivity

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        val reminderIntent = Intent(context, AlarmActivity::class.java)
        reminderIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) // Ensure the activity is launched
        context?.startActivity(reminderIntent)    }
}

object AlarmUtils {
    @RequiresApi(Build.VERSION_CODES.M)
    @SuppressLint("ServiceCast")
    fun setAlarm(context: Context?, time: Long) {
        val intent = Intent(context, ReminderReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            time.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val alarmManager = context?.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP , time ,pendingIntent)

    }

    fun cancelAlarm(context: Context?, time: Long) {
        val intent = Intent(context, ReminderReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            time.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val alarmManager = context?.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)

    }
}