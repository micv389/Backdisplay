package com.newrearui.launcher.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.newrearui.launcher.BuildConfig
import com.newrearui.launcher.R
import com.newrearui.launcher.ui.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.URI
import java.net.URISyntaxException
import java.util.concurrent.TimeUnit

/** Checks the public GitHub releases for this repository; installation stays user-controlled. */
object UpdateCheck {
    data class Release(val tag: String, val name: String, val notes: String, val url: String)

    data class State(
        val checking: Boolean = false,
        val checked: Boolean = false,
        val release: Release? = null,
        val dismissedTag: String? = null,
        val error: String? = null,
    ) {
        val hasNewer: Boolean
            get() = release != null && newer(release.tag, BuildConfig.VERSION_NAME)

        val isDismissed: Boolean
            get() = release != null && dismissedTag == release.tag
    }

    private const val REPOSITORY = "micv389/Backdisplay"
    private const val RELEASES_URL = "https://api.github.com/repos/$REPOSITORY/releases/latest"
    private const val PREFS = "release_updates"
    private const val CHECKED_AT = "checked_at"
    private const val RELEASE_TAG = "release_tag"
    private const val RELEASE_NAME = "release_name"
    private const val RELEASE_NOTES = "release_notes"
    private const val RELEASE_URL = "release_url"
    private const val DISMISSED_TAG = "dismissed_tag"
    private const val NOTIFIED_TAG = "notified_tag"
    private const val CHECK_INTERVAL_MS = 24 * 60 * 60 * 1000L

    private const val CHANNEL_ID = "backdisplay_updates"
    private const val NOTIFICATION_ID = 4201

    private val http = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    fun version(@Suppress("UNUSED_PARAMETER") context: Context): String = BuildConfig.VERSION_NAME

    /** Uses a daily cache for automatic checks; a manual check can bypass it with [checkNow]. */
    suspend fun maybe(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val checkedAt = prefs.getLong(CHECKED_AT, 0L)
        val elapsed = System.currentTimeMillis() - checkedAt
        if (elapsed < 0L || elapsed >= CHECK_INTERVAL_MS) {
            save(context, fetch())
        }
        val avail = available(context)
        if (avail != null) {
            notifyIfNew(context, avail)
            return true
        }
        return false
    }

    suspend fun checkNow(context: Context): Release? {
        val fetched = fetch()
        save(context, fetched)
        val avail = available(context)
        if (avail != null) {
            notifyIfNew(context, avail)
        }
        return avail
    }

    fun available(context: Context): Release? = cachedRelease(context)
        ?.takeIf { newer(it.tag, version(context)) }

