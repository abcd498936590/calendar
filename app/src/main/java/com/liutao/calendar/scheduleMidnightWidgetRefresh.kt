package com.liutao.calendar

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar

@SuppressLint("ServiceCast", "ScheduleExactAlarm")
fun scheduleMidnightWidgetRefresh(context: Context) {
    val intent = Intent(context, MidnightRefreshReceiver::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
        context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    // 设置为次日凌晨0:01
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 1)
        if (before(Calendar.getInstance())) { // 如果已过今天的0:01，设置到明天
            add(Calendar.DAY_OF_YEAR, 1)
        }
    }
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    alarmManager.setExactAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        calendar.timeInMillis,
        pendingIntent
    )
}