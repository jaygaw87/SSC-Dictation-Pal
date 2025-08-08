package com.example.dictationapp.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

/**
 * A manager object to handle all Google AdMob related logic.
 * This includes initialization, loading, and showing different types of ads.
 * Using sample ad unit IDs for testing.
 */
object AdManager {

    private const val TAG = "AdManager"

    // Sample Ad Unit IDs from Google
    private const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    private const val REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    private var mInterstitialAd: InterstitialAd? = null
    private var mRewardedAd: RewardedAd? = null

    /**
     * Initializes the Mobile Ads SDK. This should be called once, ideally in the
     * Application's onCreate method.
     */
    fun initialize(context: Context) {
        MobileAds.initialize(context) {}
    }

    /**
     * Loads an interstitial ad so it's ready to be shown.
     */
    fun loadInterstitialAd(context: Context) {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(context, INTERSTITIAL_AD_UNIT_ID, adRequest, object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(interstitialAd: InterstitialAd) {
                mInterstitialAd = interstitialAd
                Log.d(TAG, "Interstitial ad loaded.")
            }

            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                mInterstitialAd = null
                Log.e(TAG, "Interstitial ad failed to load: ${loadAdError.message}")
            }
        })
    }

    /**
     * Shows the loaded interstitial ad.
     * @param activity The activity to show the ad in.
     * @param onAdDismissed A callback function to be invoked when the ad is dismissed.
     */
    fun showInterstitialAd(activity: Activity, onAdDismissed: () -> Unit) {
        if (mInterstitialAd != null) {
            mInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    mInterstitialAd = null
                    loadInterstitialAd(activity) // Pre-load the next one
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    mInterstitialAd = null
                    Log.e(TAG, "Interstitial ad failed to show: ${adError.message}")
                    onAdDismissed() // Ensure app flow continues
                }
            }
            mInterstitialAd?.show(activity)
        } else {
            Log.d(TAG, "Interstitial ad was not ready to be shown.")
            onAdDismissed() // Ad not ready, continue app flow
        }
    }

    /**
     * Loads a rewarded ad.
     */
    fun loadRewardedAd(context: Context) {
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(context, REWARDED_AD_UNIT_ID, adRequest, object : RewardedAdLoadCallback() {
            override fun onAdLoaded(rewardedAd: RewardedAd) {
                mRewardedAd = rewardedAd
                Log.d(TAG, "Rewarded ad loaded.")
            }

            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                mRewardedAd = null
                Log.e(TAG, "Rewarded ad failed to load: ${loadAdError.message}")
            }
        })
    }

    /**
     * Shows the loaded rewarded ad.
     * @param activity The activity to show the ad in.
     * @param onRewardEarned A callback function to be invoked when the user earns a reward.
     */
    fun showRewardedAd(activity: Activity, onRewardEarned: () -> Unit) {
        if (mRewardedAd != null) {
            mRewardedAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    mRewardedAd = null
                    loadRewardedAd(activity) // Pre-load the next one
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    mRewardedAd = null
                    Log.e(TAG, "Rewarded ad failed to show: ${adError.message}")
                }
            }
            mRewardedAd?.show(activity) { rewardItem ->
                Log.d(TAG, "User earned the reward: ${rewardItem.amount} ${rewardItem.type}")
                onRewardEarned()
            }
        } else {
            Log.d(TAG, "Rewarded ad was not ready to be shown.")
            // You might want to show a Toast message to the user that the hint is not available yet.
        }
    }
}