    fun dismiss(context: Context, tag: String) {
        val clean = tag.trim()
        if (clean.isEmpty()) return
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(DISMISSED_TAG, clean)
            .apply()
        runCatching { NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID) }
    }

    fun clearDismissed(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(DISMISSED_TAG)
            .apply()
    }

    fun state(context: Context): State {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return State(
            checked = prefs.getLong(CHECKED_AT, 0L) != 0L,
            release = cachedRelease(context),
            dismissedTag = prefs.getString(DISMISSED_TAG, null),
        )
    }

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (nm.getNotificationChannel(CHANNEL_ID) != null) return
        val ch = NotificationChannel(
            CHANNEL_ID,
            "App-Updates",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Benachrichtigungen über neue Backdisplay-Versionen auf GitHub"
        }
        nm.createNotificationChannel(ch)
    }

    fun notifyIfNew(context: Context, release: Release, force: Boolean = false) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val dismissed = prefs.getString(DISMISSED_TAG, null)
        if (!force && dismissed == release.tag) return
        val notified = prefs.getString(NOTIFIED_TAG, null)
        if (!force && notified == release.tag) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureNotificationChannel(context)
        val tagLabel = displayTag(release.tag)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val title = "Backdisplay $tagLabel verfügbar"
        val text = "Aktuell: ${version(context)} · Tippen zum Öffnen"
        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$text – ${plain(release.notes).take(160)}"))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notif)
            prefs.edit().putString(NOTIFIED_TAG, release.tag).apply()
        }
    }

    suspend fun fetch(): Release = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(RELEASES_URL)
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .header("User-Agent", "Backdisplay/${BuildConfig.VERSION_NAME}")
            .build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("GitHub update check failed (HTTP ${response.code})")
            }
            val body = response.body?.string()
                ?: throw IOException("GitHub returned an empty release response")
            parseRelease(body)
        }
    }

    internal fun parseRelease(body: String): Release {
        val root = try {
            Json.parseToJsonElement(body).jsonObject
        } catch (e: SerializationException) {
            throw IOException("GitHub returned an invalid release response", e)
        } catch (e: IllegalArgumentException) {
            throw IOException("GitHub returned an invalid release response", e)
        }
        fun optional(name: String): String? = (root[name] as? JsonPrimitive)?.contentOrNull
        fun required(name: String): String = optional(name)
            ?.takeIf(String::isNotBlank)
            ?: throw IOException("GitHub release response is missing $name")

        val tag = required("tag_name")
        val url = required("html_url")
        val uri = try {
            URI(url)
        } catch (e: URISyntaxException) {
            throw IOException("GitHub returned an invalid release link", e)
        }
        if (uri.scheme != "https" || uri.host != "github.com" ||
            !uri.path.orEmpty().startsWith("/$REPOSITORY/releases/")
        ) {
            throw IOException("GitHub returned an untrusted release link")
        }
        val name = optional("name")?.takeIf(String::isNotBlank) ?: tag
        val notes = optional("body").orEmpty()
        return Release(tag = tag, name = name, notes = notes, url = url)
    }

    private fun save(context: Context, release: Release) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putLong(CHECKED_AT, System.currentTimeMillis())
            .putString(RELEASE_TAG, release.tag)
            .putString(RELEASE_NAME, release.name)
            .putString(RELEASE_NOTES, release.notes)
            .putString(RELEASE_URL, release.url)
            .apply()
    }

    private fun cachedRelease(context: Context): Release? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val tag = prefs.getString(RELEASE_TAG, null)?.takeIf(String::isNotBlank) ?: return null
        val url = prefs.getString(RELEASE_URL, null)?.takeIf(String::isNotBlank) ?: return null
        val name = prefs.getString(RELEASE_NAME, null)?.takeIf(String::isNotBlank) ?: tag
        val notes = prefs.getString(RELEASE_NOTES, null).orEmpty()
        return Release(tag = tag, name = name, notes = notes, url = url)
    }

    fun displayTag(tag: String): String {
        val clean = cleanTag(tag)
        return if (clean.isEmpty()) tag.trim() else "v$clean"
    }

    private fun cleanTag(tag: String): String = tag.trim()
        .removePrefix("v")
        .removePrefix("V")
        .substringBefore("-")
        .substringBefore("+")

    internal fun newer(remoteTag: String, localVersion: String): Boolean {
        val remote = cleanTag(remoteTag)
        val local = cleanTag(localVersion)
        if (remote.isEmpty() || local.isEmpty()) return false

        fun parseDots(value: String): List<Int>? {
            val parts = value.split(".")
            if (parts.isEmpty() || parts.any { it.isEmpty() || !it.all(Char::isDigit) }) return null
            return parts.map { it.toInt() }
        }

        val remoteNumbers = parseDots(remote)
        val localNumbers = parseDots(local)
        if (remoteNumbers != null && localNumbers != null) {
            val max = maxOf(remoteNumbers.size, localNumbers.size)
            for (i in 0 until max) {
                val r = remoteNumbers.getOrElse(i) { 0 }
                val l = localNumbers.getOrElse(i) { 0 }
                if (r != l) return r > l
            }
            return false
        }

        val remoteGamma = Regex("^1\.0\.0-gamma\.(\d+)$", RegexOption.IGNORE_CASE)
            .matchEntire(remote)?.groupValues?.get(1)?.toIntOrNull()
        val localGamma = Regex("^1\.0\.0-gamma\.(\d+)$", RegexOption.IGNORE_CASE)
            .matchEntire(local)?.groupValues?.get(1)?.toIntOrNull()
        if (remoteGamma != null && localGamma != null) return remoteGamma > localGamma
        if (remoteGamma != null) return true
        if (remoteNumbers != null) return true
        if (localNumbers != null) return false

        fun betaRank(value: String): Int? {
            val match = Regex("^(alpha|beta)[\s_-]*(\d*)$", RegexOption.IGNORE_CASE)
                .matchEntire(cleanTag(value))
                ?: return null
            val series = if (match.groupValues[1].equals("alpha", ignoreCase = true)) 0 else 1
            val number = match.groupValues[2].toIntOrNull() ?: 0
            return series * 1_000_000 + number
        }

        val localRank = betaRank(local) ?: return false
        val remoteRank = betaRank(remoteTag) ?: return false
        return remoteRank > localRank
    }

    /** The release notes as plain text: the markdown that reads badly in a notification stripped. */
    fun plain(notes: String): String = notes
        .replace(Regex("\*\*(.+?)\*\*"), "$1")
        .replace(Regex("`([^`]*)`"), "$1")
        .replace(Regex("^#+[ \t]*", RegexOption.MULTILINE), "")
        .replace(Regex("^[ \t]*[-*]{1}[ \t]+", RegexOption.MULTILINE), "• ")
        .replace(Regex("\[([^\]]+)\]\([^)]*\)"), "$1")
        .trim()
}
