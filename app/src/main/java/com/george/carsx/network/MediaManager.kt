package com.george.carsx.network

import android.app.Application
import com.cloudinary.android.MediaManager

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // Define your configuration map
        val config = mapOf(
            "cloud_name" to "dwuda6wfw",
            "api_key" to "627618495123883",
            "api_secret" to "kgxW5DQQmVpRffBPrEwtpMHur14"
        )

        // Initialize MediaManager
        MediaManager.init(this, config)
    }
}
