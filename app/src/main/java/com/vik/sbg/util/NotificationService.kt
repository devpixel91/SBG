package com.vik.sbg.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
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
            val descriptionText = "Daily Bhagavad Gita shlok notifications with wisdom and guidance"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
                lightColor = Color.parseColor("#FF6B35") // Orange color
            }
            
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    fun showDailyShlokNotification(dailyShlok: DailyShlokEntity) {
        showDailyShlokNotification(dailyShlok, false)
    }
    
    fun showDailyShlokNotification(dailyShlok: DailyShlokEntity, isTest: Boolean = false) {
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
        
        // Create beautiful notification image
        val notificationImage = createNotificationImage(dailyShlok)
        
        // Create big picture style with custom image
        val bigPictureStyle = NotificationCompat.BigPictureStyle()
            .bigPicture(notificationImage)
            .setBigContentTitle("🕉️ आज का श्लोक")
            .setSummaryText("अध्याय ${dailyShlok.chapterNumber} • श्लोक ${dailyShlok.shlokNumber}")
        
        // Create the main notification
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setLargeIcon(notificationImage)
            .setContentTitle("🕉️ आज का श्लोक - ${dailyShlok.chapterTitle}")
            .setContentText("${dailyShlok.shlokText}")
            .setStyle(bigPictureStyle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setColor(ContextCompat.getColor(context, R.color.primary_orange))
            .setVibrate(longArrayOf(0, 500, 200, 500)) // Custom vibration pattern
            .setLights(ContextCompat.getColor(context, R.color.primary_orange), 1000, 1000)
            .build()
        
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
    
    fun showTestNotification() {
        val testShlok = DailyShlokEntity(
            date = java.time.LocalDate.now().toString(),
            chapterNumber = 1,
            chapterTitle = "अर्जुन विषाद योग",
            shlokNumber = 1,
            shlokText = "धृतराष्ट्र उवाच | धर्मक्षेत्रे कुरुक्षेत्रे समवेता युयुत्सवः | मामकाः पाण्डवाश्चैव किमकुर्वत सञ्जय ||",
            shlokMeaning = "धृतराष्ट्र ने कहा: हे संजय! धर्मभूमि कुरुक्षेत्र में युद्ध के लिए एकत्रित हुए मेरे और पांडु के पुत्रों ने क्या किया?"
        )
        showDailyShlokNotification(testShlok, true)
    }
    
    private fun createNotificationImage(dailyShlok: DailyShlokEntity): Bitmap {
        // Create a bitmap with dimensions suitable for notification
        val width = 512
        val height = 256
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // Create gradient background
        val paint = Paint().apply {
            isAntiAlias = true
        }
        
        // Draw gradient background (orange to gold)
        val gradientPaint = Paint().apply {
            isAntiAlias = true
            shader = android.graphics.LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                Color.parseColor("#FF6B35"), // Orange
                Color.parseColor("#FFD700"), // Gold
                android.graphics.Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), gradientPaint)
        
        // Draw decorative border
        val borderPaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 8f
            isAntiAlias = true
        }
        canvas.drawRect(4f, 4f, (width - 4).toFloat(), (height - 4).toFloat(), borderPaint)
        
        // Draw Om symbol or decorative element
        val omPaint = Paint().apply {
            color = Color.WHITE
            textSize = 48f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("🕉️", width / 2f, 60f, omPaint)
        
        // Draw chapter info
        val chapterPaint = Paint().apply {
            color = Color.WHITE
            textSize = 24f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("अध्याय ${dailyShlok.chapterNumber} • श्लोक ${dailyShlok.shlokNumber}", 
                       width / 2f, 100f, chapterPaint)
        
        // Draw chapter title
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText(dailyShlok.chapterTitle, width / 2f, 130f, titlePaint)
        
        // Draw decorative line
        val linePaint = Paint().apply {
            color = Color.WHITE
            strokeWidth = 2f
            isAntiAlias = true
        }
        canvas.drawLine(50f, 150f, (width - 50).toFloat(), 150f, linePaint)
        
        // Draw inspirational text
        val inspirationPaint = Paint().apply {
            color = Color.WHITE
            textSize = 16f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("आज का ज्ञान", width / 2f, 180f, inspirationPaint)
        
        return bitmap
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