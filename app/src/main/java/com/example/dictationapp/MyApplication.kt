package com.example.dictationapp

import android.app.Application
import com.example.dictationapp.ads.AdManager

/**
 * Custom Application class for the Dictation App.
 * This is the entry point of the app, used for initializing app-level components
 * like the AdMob SDK.
 */
class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize the AdManager, which in turn initializes the Mobile Ads SDK.
        // This is the best place to do this to ensure it's done only once.
        AdManager.initialize(this)
    }
}
