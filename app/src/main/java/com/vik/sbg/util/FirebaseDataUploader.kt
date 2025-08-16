package com.vik.sbg.util

import android.content.Context
import android.util.Log
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.domain.model.Shlok
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class FirebaseDataUploader(private val context: Context) {
    
    companion object {
        private const val TAG = "FirebaseDataUploader"
    }
    
    private val database: FirebaseDatabase = Firebase.database
    
    suspend fun uploadAllData() {
        try {
            Log.d(TAG, "Starting data upload to Firebase...")
            
            // Upload chapters list first
            uploadChaptersList()
            
            // Upload all chapter data
            for (chapterNum in 1..18) {
                uploadChapterData(chapterNum)
                // Small delay to avoid overwhelming Firebase
                kotlinx.coroutines.delay(100)
            }
            
            Log.d(TAG, "All data uploaded successfully to Firebase!")
            
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading data to Firebase", e)
            throw e
        }
    }
    
    private suspend fun uploadChaptersList() {
        try {
            val chaptersJson = loadJsonFromAssets("chapters.json")
            val chaptersArray = JSONArray(chaptersJson)
            val chapters = mutableListOf<Chapter>()
            
            for (i in 0 until chaptersArray.length()) {
                val chapterObj = chaptersArray.getJSONObject(i)
                val chapter = Chapter(
                    chapterNumber = chapterObj.getInt("chapterNumber"),
                    title = chapterObj.getString("title"),
                    description = chapterObj.getString("description"),
                    totalShloks = chapterObj.getInt("totalShloks")
                )
                chapters.add(chapter)
            }
            
            // Upload to Firebase
            val chaptersRef = database.getReference("chapters")
            chaptersRef.setValue(chapters.toMap()).await()
            
            Log.d(TAG, "Chapters list uploaded successfully: ${chapters.size} chapters")
            
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading chapters list", e)
            throw e
        }
    }
    
    private suspend fun uploadChapterData(chapterNum: Int) {
        try {
            val fileName = "chapter_$chapterNum.json"
            val chapterJson = loadJsonFromAssets(fileName)
            val chapterObj = JSONObject(chapterJson)
            
            val shloksArray = chapterObj.getJSONArray("shloks")
            val shloks = mutableListOf<Shlok>()
            
            for (i in 0 until shloksArray.length()) {
                val shlokObj = shloksArray.getJSONObject(i)
                val shlok = Shlok(
                    shlokNumber = shlokObj.getInt("shlokNumber"),
                    sanskrit = shlokObj.getString("sanskrit"),
                    hindi = shlokObj.getString("hindi"),
                    english = shlokObj.getString("english"),
                    chapter = chapterNum
                )
                shloks.add(shlok)
            }
            
            // Upload to Firebase
            val shloksRef = database.getReference("shloks").child(chapterNum.toString())
            shloksRef.setValue(shloks.toMap()).await()
            
            Log.d(TAG, "Chapter $chapterNum uploaded successfully: ${shloks.size} shloks")
            
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading chapter $chapterNum", e)
            // Continue with other chapters even if one fails
        }
    }
    
    suspend fun uploadEnhancedChapter1() {
        try {
            val fileName = "chapter_1_enhanced.json"
            val chapterJson = loadJsonFromAssets(fileName)
            val chapterObj = JSONObject(chapterJson)
            
            val shloksArray = chapterObj.getJSONArray("shloks")
            val shloks = mutableListOf<Shlok>()
            
            for (i in 0 until shloksArray.length()) {
                val shlokObj = shloksArray.getJSONObject(i)
                val shlok = Shlok(
                    shlokNumber = shlokObj.getInt("shlokNumber"),
                    sanskrit = shlokObj.getString("sanskrit"),
                    hindi = shlokObj.getString("hindi"),
                    english = shlokObj.getString("english"),
                    chapter = 1
                )
                shloks.add(shlok)
            }
            
            // Upload to Firebase
            val shloksRef = database.getReference("shloks").child("1")
            shloksRef.setValue(shloks.toMap()).await()
            
            Log.d(TAG, "Enhanced Chapter 1 uploaded successfully: ${shloks.size} shloks")
            
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading enhanced chapter 1", e)
            throw e
        }
    }
    
    private fun loadJsonFromAssets(fileName: String): String {
        return try {
            context.assets.open(fileName).bufferedReader().use { it.readText() }
        } catch (e: IOException) {
            Log.e(TAG, "Error reading file: $fileName", e)
            throw e
        }
    }
    
    private fun List<Chapter>.toMap(): Map<String, Any> {
        return this.associate { 
            it.chapterNumber.toString() to mapOf(
                "chapterNumber" to it.chapterNumber,
                "title" to it.title,
                "description" to it.description,
                "totalShloks" to it.totalShloks
            )
        }
    }
    
    private fun List<Shlok>.toMap(): Map<String, Any> {
        return this.associate { 
            it.shlokNumber.toString() to mapOf(
                "shlokNumber" to it.shlokNumber,
                "sanskrit" to it.sanskrit,
                "hindi" to it.hindi,
                "english" to it.english,
                "chapter" to it.chapter
            )
        }
    }
}
