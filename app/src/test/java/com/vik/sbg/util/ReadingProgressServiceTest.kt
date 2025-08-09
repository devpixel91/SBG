package com.vik.sbg.util

import android.content.Context
import android.content.SharedPreferences
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import io.mockk.verify

import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import java.text.SimpleDateFormat
import java.util.*

class ReadingProgressServiceTest {
    
    private lateinit var readingProgressService: ReadingProgressService
    private lateinit var mockContext: Context
    private lateinit var mockSharedPreferences: SharedPreferences
    private lateinit var mockEditor: SharedPreferences.Editor
    
    @Before
    fun setUp() {
        mockContext = mockk<Context>()
        mockSharedPreferences = mockk<SharedPreferences>()
        mockEditor = mockk<SharedPreferences.Editor>()
        
        every { mockContext.getSharedPreferences(any(), any()) } returns mockSharedPreferences
        every { mockSharedPreferences.edit() } returns mockEditor
        every { mockEditor.putInt(any(), any()) } returns mockEditor
        every { mockEditor.putString(any(), any()) } returns mockEditor
        every { mockEditor.apply() } just Runs
        
        readingProgressService = ReadingProgressService(mockContext)
    }
    
    @Test
    fun `recordShlokRead should increment total shloks read`() {
        // Given
        every { mockSharedPreferences.getInt("total_shloks_read", 0) } returns 5
        every { mockSharedPreferences.getInt("shloks_read_today", 0) } returns 2
        every { mockSharedPreferences.getString("last_read_date", "") } returns ""
        every { mockSharedPreferences.getInt("current_streak", 0) } returns 0
        every { mockSharedPreferences.getInt("max_streak", 0) } returns 0
        
        // When
        readingProgressService.recordShlokRead()
        
        // Then
        verify {
            mockEditor.putInt("total_shloks_read", 6)
            mockEditor.putInt("shloks_read_today", 3)
            mockEditor.apply()
        }
    }
    
    @Test
    fun `recordShlokRead should start streak for first time reader`() {
        // Given
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        every { mockSharedPreferences.getInt("total_shloks_read", 0) } returns 0
        every { mockSharedPreferences.getInt("shloks_read_today", 0) } returns 0
        every { mockSharedPreferences.getString("last_read_date", "") } returns ""
        every { mockSharedPreferences.getInt("current_streak", 0) } returns 0
        every { mockSharedPreferences.getInt("max_streak", 0) } returns 0
        
        // When
        readingProgressService.recordShlokRead()
        
        // Then
        verify {
            mockEditor.putString("last_read_date", today)
            mockEditor.putInt("current_streak", 1)
            mockEditor.putInt("max_streak", 1)
            mockEditor.apply()
        }
    }
    
    @Test
    fun `recordShlokRead should increment streak for consecutive days`() {
        // Given
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000))
        
        every { mockSharedPreferences.getInt("total_shloks_read", 0) } returns 10
        every { mockSharedPreferences.getInt("shloks_read_today", 0) } returns 1
        every { mockSharedPreferences.getString("last_read_date", "") } returns yesterday
        every { mockSharedPreferences.getInt("current_streak", 0) } returns 3
        every { mockSharedPreferences.getInt("max_streak", 0) } returns 5
        
        // When
        readingProgressService.recordShlokRead()
        
        // Then
        verify {
            mockEditor.putString("last_read_date", today)
            mockEditor.putInt("current_streak", 4)
            mockEditor.putInt("max_streak", 5) // Should remain 5 as 4 < 5
            mockEditor.apply()
        }
    }
    
    @Test
    fun `recordShlokRead should break streak for non-consecutive days`() {
        // Given
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val twoDaysAgo = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(System.currentTimeMillis() - 2 * 24 * 60 * 60 * 1000))
        
        every { mockSharedPreferences.getInt("total_shloks_read", 0) } returns 10
        every { mockSharedPreferences.getInt("shloks_read_today", 0) } returns 1
        every { mockSharedPreferences.getString("last_read_date", "") } returns twoDaysAgo
        every { mockSharedPreferences.getInt("current_streak", 0) } returns 5
        every { mockSharedPreferences.getInt("max_streak", 0) } returns 5
        
        // When
        readingProgressService.recordShlokRead()
        
        // Then
        verify {
            mockEditor.putString("last_read_date", today)
            mockEditor.putInt("current_streak", 1) // Reset to 1
            mockEditor.apply()
        }
    }
    
    @Test
    fun `recordShlokRead should not update streak for same day`() {
        // Given
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        
        every { mockSharedPreferences.getInt("total_shloks_read", 0) } returns 10
        every { mockSharedPreferences.getInt("shloks_read_today", 0) } returns 1
        every { mockSharedPreferences.getString("last_read_date", "") } returns today
        every { mockSharedPreferences.getInt("current_streak", 0) } returns 3
        every { mockSharedPreferences.getInt("max_streak", 0) } returns 5
        
        // When
        readingProgressService.recordShlokRead()
        
        // Then
        verify(exactly = 0) {
            mockEditor.putString("last_read_date", any())
            mockEditor.putInt("current_streak", any())
            mockEditor.putInt("max_streak", any())
        }
    }
    
    @Test
    fun `recordReadingTime should increment total reading time`() {
        // Given
        every { mockSharedPreferences.getInt("total_reading_time", 0) } returns 30
        
        // When
        readingProgressService.recordReadingTime(15)
        
        // Then
        verify {
            mockEditor.putInt("total_reading_time", 45)
            mockEditor.apply()
        }
    }
    
    @Test
    fun `getCurrentStreak should return current streak`() {
        // Given
        every { mockSharedPreferences.getInt("current_streak", 0) } returns 7
        
        // When
        val result = readingProgressService.getCurrentStreak()
        
        // Then
        assertEquals(7, result)
    }
    
    @Test
    fun `getTotalShloksRead should return total shloks read`() {
        // Given
        every { mockSharedPreferences.getInt("total_shloks_read", 0) } returns 25
        
        // When
        val result = readingProgressService.getTotalShloksRead()
        
        // Then
        assertEquals(25, result)
    }
    
    @Test
    fun `getTotalReadingTime should return total reading time`() {
        // Given
        every { mockSharedPreferences.getInt("total_reading_time", 0) } returns 120
        
        // When
        val result = readingProgressService.getTotalReadingTime()
        
        // Then
        assertEquals(120, result)
    }
    
    @Test
    fun `isReadingStreakActive should return true for today`() {
        // Given
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        every { mockSharedPreferences.getString("last_read_date", "") } returns today
        
        // When
        val result = readingProgressService.isReadingStreakActive()
        
        // Then
        assertTrue(result)
    }
    
    @Test
    fun `isReadingStreakActive should return false for yesterday`() {
        // Given
        val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000))
        every { mockSharedPreferences.getString("last_read_date", "") } returns yesterday
        
        // When
        val result = readingProgressService.isReadingStreakActive()
        
        // Then
        assertFalse(result)
    }
    
    @Test
    fun `resetDailyProgress should reset shloks read today`() {
        // When
        readingProgressService.resetDailyProgress()
        
        // Then
        verify {
            mockEditor.putInt("shloks_read_today", 0)
            mockEditor.apply()
        }
    }
} 