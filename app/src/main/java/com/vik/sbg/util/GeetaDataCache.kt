package com.vik.sbg.util

import android.content.Context
import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.domain.model.Shlok
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException

class GeetaDataCache(private val context: Context) {
    
    companion object {
        private const val TAG = "GeetaDataCache"
        private const val CACHE_DIR = "geeta_cache"
        private const val CHAPTERS_CACHE_FILE = "chapters_cache.json"
        private const val SHLOKS_CACHE_PREFIX = "shloks_cache_"
        private const val MAX_CACHE_SIZE = 50 * 1024 * 1024 // 50MB
    }
    
    private val database: FirebaseDatabase = Firebase.database
    private val cacheDir: File = File(context.filesDir, CACHE_DIR).apply {
        if (!exists()) mkdirs()
    }
    
    suspend fun getChaptersWithCache(): Flow<List<Chapter>> = callbackFlow {
        try {
            // Try local cache first
            var chapters = getCachedChapters()
            
            if (chapters.isNotEmpty()) {
                Log.d(TAG, "Chapters loaded from cache: ${chapters.size}")
                trySend(chapters)
            }
            
            // Try Firebase
            try {
                val firebaseChapters = getChaptersFromFirebase()
                if (firebaseChapters.isNotEmpty()) {
                    chapters = firebaseChapters
                    // Cache the Firebase data
                    cacheChapters(chapters)
                    Log.d(TAG, "Chapters loaded from Firebase: ${chapters.size}")
                    trySend(chapters)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Firebase failed, trying assets fallback", e)
            }
            
            // Fallback to assets if everything else fails
            if (chapters.isEmpty()) {
                chapters = loadChaptersFromAssets()
                if (chapters.isNotEmpty()) {
                    // Cache the assets data
                    cacheChapters(chapters)
                    // Upload to Firebase for future use
                    try {
                        uploadChaptersToFirebase(chapters)
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to upload chapters to Firebase", e)
                    }
                    Log.d(TAG, "Chapters loaded from assets: ${chapters.size}")
                    trySend(chapters)
                }
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error getting chapters", e)
            trySend(emptyList())
        }
        
        awaitClose {
            Log.d(TAG, "Chapters listener closed")
        }
    }
    
    suspend fun getShloksByChapterWithCache(chapter: Int): Flow<List<Shlok>> = callbackFlow {
        try {
            // Try local cache first
            var shloks = getCachedShloks(chapter)
            
            if (shloks.isNotEmpty()) {
                Log.d(TAG, "Shloks for chapter $chapter loaded from cache: ${shloks.size}")
                trySend(shloks)
            }
            
            // Try Firebase
            try {
                val firebaseShloks = getShloksFromFirebase(chapter)
                if (firebaseShloks.isNotEmpty()) {
                    shloks = firebaseShloks
                    // Cache the Firebase data
                    cacheShloks(chapter, shloks)
                    Log.d(TAG, "Shloks for chapter $chapter loaded from Firebase: ${shloks.size}")
                    trySend(shloks)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Firebase failed for chapter $chapter, trying assets fallback", e)
            }
            
            // Fallback to assets if everything else fails
            if (shloks.isEmpty()) {
                shloks = loadShloksFromAssets(chapter)
                if (shloks.isNotEmpty()) {
                    // Cache the assets data
                    cacheShloks(chapter, shloks)
                    // Upload to Firebase for future use
                    try {
                        uploadShloksToFirebase(chapter, shloks)
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to upload shloks for chapter $chapter to Firebase", e)
                    }
                    Log.d(TAG, "Shloks for chapter $chapter loaded from assets: ${shloks.size}")
                    trySend(shloks)
                }
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error getting shloks for chapter $chapter", e)
            trySend(emptyList())
        }
        
        awaitClose {
            Log.d(TAG, "Shloks listener for chapter $chapter closed")
        }
    }
    
    private suspend fun getCachedChapters(): List<Chapter> {
        return try {
            val cacheFile = File(cacheDir, CHAPTERS_CACHE_FILE)
            if (cacheFile.exists()) {
                val json = cacheFile.readText()
                val jsonArray = JSONArray(json)
                val chapters = mutableListOf<Chapter>()
                
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    chapters.add(Chapter(
                        chapterNumber = obj.getInt("chapterNumber"),
                        title = obj.getString("title"),
                        description = obj.getString("description"),
                        totalShloks = obj.getInt("totalShloks")
                    ))
                }
                chapters
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error reading cached chapters", e)
            emptyList()
        }
    }
    
    private suspend fun getCachedShloks(chapter: Int): List<Shlok> {
        return try {
            val cacheFile = File(cacheDir, "$SHLOKS_CACHE_PREFIX$chapter.json")
            if (cacheFile.exists()) {
                val json = cacheFile.readText()
                val jsonArray = JSONArray(json)
                val shloks = mutableListOf<Shlok>()
                
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    shloks.add(Shlok(
                        shlokNumber = obj.getInt("shlokNumber"),
                        sanskrit = obj.getString("sanskrit"),
                        hindi = obj.getString("hindi"),
                        english = obj.getString("english"),
                        chapter = chapter
                    ))
                }
                shloks
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error reading cached shloks for chapter $chapter", e)
            emptyList()
        }
    }
    
    private suspend fun cacheChapters(chapters: List<Chapter>) {
        try {
            val cacheFile = File(cacheDir, CHAPTERS_CACHE_FILE)
            val jsonArray = JSONArray()
            
            chapters.forEach { chapter ->
                val obj = JSONObject().apply {
                    put("chapterNumber", chapter.chapterNumber)
                    put("title", chapter.title)
                    put("description", chapter.description)
                    put("totalShloks", chapter.totalShloks)
                }
                jsonArray.put(obj)
            }
            
            cacheFile.writeText(jsonArray.toString())
            Log.d(TAG, "Chapters cached successfully")
            
        } catch (e: Exception) {
            Log.e(TAG, "Error caching chapters", e)
        }
    }
    
    private suspend fun cacheShloks(chapter: Int, shloks: List<Shlok>) {
        try {
            val cacheFile = File(cacheDir, "$SHLOKS_CACHE_PREFIX$chapter.json")
            val jsonArray = JSONArray()
            
            shloks.forEach { shlok ->
                val obj = JSONObject().apply {
                    put("shlokNumber", shlok.shlokNumber)
                    put("sanskrit", shlok.sanskrit)
                    put("hindi", shlok.hindi)
                    put("english", shlok.english)
                    put("chapter", shlok.chapter)
                }
                jsonArray.put(obj)
            }
            
            cacheFile.writeText(jsonArray.toString())
            Log.d(TAG, "Shloks for chapter $chapter cached successfully")
            
        } catch (e: Exception) {
            Log.e(TAG, "Error caching shloks for chapter $chapter", e)
        }
    }
    
    private suspend fun getChaptersFromFirebase(): List<Chapter> {
        return try {
            val snapshot = database.getReference("chapters").get().await()
            val chapters = mutableListOf<Chapter>()
            
            for (child in snapshot.children) {
                val chapter = child.getValue(Chapter::class.java)
                if (chapter != null) {
                    chapters.add(chapter)
                }
            }
            
            chapters.sortedBy { it.chapterNumber }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error getting chapters from Firebase", e)
            emptyList()
        }
    }
    
    private suspend fun getShloksFromFirebase(chapter: Int): List<Shlok> {
        return try {
            val snapshot = database.getReference("shloks").child(chapter.toString()).get().await()
            val shloks = mutableListOf<Shlok>()
            
            for (child in snapshot.children) {
                val shlok = child.getValue(Shlok::class.java)
                if (shlok != null) {
                    shloks.add(shlok)
                }
            }
            
            shloks.sortedBy { it.shlokNumber }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error getting shloks from Firebase for chapter $chapter", e)
            emptyList()
        }
    }
    
    private suspend fun loadChaptersFromAssets(): List<Chapter> {
        return try {
            val json = loadJsonFromAssets("chapters.json")
            val jsonArray = JSONArray(json)
            val chapters = mutableListOf<Chapter>()
            
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                chapters.add(Chapter(
                    chapterNumber = obj.getInt("chapterNumber"),
                    title = obj.getString("title"),
                    description = obj.getString("description"),
                    totalShloks = obj.getInt("totalShloks")
                ))
            }
            
            chapters
            
        } catch (e: Exception) {
            Log.e(TAG, "Error loading chapters from assets", e)
            emptyList()
        }
    }
    
    private suspend fun loadShloksFromAssets(chapter: Int): List<Shlok> {
        return try {
            val fileName = "chapter_$chapter.json"
            val json = loadJsonFromAssets(fileName)
            val jsonObj = JSONObject(json)
            val shloksArray = jsonObj.getJSONArray("shloks")
            val shloks = mutableListOf<Shlok>()
            
            for (i in 0 until shloksArray.length()) {
                val obj = shloksArray.getJSONObject(i)
                shloks.add(Shlok(
                    shlokNumber = obj.getInt("shlokNumber"),
                    sanskrit = obj.getString("sanskrit"),
                    hindi = obj.getString("hindi"),
                    english = obj.getString("english"),
                    chapter = chapter
                ))
            }
            
            shloks
            
        } catch (e: Exception) {
            Log.e(TAG, "Error loading shloks from assets for chapter $chapter", e)
            emptyList()
        }
    }
    
    private suspend fun uploadChaptersToFirebase(chapters: List<Chapter>) {
        try {
            val chaptersRef = database.getReference("chapters")
            chaptersRef.setValue(chapters.toMap()).await()
            Log.d(TAG, "Chapters uploaded to Firebase successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading chapters to Firebase", e)
            throw e
        }
    }
    
    private suspend fun uploadShloksToFirebase(chapter: Int, shloks: List<Shlok>) {
        try {
            val shloksRef = database.getReference("shloks").child(chapter.toString())
            shloksRef.setValue(shloks.toMap()).await()
            Log.d(TAG, "Shloks for chapter $chapter uploaded to Firebase successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading shloks to Firebase for chapter $chapter", e)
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
    
    fun clearCache() {
        try {
            cacheDir.listFiles()?.forEach { it.delete() }
            Log.d(TAG, "Cache cleared successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error clearing cache", e)
        }
    }
    
    fun getCacheSize(): Long {
        return try {
            cacheDir.walkTopDown()
                .filter { it.isFile }
                .map { it.length() }
                .sum()
        } catch (e: Exception) {
            Log.e(TAG, "Error calculating cache size", e)
            0L
        }
    }
}
