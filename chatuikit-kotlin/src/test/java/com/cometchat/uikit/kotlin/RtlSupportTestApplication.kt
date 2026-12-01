package com.cometchat.uikit.kotlin

import android.app.Application
import android.content.pm.ApplicationInfo

/**
 * Test application that declares RTL support, as an integrating app does with
 * `android:supportsRtl="true"`. The library manifest no longer adds it (ENG-41326),
 * and without it Android resolves every view to left-to-right.
 */
class RtlSupportTestApplication : Application() {
    override fun onCreate() {
        applicationInfo.flags = applicationInfo.flags or ApplicationInfo.FLAG_SUPPORTS_RTL
        super.onCreate()
    }
}
