package com.vik.sbg.util

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioFileManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    companion object {
        private const val TAG = "AudioFileManager"
        
        // Sample audio files that could be available
        // Update this list when you add actual audio files
        private val SAMPLE_AUDIO_FILES = listOf(
            "chapter1_shlok1.mp3",
            "chapter1_shlok2.mp3", 
            "chapter2_shlok47.mp3",
            "chapter18_shlok78.mp3"
        )
    }
    
    /**
     * Check if an audio file exists in the assets folder
     */
    fun isAudioFileAvailable(fileName: String): Boolean {
        return try {
            context.assets.open("audio/$fileName").use { 
                true 
            }
        } catch (e: Exception) {
            Log.d(TAG, "Audio file not found: $fileName")
            false
        }
    }
    
    /**
     * Get list of all available audio files
     */
    fun getAvailableAudioFiles(): List<String> {
        return try {
            context.assets.list("audio")?.toList() ?: emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Error listing audio files: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * Get audio file name for a specific chapter and shlok
     */
    fun getAudioFileName(chapter: Int, shlokNumber: Int): String {
        return "chapter${chapter}_shlok${shlokNumber}.mp3"
    }
    
    /**
     * Check if audio is available for a specific chapter and shlok
     */
    fun isAudioAvailable(chapter: Int, shlokNumber: Int): Boolean {
        val fileName = getAudioFileName(chapter, shlokNumber)
        return isAudioFileAvailable(fileName)
    }
    
    /**
     * Get total count of available audio files
     */
    fun getTotalAudioFilesCount(): Int {
        return getAvailableAudioFiles().size
    }
    
    /**
     * Get audio files for a specific chapter
     */
    fun getAudioFilesForChapter(chapter: Int): List<String> {
        return getAvailableAudioFiles().filter { 
            it.startsWith("chapter${chapter}_") 
        }
    }
    
    /**
     * Get audio statistics
     */
    fun getAudioStatistics(): AudioStatistics {
        val allFiles = getAvailableAudioFiles()
        val chapters = allFiles.mapNotNull { fileName ->
            fileName.split("_").getOrNull(0)?.removePrefix("chapter")?.toIntOrNull()
        }.distinct().sorted()
        
        return AudioStatistics(
            totalFiles = allFiles.size,
            availableChapters = chapters,
            totalChapters = 18 // Total chapters in Bhagwat Geeta
        )
    }
    
    data class AudioStatistics(
        val totalFiles: Int,
        val availableChapters: List<Int>,
        val totalChapters: Int
    ) {
        val coveragePercentage: Double
            get() = if (totalChapters > 0) {
                (availableChapters.size.toDouble() / totalChapters) * 100
            } else 0.0
    }
} 