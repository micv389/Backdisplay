package com.newrearui.launcher

import android.app.Application
import android.os.Build
import android.webkit.WebView

/**
 * Ensures secondary processes (specifically `:rear` hosting RearActivity) get their own
 * isolated Chromium WebView data directory before any WebView is instantiated.
 * Without this, Android 9+ throws `AwDataDirLock` RuntimeException whenever both the
 * front live preview and RearActivity show a Web/HTML scene simultaneously.
 */
class BackdisplayApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val processName = getProcessName().orEmpty()
            val colonIdx = processName.indexOf(':')
            if (colonIdx >= 0 && colonIdx + 1 < processName.length) {
                val suffix = processName.substring(colonIdx + 1)
                    .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                    .ifEmpty { "secondary" }
                runCatching { WebView.setDataDirectorySuffix(suffix) }
            }
        }
    }
}
