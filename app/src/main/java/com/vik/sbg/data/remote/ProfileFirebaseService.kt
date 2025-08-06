package com.vik.sbg.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.vik.sbg.presentation.profile.ProfileData
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.text.SimpleDateFormat
import java.util.*

class ProfileFirebaseService {
    
    private val database = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()
    
    fun getProfileData(): Flow<ProfileData> = callbackFlow {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val userRef = database.child("users").child(currentUser.uid)
            
            val listener = userRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val profileData = snapshot.getValue(ProfileData::class.java)
                    if (profileData != null) {
                        trySend(profileData).isSuccess
                    } else {
                        // Create default profile data for new user
                        val defaultData = createDefaultProfileData()
                        userRef.setValue(defaultData)
                        trySend(defaultData).isSuccess
                    }
                }
                
                override fun onCancelled(error: DatabaseError) {
                    close(error.toException())
                }
            })
            
            awaitClose {
                userRef.removeEventListener(listener)
            }
        } else {
            // Return default profile data instead of throwing exception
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
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val userRef = database.child("users").child(currentUser.uid)
            
            userRef.child("readingStreak").get().addOnSuccessListener { snapshot ->
                val currentStreak = snapshot.getValue(Int::class.java) ?: 0
                if (streak > currentStreak) {
                    userRef.child("readingStreak").setValue(streak)
                }
            }
        }
    }
    
    suspend fun updateShloksRead(count: Int) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            database.child("users").child(currentUser.uid).child("shloksRead").setValue(count)
        }
    }
    
    suspend fun updateLastLogin() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val currentDate = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date())
            database.child("users").child(currentUser.uid).child("lastLogin").setValue(currentDate)
        }
    }
    
    suspend fun addToFavorites(chapter: Int, shlok: Int) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val favorite = "$chapter:$shlok"
            val userRef = database.child("users").child(currentUser.uid)
            
            userRef.child("favoriteShloks").get().addOnSuccessListener { snapshot ->
                val currentFavorites = snapshot.getValue(List::class.java)?.map { it.toString() }?.toMutableList() ?: mutableListOf()
                if (!currentFavorites.contains(favorite)) {
                    currentFavorites.add(favorite)
                    userRef.child("favoriteShloks").setValue(currentFavorites)
                }
            }
        }
    }
    
    suspend fun removeFromFavorites(chapter: Int, shlok: Int) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val favorite = "$chapter:$shlok"
            val userRef = database.child("users").child(currentUser.uid)
            
            userRef.child("favoriteShloks").get().addOnSuccessListener { snapshot ->
                val currentFavorites = snapshot.getValue(List::class.java)?.map { it.toString() }?.toMutableList() ?: mutableListOf()
                currentFavorites.remove(favorite)
                userRef.child("favoriteShloks").setValue(currentFavorites)
            }
        }
    }
    
    suspend fun markChapterCompleted(chapter: Int) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val userRef = database.child("users").child(currentUser.uid)
            
            userRef.child("completedChapters").get().addOnSuccessListener { snapshot ->
                val currentCompleted = snapshot.getValue(List::class.java)?.map { it.toString().toInt() }?.toMutableList() ?: mutableListOf()
                if (!currentCompleted.contains(chapter)) {
                    currentCompleted.add(chapter)
                    userRef.child("completedChapters").setValue(currentCompleted)
                }
            }
        }
    }
    
    suspend fun updateReadingTime(minutes: Int) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val userRef = database.child("users").child(currentUser.uid)
            
            userRef.child("totalReadingTime").get().addOnSuccessListener { snapshot ->
                val currentTime = snapshot.getValue(Int::class.java) ?: 0
                val newTime = currentTime + minutes
                userRef.child("totalReadingTime").setValue(newTime)
            }
        }
    }
    
    suspend fun incrementShloksRead() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val userRef = database.child("users").child(currentUser.uid)
            
            userRef.child("shloksRead").get().addOnSuccessListener { snapshot ->
                val currentCount = snapshot.getValue(Int::class.java) ?: 0
                val newCount = currentCount + 1
                userRef.child("shloksRead").setValue(newCount)
            }
        }
    }
} 