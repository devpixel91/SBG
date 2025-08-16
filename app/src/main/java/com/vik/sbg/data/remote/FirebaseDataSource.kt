package com.vik.sbg.data.remote

import android.content.Context
import android.util.Log
import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.domain.model.Shlok
import com.vik.sbg.util.GeetaDataCache
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FirebaseDataSource(
    private val context: Context
) {
    private val TAG = "FirebaseDataSource"
    private val geetaDataCache = GeetaDataCache(context)

    fun getChapters(): Flow<List<Chapter>> = callbackFlow {
        try {
            Log.d(TAG, "Getting chapters with cache")
            val chaptersFlow = geetaDataCache.getChaptersWithCache()
            
            val listener = chaptersFlow.collect { chapters ->
                if (chapters.isNotEmpty()) {
                    Log.d(TAG, "Chapters received: ${chapters.size} chapters")
                    trySend(chapters).isSuccess
                }
            }
            
            awaitClose {
                Log.d(TAG, "Chapters listener removed")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception in getChapters", e)
            trySend(emptyList<Chapter>()).isSuccess
            close(e)
        }
    }

    fun getShloksByChapter(chapter: Int): Flow<List<Shlok>> = callbackFlow {
        try {
            Log.d(TAG, "Getting shloks for chapter $chapter with cache")
            val shloksFlow = geetaDataCache.getShloksByChapterWithCache(chapter)
            
            val listener = shloksFlow.collect { shloks ->
                if (shloks.isNotEmpty()) {
                    Log.d(TAG, "Shloks received for chapter $chapter: ${shloks.size} shloks")
                    trySend(shloks).isSuccess
                }
            }
            
            awaitClose {
                Log.d(TAG, "Shloks listener for chapter $chapter removed")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception in getShloksByChapter for chapter $chapter", e)
            trySend(emptyList<Shlok>()).isSuccess
            close(e)
        }
    }

    suspend fun getShlokDetail(chapter: Int, number: Int): Shlok? {
        return try {
            Log.d(TAG, "Getting shlok detail for chapter $chapter, number $number")
            
            val shloks = geetaDataCache.getShloksByChapterWithCache(chapter).collect { shloksList ->
                if (shloksList.isNotEmpty()) {
                    val shlok = shloksList.find { it.shlokNumber == number }
                    if (shlok != null) {
                        Log.d(TAG, "Shlok detail found successfully")
                        return shlok
                    } else {
                        Log.w(TAG, "Shlok detail not found for chapter $chapter, number $number")
                        return null
                    }
                }
            }
            
            null
        } catch (e: Exception) {
            Log.e(TAG, "Exception in getShlokDetail for chapter $chapter, number $number", e)
            null
        }
    }
}
