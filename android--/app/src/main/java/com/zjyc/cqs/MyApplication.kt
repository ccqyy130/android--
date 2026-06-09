package com.zjyc.cqs

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.amap.api.location.AMapLocationClient
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AMapLocationClient.updatePrivacyShow(this, true, true)
        AMapLocationClient.updatePrivacyAgree(this, true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                MATCH_REMINDER_CHANNEL, "比赛提醒", NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "比赛开始前30分钟提醒" }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
    companion object { const val MATCH_REMINDER_CHANNEL = "match_reminder" }
}
