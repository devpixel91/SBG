package com.vik.sbg

import android.app.Application
import com.vik.sbg.util.AdManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SBGApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize AdMob
        AdManager.initializeAds(this)
    }
}