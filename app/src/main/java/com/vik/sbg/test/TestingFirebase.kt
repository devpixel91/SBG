package com.vik.sbg.test

import android.util.Log
import com.google.firebase.database.FirebaseDatabase

object TestingFirebase {

    private const val TAG = "TestingFirebase"

    fun writeOnFirebase() {
        val database = FirebaseDatabase.getInstance()
        val myRef = database.getReference("message")
        myRef.setValue("Hello, World!").addOnSuccessListener {
            Log.d(TAG, "writeOnFirebase: Success")
        }.addOnFailureListener {
            Log.d(TAG, "writeOnFirebase: Failure $it")
        }
    }

    fun readFromFirebase() {
        val database = FirebaseDatabase.getInstance()
        val myRef = database.getReference("message")
        myRef.get().addOnSuccessListener {
            Log.i(TAG, "Value is: ${it.value}")
        }.addOnFailureListener {
            Log.e(TAG, "Error getting data", it)
        }
    }

}