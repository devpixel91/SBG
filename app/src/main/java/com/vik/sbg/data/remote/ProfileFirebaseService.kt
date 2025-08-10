package com.vik.sbg.data.remote

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.vik.sbg.presentation.profile.ProfileData
import com.vik.sbg.util.AuthManager
import com.google.firebase.auth.FirebaseAuth
import android.util.Log
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.text.SimpleDateFormat
import java.util.*

class ProfileFirebaseService(
    private val authManager: AuthManager
) {
    
    private val database = FirebaseDatabase.getInstance().reference
    private val TAG = "ProfileFirebaseService"
    
    private fun getUserKey(): String? {
        // Prefer Firebase UID for DB permissions; fallback to Google account id/email if Firebase not available
        val firebaseUid = FirebaseAuth.getInstance().currentUser?.uid
        if (!firebaseUid.isNullOrEmpty()) {
            Log.d(TAG, "Using Firebase UID: $firebaseUid")
            return firebaseUid
        }
        val user = authManager.currentUser.value
        val fallbackKey = user?.id ?: user?.email
        Log.d(TAG, "Using fallback key: $fallbackKey")
        return fallbackKey
    }
    
    fun getProfileData(): Flow<ProfileData> = callbackFlow {
        val userKey = getUserKey()
        if (userKey != null) {
            try {
                val userRef = database.child("users").child(userKey)
                Log.d(TAG, "Attempting to read from Firebase path: users/$userKey")
                
                val listener = userRef.addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        Log.d(TAG, "Firebase data received successfully")
                        val profileData = snapshot.getValue(ProfileData::class.java)
                        if (profileData != null) {
                            trySend(profileData).isSuccess
                        } else {
                            Log.d(TAG, "No profile data found, creating default")
                            val defaultData = createDefaultProfileData()
                            userRef.setValue(defaultData)
                                .addOnSuccessListener {
                                    Log.d(TAG, "Default profile data created successfully")
                                    trySend(defaultData).isSuccess
                                }
                                .addOnFailureListener { exception ->
                                    Log.e(TAG, "Failed to create default profile data", exception)
                                    // Send default data anyway, even if we can't save it
                                    trySend(defaultData).isSuccess
                                }
                        }
                    }
                    
                    override fun onCancelled(error: DatabaseError) {
                        Log.e(TAG, "Firebase database error: ${error.message}", error.toException())
                        // Send default data on error
                        val defaultData = createDefaultProfileData()
                        trySend(defaultData).isSuccess
                        close(error.toException())
                    }
                })
                
                awaitClose { userRef.removeEventListener(listener) }
            } catch (e: Exception) {
                Log.e(TAG, "Exception in getProfileData", e)
                val defaultData = createDefaultProfileData()
                trySend(defaultData).isSuccess
                close(e)
            }
        } else {
            Log.w(TAG, "No user key available, sending default data")
            // No user; send default and close
            trySend(createDefaultProfileData()).isSuccess
            close()
        }
    }
    
    private fun createDefaultProfileData(): ProfileData {
        val currentDate = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
        return ProfileData(
            readingStreak = 0,
            shloksRead = 0,
            memberSince = currentDate,
            lastLogin = currentDate,
            totalReadingTime = 0,
            favoriteShloks = emptyList(),
            completedChapters = emptyList()
        )
    }
    
    suspend fun updateReadingStreak(streak: Int) {
        val userKey = getUserKey() ?: return
        try {
            val userRef = database.child("users").child(userKey)
            userRef.child("readingStreak").get().addOnSuccessListener { snapshot ->
                val currentStreak = snapshot.getValue(Int::class.java) ?: 0
                if (streak > currentStreak) {
                    userRef.child("readingStreak").setValue(streak)
                        .addOnSuccessListener {
                            Log.d(TAG, "Reading streak updated successfully: $streak")
                        }
                        .addOnFailureListener { exception ->
                            Log.e(TAG, "Failed to update reading streak", exception)
                        }
                }
            }.addOnFailureListener { exception ->
                Log.e(TAG, "Failed to read current reading streak", exception)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception updating reading streak", e)
        }
    }
    
    suspend fun updateShloksRead(count: Int) {
        val userKey = getUserKey() ?: return
        try {
            database.child("users").child(userKey).child("shloksRead").setValue(count)
                .addOnSuccessListener {
                    Log.d(TAG, "Shloks read updated successfully: $count")
                }
                .addOnFailureListener { exception ->
                    Log.e(TAG, "Failed to update shloks read", exception)
                }
        } catch (e: Exception) {
            Log.e(TAG, "Exception updating shloks read", e)
        }
    }
    
    suspend fun updateLastLogin() {
        val userKey = getUserKey() ?: return
        try {
            val currentDate = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date())
            database.child("users").child(userKey).child("lastLogin").setValue(currentDate)
                .addOnSuccessListener {
                    Log.d(TAG, "Last login updated successfully")
                }
                .addOnFailureListener { exception ->
                    Log.e(TAG, "Failed to update last login", exception)
                }
        } catch (e: Exception) {
            Log.e(TAG, "Exception updating last login", e)
        }
    }
    
    suspend fun addToFavorites(chapter: Int, shlok: Int) {
        val userKey = getUserKey() ?: return
        try {
            val favorite = "$chapter:$shlok"
            val userRef = database.child("users").child(userKey)
            userRef.child("favoriteShloks").get().addOnSuccessListener { snapshot ->
                val current = snapshot.getValue(List::class.java)?.map { it.toString() }?.toMutableList() ?: mutableListOf()
                if (!current.contains(favorite)) {
                    current.add(favorite)
                    userRef.child("favoriteShloks").setValue(current)
                        .addOnSuccessListener {
                            Log.d(TAG, "Added to favorites successfully: $favorite")
                        }
                        .addOnFailureListener { exception ->
                            Log.e(TAG, "Failed to add to favorites", exception)
                        }
                }
            }.addOnFailureListener { exception ->
                Log.e(TAG, "Failed to read current favorites", exception)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception adding to favorites", e)
        }
    }
    
    suspend fun removeFromFavorites(chapter: Int, shlok: Int) {
        val userKey = getUserKey() ?: return
        try {
            val favorite = "$chapter:$shlok"
            val userRef = database.child("users").child(userKey)
            userRef.child("favoriteShloks").get().addOnSuccessListener { snapshot ->
                val current = snapshot.getValue(List::class.java)?.map { it.toString() }?.toMutableList() ?: mutableListOf()
                current.remove(favorite)
                userRef.child("favoriteShloks").setValue(current)
                    .addOnSuccessListener {
                        Log.d(TAG, "Removed from favorites successfully: $favorite")
                    }
                    .addOnFailureListener { exception ->
                        Log.e(TAG, "Failed to remove from favorites", exception)
                    }
            }.addOnFailureListener { exception ->
                Log.e(TAG, "Failed to read current favorites", exception)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception removing from favorites", e)
        }
    }
    
    suspend fun markChapterCompleted(chapter: Int) {
        val userKey = getUserKey() ?: return
        try {
            val userRef = database.child("users").child(userKey)
            userRef.child("completedChapters").get().addOnSuccessListener { snapshot ->
                val current = snapshot.getValue(List::class.java)?.map { it.toString().toInt() }?.toMutableList() ?: mutableListOf()
                if (!current.contains(chapter)) {
                    current.add(chapter)
                    userRef.child("completedChapters").setValue(current)
                        .addOnSuccessListener {
                            Log.d(TAG, "Chapter marked as completed: $chapter")
                        }
                        .addOnFailureListener { exception ->
                            Log.e(TAG, "Failed to mark chapter as completed", exception)
                        }
                }
            }.addOnFailureListener { exception ->
                Log.e(TAG, "Failed to read completed chapters", exception)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception marking chapter as completed", e)
        }
    }
    
    suspend fun updateReadingTime(minutes: Int) {
        val userKey = getUserKey() ?: return
        try {
            val userRef = database.child("users").child(userKey)
            userRef.child("totalReadingTime").get().addOnSuccessListener { snapshot ->
                val current = snapshot.getValue(Int::class.java) ?: 0
                userRef.child("totalReadingTime").setValue(current + minutes)
                    .addOnSuccessListener {
                        Log.d(TAG, "Reading time updated successfully: +$minutes minutes")
                    }
                    .addOnFailureListener { exception ->
                        Log.e(TAG, "Failed to update reading time", exception)
                    }
            }.addOnFailureListener { exception ->
                Log.e(TAG, "Failed to read current reading time", exception)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception updating reading time", e)
        }
    }
    
    suspend fun incrementShloksRead() {
        val userKey = getUserKey() ?: return
        try {
            val userRef = database.child("users").child(userKey)
            userRef.child("shloksRead").get().addOnSuccessListener { snapshot ->
                val current = snapshot.getValue(Int::class.java) ?: 0
                userRef.child("shloksRead").setValue(current + 1)
                    .addOnSuccessListener {
                        Log.d(TAG, "Shloks read incremented successfully: ${current + 1}")
                    }
                    .addOnFailureListener { exception ->
                        Log.e(TAG, "Failed to increment shloks read", exception)
                    }
            }.addOnFailureListener { exception ->
                Log.e(TAG, "Failed to read current shloks read count", exception)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception incrementing shloks read", e)
        }
    }
} 