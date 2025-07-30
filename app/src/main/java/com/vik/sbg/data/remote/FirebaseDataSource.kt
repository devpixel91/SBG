package com.vik.sbg.data.remote


import com.google.firebase.database.FirebaseDatabase
import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.domain.model.Shlok
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseDataSource {

    private val database = FirebaseDatabase.getInstance().reference

    fun getChapters(): Flow<List<Chapter>> = callbackFlow {
        val chaptersRef = database.child("chapters")

        val listener = chaptersRef.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val chapters = snapshot.children.mapNotNull {
                    it.getValue(Chapter::class.java)
                }
                trySend(chapters).isSuccess
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                close(error.toException())
            }
        })

        awaitClose {
            chaptersRef.removeEventListener(listener)
        }
    }

    fun getShloksByChapter(chapter: Int): Flow<List<Shlok>> = callbackFlow {
        val ref = database.child("chapter_$chapter").child("shlokas")

        val listener = ref.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val shloks = snapshot.children.mapNotNull {
                    it.getValue(Shlok::class.java)
                }
                trySend(shloks).isSuccess
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                close(error.toException())
            }
        })

        awaitClose {
            ref.removeEventListener(listener)
        }
    }

    suspend fun getShlokDetail(chapter: Int, number: Int): Shlok? {
        val ref = database.child("chapter_$chapter").child("shlokas")
        val snapshot = ref.get().await()
        return snapshot.children.mapNotNull { it.getValue(Shlok::class.java) }
            .find { it.number == number }
    }
}
