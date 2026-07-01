package com.company.enterprise

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Enterprise Application - Hilt-based DI entry point
 */
@HiltAndroidApp
class EnterpriseApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Application initialization
    }
}
