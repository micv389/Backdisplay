package com.newrearui.launcher

import android.app.Application
import android.os.Build
import android.webkit.WebView
import com.newrearui.launcher.data.AppLang

/**
 * Initializes process-wide state before any Activity or Service starts:
 * 1. Gives secondary processes (specifically `:rear` hosting RearActivity) their own
 *    isolated Chromium WebView data directory so front preview and rear WebView never
 *    clash on `AwDataDirLock`.
 * 2. Initializes [AppLang] so both the main process and `:rear` share the user's
 *    selected language and JSON translation dictionaries from startup.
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
        AppLang.init(this)
    }
}
