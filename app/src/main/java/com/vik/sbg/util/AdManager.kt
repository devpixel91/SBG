package com.vik.sbg.util

import android.app.Activity
import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.*
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking

object AdManager {
    private const val TAG = "AdManager"
    
    // Check if we're in debug mode using ApplicationInfo
    private fun isDebugBuild(context: Context): Boolean {
        return (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }
    
    // Check if user is premium
    private fun isPremiumUser(context: Context): Boolean {
        val sharedPrefs = context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        return sharedPrefs.getBoolean("is_premium_user", false)
    }
    
    // Ad Unit IDs from your AdMob account
    private const val BANNER_AD_UNIT_ID = "ca-app-pub-3043772905857105/3151783031"
    private const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3043772905857105/6394939766"
    private const val REWARDED_AD_UNIT_ID = "ca-app-pub-3043772905857105/6947557819"
    private const val APP_OPEN_AD_UNIT_ID = "ca-app-pub-3043772905857105/1838701361"
    
    // Test Ad Unit IDs for development
    private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    private const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    private const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
    private const val TEST_APP_OPEN_AD_UNIT_ID = "ca-app-pub-3940256099942544/3419835294"
    
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var appOpenAd: AppOpenAd? = null
    
    private var isAdLoaded = false
    private var adLoadTime = 0L
    
    // Use test ads for development, change to false for production
    private const val USE_TEST_ADS = false
    
    fun initializeAds(context: Context) {
        // Skip ad initialization in debug builds or for premium users
        if (isDebugBuild(context) || isPremiumUser(context)) {
            Log.d(TAG, "Ads disabled in debug build or premium user")
            return
        }
        
        MobileAds.initialize(context) { initializationStatus ->
            Log.d(TAG, "AdMob initialization status: $initializationStatus")
        }
        
        // Load initial ads
        loadInterstitialAd(context)
        loadRewardedAd(context)
        loadAppOpenAd(context)
    }
    
    private fun loadInterstitialAd(context: Context) {
        // Skip loading ads in debug builds or for premium users
        if (isDebugBuild(context) || isPremiumUser(context)) return
        
        val adRequest = AdRequest.Builder().build()
        val adUnitId = if (USE_TEST_ADS) TEST_INTERSTITIAL_AD_UNIT_ID else INTERSTITIAL_AD_UNIT_ID
        
        InterstitialAd.load(
            context,
            adUnitId,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.d(TAG, "Interstitial ad loaded successfully")
                    interstitialAd = ad
                    isAdLoaded = true
                    adLoadTime = System.currentTimeMillis()
                    
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            Log.d(TAG, "Interstitial ad was dismissed")
                            interstitialAd = null
                            isAdLoaded = false
                            // Load the next ad
                            loadInterstitialAd(context)
                        }
                        
                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            Log.e(TAG, "Interstitial ad failed to show: ${adError.message}")
                            interstitialAd = null
                        }
                        
                        override fun onAdShowedFullScreenContent() {
                            Log.d(TAG, "Interstitial ad showed full screen content")
                        }
                    }
                }
                
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    Log.e(TAG, "Interstitial ad failed to load: ${loadAdError.message}")
                    interstitialAd = null
                    isAdLoaded = false
                }
            }
        )
    }
    
    private fun loadRewardedAd(context: Context) {
        // Skip loading ads in debug builds or for premium users
        if (isDebugBuild(context) || isPremiumUser(context)) return
        
        val adRequest = AdRequest.Builder().build()
        val adUnitId = if (USE_TEST_ADS) TEST_REWARDED_AD_UNIT_ID else REWARDED_AD_UNIT_ID
        
        RewardedAd.load(
            context,
            adUnitId,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    Log.d(TAG, "Rewarded ad loaded successfully")
                    rewardedAd = ad
                    
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            Log.d(TAG, "Rewarded ad was dismissed")
                            rewardedAd = null
                            // Load the next ad
                            loadRewardedAd(context)
                        }
                        
                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            Log.e(TAG, "Rewarded ad failed to show: ${adError.message}")
                            rewardedAd = null
                        }
                        
                        override fun onAdShowedFullScreenContent() {
                            Log.d(TAG, "Rewarded ad showed full screen content")
                        }
                    }
                }
                
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    Log.e(TAG, "Rewarded ad failed to load: ${loadAdError.message}")
                    rewardedAd = null
                }
            }
        )
    }
    
    private fun loadAppOpenAd(context: Context) {
        // Skip loading ads in debug builds or for premium users
        if (isDebugBuild(context) || isPremiumUser(context)) return
        
        val adRequest = AdRequest.Builder().build()
        val adUnitId = if (USE_TEST_ADS) TEST_APP_OPEN_AD_UNIT_ID else APP_OPEN_AD_UNIT_ID
        
        AppOpenAd.load(
            context,
            adUnitId,
            adRequest,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    Log.d(TAG, "App open ad loaded successfully")
                    appOpenAd = ad
                    adLoadTime = System.currentTimeMillis()
                    
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            Log.d(TAG, "App open ad was dismissed")
                            appOpenAd = null
                            // Load the next ad
                            loadAppOpenAd(context)
                        }
                        
                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            Log.e(TAG, "App open ad failed to show: ${adError.message}")
                            appOpenAd = null
                        }
                        
                        override fun onAdShowedFullScreenContent() {
                            Log.d(TAG, "App open ad showed full screen content")
                        }
                    }
                }
                
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    Log.e(TAG, "App open ad failed to load: ${loadAdError.message}")
                    appOpenAd = null
                }
            }
        )
    }
    
    fun showInterstitialAd(activity: Activity, onAdClosed: () -> Unit = {}) {
        // Skip showing ads in debug builds or for premium users
        if (isDebugBuild(activity) || isPremiumUser(activity)) {
            Log.d(TAG, "Interstitial ad skipped in debug build or premium user")
            onAdClosed()
            return
        }
        
        if (interstitialAd != null && isAdLoaded) {
            interstitialAd?.show(activity)
        } else {
            Log.d(TAG, "Interstitial ad not ready")
            onAdClosed()
        }
    }
    
    fun showRewardedAd(activity: Activity, onRewarded: () -> Unit = {}, onAdClosed: () -> Unit = {}) {
        // Skip showing ads in debug builds or for premium users
        if (isDebugBuild(activity) || isPremiumUser(activity)) {
            Log.d(TAG, "Rewarded ad skipped in debug build or premium user")
            onRewarded()
            onAdClosed()
            return
        }
        
        if (rewardedAd != null) {
            rewardedAd?.show(activity) { rewardItem ->
                Log.d(TAG, "User earned reward: ${rewardItem.amount}")
                onRewarded()
            }
            onAdClosed()
        } else {
            Log.d(TAG, "Rewarded ad not ready")
            onAdClosed()
        }
    }
    
    fun showAppOpenAd(activity: Activity) {
        // Skip showing ads in debug builds or for premium users
        if (isDebugBuild(activity) || isPremiumUser(activity)) {
            Log.d(TAG, "App open ad skipped in debug build or premium user")
            return
        }
        
        if (appOpenAd != null && wasLoadTimeLessThanNHoursAgo(4)) {
            appOpenAd?.show(activity)
            appOpenAd = null
        } else {
            loadAppOpenAd(activity)
        }
    }
    
    private fun wasLoadTimeLessThanNHoursAgo(numHours: Long): Boolean {
        val dateDifference = System.currentTimeMillis() - adLoadTime
        val numMilliSecondsPerHour: Long = 3600000
        return dateDifference < numMilliSecondsPerHour * numHours
    }
    
    fun getBannerAdUnitId(context: Context): String {
        // Return empty string in debug builds or for premium users to prevent banner ads
        if (isDebugBuild(context) || isPremiumUser(context)) return ""
        return if (USE_TEST_ADS) TEST_BANNER_AD_UNIT_ID else BANNER_AD_UNIT_ID
    }
}

