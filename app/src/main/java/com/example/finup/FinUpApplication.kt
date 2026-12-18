package com.example.finup

import android.app.Application
import com.example.finup.util.NotificationPermissionHelper
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class FinUpApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationPermissionHelper.requestListenerRebind(this)
    }
}
