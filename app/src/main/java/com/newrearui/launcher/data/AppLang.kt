package com.newrearui.launcher.data

import android.content.Context
import androidx.compose.runtime.mutableStateOf

/**
 * German/English UI language state for Backdisplay (default: German).
 * Switchable live in Settings without restarting the app, and prompted once on first launch.
 */
object AppLang {
    private const val PREFS = "backdisplay_prefs"
    private const val KEY_LANG = "ui_lang"
    private const val KEY_CHOSEN = "ui_lang_chosen"

    const val DE = "de"
    const val EN = "en"

    val current = mutableStateOf(DE)

    fun init(context: Context) {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LANG, DE)
            ?.lowercase()
        current.value = if (saved == EN) EN else DE
    }

    /** True on a fresh install until the user explicitly confirms a language once. */
    fun needsLanguageChoice(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return !prefs.getBoolean(KEY_CHOSEN, false) && !prefs.contains(KEY_LANG)
    }

    fun isGerman(): Boolean = current.value != EN

    fun set(context: Context, lang: String) {
        val clean = if (lang.lowercase() == EN) EN else DE
        current.value = clean
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANG, clean)
            .putBoolean(KEY_CHOSEN, true)
            .apply()
    }

    fun t(de: String, en: String): String = if (isGerman()) de else en
}
