package com.vik.sbg.data.remote

import com.google.firebase.database.FirebaseDatabase
import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.domain.model.Shlok
import android.util.Log
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseDataSource {
    private val TAG = "FirebaseDataSource"
    private val database = FirebaseDatabase.getInstance().reference

    fun getChapters(): Flow<List<Chapter>> = callbackFlow {
        try {
            val chaptersRef = database.child("chapters")
            Log.d(TAG, "Attempting to read chapters from Firebase")

            val listener = chaptersRef.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    Log.d(TAG, "Chapters data received successfully")
                    val chapters = snapshot.children.mapNotNull {
                        it.getValue(Chapter::class.java)
                    }
                    Log.d(TAG, "Found ${chapters.size} chapters")
                    trySend(chapters).isSuccess
                }

                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    Log.e(TAG, "Firebase database error reading chapters: ${error.message}", error.toException())
                    // Send empty list on error
                    trySend(emptyList<Chapter>()).isSuccess
                    close(error.toException())
                }
            })

            awaitClose {
                chaptersRef.removeEventListener(listener)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception in getChapters", e)
            trySend(emptyList<Chapter>()).isSuccess
            close(e)
        }
    }

    fun getShloksByChapter(chapter: Int): Flow<List<Shlok>> = callbackFlow {
        try {
            val ref = database.child("chapter_$chapter").child("shlokas")
            Log.d(TAG, "Attempting to read shloks for chapter $chapter from Firebase")

            val listener = ref.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    Log.d(TAG, "Shloks data received successfully for chapter $chapter")
                    val shloks = snapshot.children.mapNotNull {
                        it.getValue(Shlok::class.java)
                    }
                    Log.d(TAG, "Found ${shloks.size} shloks for chapter $chapter")
                    trySend(shloks).isSuccess
                }

                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    Log.e(TAG, "Firebase database error reading shloks for chapter $chapter: ${error.message}", error.toException())
                    // Send empty list on error
                    trySend(emptyList<Shlok>()).isSuccess
                    close(error.toException())
                }
            })

            awaitClose {
                ref.removeEventListener(listener)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception in getShloksByChapter for chapter $chapter", e)
            trySend(emptyList<Shlok>()).isSuccess
            close(e)
        }
    }

    suspend fun getShlokDetail(chapter: Int, number: Int): Shlok? {
        return try {
            val ref = database.child("chapter_$chapter").child("shlokas")
            Log.d(TAG, "Attempting to read shlok detail for chapter $chapter, number $number")
            
            val snapshot = ref.get().await()
            val shlok = snapshot.children.mapNotNull { it.getValue(Shlok::class.java) }
                .find { it.number == number }
            
            if (shlok != null) {
                Log.d(TAG, "Shlok detail found successfully")
            } else {
                Log.w(TAG, "Shlok detail not found for chapter $chapter, number $number")
            }
            
            shlok
        } catch (e: Exception) {
            Log.e(TAG, "Exception in getShlokDetail for chapter $chapter, number $number", e)
            null
        }
    }
}
