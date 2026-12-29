package com.newrearui.launcher.data

import android.content.Context
import androidx.compose.runtime.mutableStateOf

/**
 * Simple German/English UI language state for Backdisplay (default: German).
 * Switchable live in Settings without restarting the app.
 */
object AppLang {
    private const val PREFS = "backdisplay_prefs"
    private const val KEY_LANG = "ui_lang"

    const val DE = "de"
    const val EN = "en"

    val current = mutableStateOf(DE)

    fun init(context: Context) {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LANG, DE)
            ?.lowercase()
        current.value = if (saved == EN) EN else DE
    }

    fun isGerman(): Boolean = current.value != EN

    fun set(context: Context, lang: String) {
        val clean = if (lang.lowercase() == EN) EN else DE
        current.value = clean
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANG, clean)
            .apply()
    }

    fun t(de: String, en: String): String = if (isGerman()) de else en
}
