package com.vik.sbg.util

import android.content.Context
import android.content.SharedPreferences
import com.vik.sbg.presentation.profile.ProfileViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReadingProgressService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        "reading_progress",
        Context.MODE_PRIVATE
    )
    
    companion object {
        private const val KEY_LAST_READ_DATE = "last_read_date"
        private const val KEY_CURRENT_STREAK = "current_streak"
        private const val KEY_MAX_STREAK = "max_streak"
        private const val KEY_TOTAL_READING_TIME = "total_reading_time"
        private const val KEY_SHLOKS_READ_TODAY = "shloks_read_today"
        private const val KEY_TOTAL_SHLOKS_READ = "total_shloks_read"
    }
    
    // Safely read last_read_date even if legacy value was stored as Long (timestamp)
    private fun readLastReadDateSafely(): String {
        val raw = sharedPreferences.all[KEY_LAST_READ_DATE]
        return when (raw) {
            is String -> raw
            is Long -> SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(raw))
            else -> ""
        }
    }
    
    fun recordShlokRead() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val lastReadDate = readLastReadDateSafely()
        
        // Increment shloks read today
        val shloksReadToday = sharedPreferences.getInt(KEY_SHLOKS_READ_TODAY, 0) + 1
        sharedPreferences.edit().putInt(KEY_SHLOKS_READ_TODAY, shloksReadToday).apply()
        
        // Increment total shloks read
        val totalShloksRead = sharedPreferences.getInt(KEY_TOTAL_SHLOKS_READ, 0) + 1
        sharedPreferences.edit().putInt(KEY_TOTAL_SHLOKS_READ, totalShloksRead).apply()
        
        // Update reading streak
        updateReadingStreak(today, lastReadDate)
        
        // Always persist last_read_date as String going forward
        sharedPreferences.edit().putString(KEY_LAST_READ_DATE, today).apply()
        
        // Debug logging
        android.util.Log.d("ReadingProgress", "Shlok read recorded. Today: $today, LastRead: $lastReadDate, TotalRead: $totalShloksRead, TodayRead: $shloksReadToday")
    }
    
    private fun updateReadingStreak(today: String, lastReadDate: String) {
        if (lastReadDate == today) {
            // Already read today, no streak update needed
            return
        }
        
        val currentStreak = sharedPreferences.getInt(KEY_CURRENT_STREAK, 0)
        val maxStreak = sharedPreferences.getInt(KEY_MAX_STREAK, 0)
        
        if (lastReadDate.isEmpty()) {
            // First time reading
            sharedPreferences.edit()
                .putString(KEY_LAST_READ_DATE, today)
                .putInt(KEY_CURRENT_STREAK, 1)
                .putInt(KEY_MAX_STREAK, 1)
                .apply()
        } else {
            val lastDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(lastReadDate)
            val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(today)
            
            if (lastDate != null && todayDate != null) {
                val diffInDays = ((todayDate.time - lastDate.time) / (1000 * 60 * 60 * 24)).toInt()
                
                when {
                    diffInDays == 1 -> {
                        // Consecutive day
                        val newStreak = currentStreak + 1
                        val newMaxStreak = maxOf(maxStreak, newStreak)
                        sharedPreferences.edit()
                            .putString(KEY_LAST_READ_DATE, today)
                            .putInt(KEY_CURRENT_STREAK, newStreak)
                            .putInt(KEY_MAX_STREAK, newMaxStreak)
                            .apply()
                    }
                    diffInDays > 1 -> {
                        // Streak broken
                        sharedPreferences.edit()
                            .putString(KEY_LAST_READ_DATE, today)
                            .putInt(KEY_CURRENT_STREAK, 1)
                            .apply()
                    }
                    // diffInDays == 0 means same day, no update needed
                }
            }
        }
    }
    
    fun recordReadingTime(minutes: Int) {
        val totalTime = sharedPreferences.getInt(KEY_TOTAL_READING_TIME, 0) + minutes
        sharedPreferences.edit().putInt(KEY_TOTAL_READING_TIME, totalTime).apply()
    }
    
    fun getCurrentStreak(): Int {
        return sharedPreferences.getInt(KEY_CURRENT_STREAK, 0)
    }
    
    fun getMaxStreak(): Int {
        return sharedPreferences.getInt(KEY_MAX_STREAK, 0)
    }
    
    fun getTotalShloksRead(): Int {
        return sharedPreferences.getInt(KEY_TOTAL_SHLOKS_READ, 0)
    }
    
    fun getTotalReadingTime(): Int {
        return sharedPreferences.getInt(KEY_TOTAL_READING_TIME, 0)
    }
    
    fun getShloksReadToday(): Int {
        return sharedPreferences.getInt(KEY_SHLOKS_READ_TODAY, 0)
    }
    
    fun getLastReadDate(): String {
        return readLastReadDateSafely()
    }
    
    fun resetDailyProgress() {
        sharedPreferences.edit().putInt(KEY_SHLOKS_READ_TODAY, 0).apply()
    }
    
    fun syncWithProfile(profileViewModel: ProfileViewModel) {
        val currentStreak = getCurrentStreak()
        val totalShloksRead = getTotalShloksRead()
        val totalReadingTime = getTotalReadingTime()
        
        profileViewModel.updateReadingStreak(currentStreak)
        profileViewModel.updateShloksRead(totalShloksRead)
        profileViewModel.updateReadingTime(totalReadingTime)
    }
    
    fun isReadingStreakActive(): Boolean {
        val lastReadDate = getLastReadDate()
        if (lastReadDate.isEmpty()) return false
        
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        return lastReadDate == today
    }
    
    fun getDaysSinceLastRead(): Int {
        val lastReadDate = getLastReadDate()
        if (lastReadDate.isEmpty()) return 0
        
        val lastDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(lastReadDate)
        val today = Date()
        
        return if (lastDate != null) {
            ((today.time - lastDate.time) / (1000 * 60 * 60 * 24)).toInt()
        } else {
            0
        }
    }
} 