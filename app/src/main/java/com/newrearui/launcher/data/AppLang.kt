package com.newrearui.launcher.data

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.mutableStateOf
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File

/**
 * German/English UI language state for Backdisplay (default: German).
 *
 * Translations are maintained in external JSON files inside `app/src/main/assets/lang/`:
 * - `de.json` (German translations / overrides)
 * - `en.json` (English texts / overrides)
 *
 * Persisted in both SharedPreferences and a small file (`ui_lang.txt`) + broadcast
 * [ACTION_LANG_CHANGED] so the isolated `:rear` process and foreground service always
 * stay in sync live when switching languages without restarting the app.
 */
object AppLang {
    private const val PREFS = "backdisplay_prefs"
    private const val KEY_LANG = "ui_lang"
    private const val KEY_CHOSEN = "ui_lang_chosen"
    private const val FILE_NAME = "ui_lang.txt"

    const val ACTION_LANG_CHANGED = "de.micv.backdisplay.LANG_CHANGED"
    const val EXTRA_LANG = "lang"

    const val DE = "de"
    const val EN = "en"

    val current = mutableStateOf(DE)

    @Volatile private var loaded = false
    @Volatile private var deMap: Map<String, String> = emptyMap()
    @Volatile private var enMap: Map<String, String> = emptyMap()

    private fun langFile(context: Context): File = File(context.applicationContext.filesDir, FILE_NAME)

    fun init(context: Context) {
        loadDictionaries(context)
        val fromFile = runCatching {
            val f = langFile(context)
            if (f.isFile) f.readText(Charsets.UTF_8).trim().lowercase() else null
        }.getOrNull()
        val saved = fromFile?.takeIf { it == DE || it == EN }
            ?: context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_LANG, DE)
                ?.lowercase()
        current.value = if (saved == EN) EN else DE
    }

    /** Re-reads the persisted cross-process language file (e.g. inside `:rear`). */
    fun reload(context: Context, explicitLang: String? = null) {
        loadDictionaries(context)
        val explicit = explicitLang?.trim()?.lowercase()
        if (explicit == DE || explicit == EN) {
            current.value = explicit
            return
        }
        val fromFile = runCatching {
            val f = langFile(context)
            if (f.isFile) f.readText(Charsets.UTF_8).trim().lowercase() else null
        }.getOrNull()
        if (fromFile == DE || fromFile == EN) {
            current.value = fromFile
        }
    }

    private fun loadDictionaries(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            deMap = readAssetJson(context, "lang/de.json")
            enMap = readAssetJson(context, "lang/en.json")
            loaded = true
        }
    }

    private fun readAssetJson(context: Context, assetPath: String): Map<String, String> =
        runCatching {
            val raw = context.applicationContext.assets.open(assetPath)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val obj = Json.parseToJsonElement(raw).jsonObject
            buildMap(obj.size) {
                for ((k, v) in obj) {
                    runCatching { put(k, v.jsonPrimitive.content) }
                }
            }
        }.getOrDefault(emptyMap())

    /** True on a fresh install until the user explicitly confirms a language once. */
    fun needsLanguageChoice(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return !prefs.getBoolean(KEY_CHOSEN, false) && !prefs.contains(KEY_LANG)
    }

    fun isGerman(): Boolean = current.value != EN

    fun set(context: Context, lang: String) {
        loadDictionaries(context)
        val clean = if (lang.lowercase() == EN) EN else DE
        current.value = clean
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANG, clean)
            .putBoolean(KEY_CHOSEN, true)
            .apply()
        runCatching { langFile(context).writeText(clean, Charsets.UTF_8) }
        runCatching {
            context.applicationContext.sendBroadcast(
                Intent(ACTION_LANG_CHANGED)
                    .setPackage(context.packageName)
                    .putExtra(EXTRA_LANG, clean),
            )
        }
    }

    /**
     * Translates an English source string using `assets/lang/de.json` (or `en.json` overrides).
     * Reading [current] ensures Compose recomposes automatically when switching languages live.
     */
    fun tr(en: String): String {
        val lang = current.value
        return if (lang != EN) {
            deMap[en] ?: en
        } else {
            enMap[en] ?: en
        }
    }

    /**
     * Inline bilingual helper that ALSO respects overrides from `assets/lang/de.json` & `en.json`.
     */
    fun t(de: String, en: String): String {
        val lang = current.value
        return if (lang != EN) {
            deMap[en] ?: de
        } else {
            enMap[en] ?: en
        }
    }
}
