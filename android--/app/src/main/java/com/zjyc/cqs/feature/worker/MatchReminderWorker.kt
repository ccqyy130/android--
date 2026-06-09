package com.zjyc.cqs.feature.worker

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.zjyc.cqs.MyApplication
import com.zjyc.cqs.R
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class MatchReminderWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val matchId = inputData.getString("matchId") ?: return Result.failure()
        val matchTitle = inputData.getString("matchTitle") ?: return Result.failure()
        val startTimeMillis = inputData.getLong("startTimeMillis", 0L)

        val intent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?.apply {
                // Replace with actual MatchDetailActivity class when available
                putExtra("matchId", matchId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            } ?: return Result.failure()

        val pendingIntent = PendingIntent.getActivity(
            context, matchId.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, MyApplication.MATCH_REMINDER_CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("比赛即将开始")
            .setContentText("$matchTitle 将在30分钟后开始")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(matchId.hashCode(), notification)
        return Result.success()
    }
}
