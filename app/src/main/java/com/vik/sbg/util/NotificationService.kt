package com.vik.sbg.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.*
import com.vik.sbg.MainActivity
import com.vik.sbg.R
import com.vik.sbg.data.local.DailyShlokEntity
import com.vik.sbg.data.local.LocalDataSource
import com.vik.sbg.data.local.AppDatabase
import java.time.LocalTime
import java.util.concurrent.TimeUnit

class NotificationService(private val context: Context) {
    
    companion object {
        const val CHANNEL_ID = "daily_shlok_channel"
        const val NOTIFICATION_ID = 1001
        const val WORK_NAME = "daily_shlok_notification"
        
        fun scheduleDailyNotification(context: Context) {
            val workManager = WorkManager.getInstance(context)
            
            // Cancel existing work
            workManager.cancelUniqueWork(WORK_NAME)
            
            // Create periodic work request
            val dailyWorkRequest = PeriodicWorkRequestBuilder<DailyShlokWorker>(
                1, TimeUnit.DAYS
            ).setInitialDelay(calculateInitialDelay(), TimeUnit.MILLISECONDS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                        .build()
                )
                .build()
            
            workManager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.REPLACE,
                dailyWorkRequest
            )
        }
        
        private fun calculateInitialDelay(): Long {
            val now = LocalTime.now()
            val targetTime = LocalTime.of(8, 0) // 8:00 AM
            
            val delay = if (now.isBefore(targetTime)) {
                java.time.Duration.between(now, targetTime)
            } else {
                java.time.Duration.between(now, targetTime.plusHours(24))
            }
            
            return delay.toMillis()
        }
    }
    
    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Daily Shlok"
            val descriptionText = "Daily Bhagavad Gita shlok notifications"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableVibration(true)
                enableLights(true)
            }
            
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    fun showDailyShlokNotification(dailyShlok: DailyShlokEntity) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // Create intent for opening the app
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("open_daily_shlok", true)
            putExtra("chapter", dailyShlok.chapterNumber)
            putExtra("shlok", dailyShlok.shlokNumber)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Create big text style for long shlok
        val bigTextStyle = NotificationCompat.BigTextStyle()
            .bigText("${dailyShlok.shlokText}\n\n${dailyShlok.shlokMeaning}")
            .setBigContentTitle("आज का श्लोक - ${dailyShlok.chapterTitle}")
            .setSummaryText("अध्याय ${dailyShlok.chapterNumber}, श्लोक ${dailyShlok.shlokNumber}")
        
        // Create big picture style with Krishna and Arjuna image
        val bigPictureStyle = NotificationCompat.BigPictureStyle()
            .bigPicture(android.graphics.BitmapFactory.decodeResource(context.resources, R.drawable.krishna_arjuna))
            .setBigContentTitle("आज का श्लोक - ${dailyShlok.chapterTitle}")
            .setSummaryText("अध्याय ${dailyShlok.chapterNumber}, श्लोक ${dailyShlok.shlokNumber}")
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("आज का श्लोक")
            .setContentText("${dailyShlok.shlokText}")
            .setStyle(bigPictureStyle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .build()
        
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}

class DailyShlokWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        try {
            // Get daily shlok from service
            val dailyShlokService = DailyShlokService(
                applicationContext,
                LocalDataSource(applicationContext),
                AppDatabase.getDatabase(applicationContext).dailyShlokDao()
            )
            
            val dailyShlok = dailyShlokService.getDailyShlok()
            
            // Show notification
            val notificationService = NotificationService(applicationContext)
            notificationService.createNotificationChannel()
            notificationService.showDailyShlokNotification(dailyShlok)
            
            return Result.success()
        } catch (e: Exception) {
            return Result.retry()
        }
    }
} 