@Composable
fun BannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String = ""
) {
    val context = LocalContext.current
    
    // Don't show banner ads in debug builds
    if ((context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
        return
    }
    
    val finalAdUnitId = if (adUnitId.isEmpty()) {
        AdManager.getBannerAdUnitId(context)
    } else {
        adUnitId
    }
    
    // Don't show if no ad unit ID
    if (finalAdUnitId.isEmpty()) return
    
    AndroidView(
        modifier = modifier,
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                this.adUnitId = finalAdUnitId
                loadAd(AdRequest.Builder().build())
            }
        },
        update = { adView ->
            adView.loadAd(AdRequest.Builder().build())
        }
    )
}

@Composable
fun AdaptiveBannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String = ""
) {
    val context = LocalContext.current
    
    // Don't show banner ads in debug builds
    if ((context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
        return
    }
    
    val finalAdUnitId = if (adUnitId.isEmpty()) {
        AdManager.getBannerAdUnitId(context)
    } else {
        adUnitId
    }
    
    // Don't show if no ad unit ID
    if (finalAdUnitId.isEmpty()) return
    
    AndroidView(
        modifier = modifier,
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, 320))
                this.adUnitId = finalAdUnitId
                loadAd(AdRequest.Builder().build())
            }
        },
        update = { adView ->
            adView.loadAd(AdRequest.Builder().build())
        }
    )
} 