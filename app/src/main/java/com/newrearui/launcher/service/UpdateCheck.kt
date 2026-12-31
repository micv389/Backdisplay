package com.newrearui.launcher.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import android.provider.Settings
import java.io.File
import java.io.FileOutputStream
import com.newrearui.launcher.BuildConfig
import com.newrearui.launcher.R
import com.newrearui.launcher.data.AppLang
import com.newrearui.launcher.ui.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.URI
import java.net.URISyntaxException
import java.util.concurrent.TimeUnit

/** Checks the public GitHub releases for this repository; installation stays user-controlled. */
object UpdateCheck {
    data class Release(val tag: String, val name: String, val notes: String, val url: String, val apkUrl: String = "")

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
    private const val RELEASE_APK_URL = "release_apk_url"
    const val EXTRA_AUTO_UPDATE_APK = "extra_auto_update_apk"
    const val EXTRA_AUTO_UPDATE_TAG = "extra_auto_update_tag"
    private const val DISMISSED_TAG = "dismissed_tag"
    private const val NOTIFIED_TAG = "notified_tag"
    private const val RELEASE_ETAG = "release_etag"
    private const val CHECK_INTERVAL_MS = 30 * 60 * 1000L
    private const val CHANNEL_ID = "backdisplay_updates"
    private const val NOTIFICATION_ID = 4201

    private val http = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    fun version(@Suppress("UNUSED_PARAMETER") context: Context): String = BuildConfig.VERSION_NAME

    /** Uses a 30-minute ETag-backed cache for automatic checks; a manual check bypasses it with [checkNow]. */
    suspend fun maybe(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val checkedAt = prefs.getLong(CHECKED_AT, 0L)
        val elapsed = System.currentTimeMillis() - checkedAt
        if (elapsed < 0L || elapsed >= CHECK_INTERVAL_MS) {
            val (rel, etag) = fetchConditional(prefs.getString(RELEASE_ETAG, null))
            if (rel != null) {
                save(context, rel, etag)
            } else {
                prefs.edit().putLong(CHECKED_AT, System.currentTimeMillis()).apply()
            }
        }
        val avail = available(context)
        if (avail != null) {
            notifyIfNew(context, avail)
            return true
        }
        return false
    }

    suspend fun checkNow(context: Context): Release? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val (rel, etag) = fetchConditional(prefs.getString(RELEASE_ETAG, null))
        if (rel != null) {
            save(context, rel, etag)
        } else {
            prefs.edit().putLong(CHECKED_AT, System.currentTimeMillis()).apply()
        }
        val avail = available(context)
        if (avail != null) {
            clearDismissed(context)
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
            AppLang.t("App-Updates", "App updates"),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = AppLang.t(
                "Benachrichtigungen über neue Backdisplay-Versionen auf GitHub",
                "Notifications for new Backdisplay releases on GitHub",
            )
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
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val actionIntent = if (release.apkUrl.startsWith("https://")) {
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_AUTO_UPDATE_APK, release.apkUrl)
                putExtra(EXTRA_AUTO_UPDATE_TAG, release.tag)
            }
        } else {
            Intent(Intent.ACTION_VIEW, Uri.parse(release.url))
        }
        val releasePi = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID + 1,
            actionIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val title = AppLang.t("Backdisplay $tagLabel verfügbar", "Backdisplay $tagLabel available")
        val text = AppLang.t(
            "Installiert: ${version(context)} · Tippen zum Öffnen",
            "Installed: ${version(context)} · Tap to open",
        )
        val notesPreview = plain(release.notes).take(160)
        val bigText = if (notesPreview.isNotBlank()) "$text\n$notesPreview" else text
        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setContentIntent(pi)
            .addAction(0, if (release.apkUrl.startsWith("https://")) AppLang.t("Jetzt updaten", "Update now") else AppLang.t("Release öffnen", "View release"), releasePi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notif)
            prefs.edit().putString(NOTIFIED_TAG, release.tag).apply()
        }
    }

    suspend fun fetch(): Release = fetchConditional(null).first
        ?: throw IOException("GitHub returned an empty release response")

    private suspend fun fetchConditional(etag: String?): Pair<Release?, String?> = withContext(Dispatchers.IO) {
        val rb = Request.Builder()
            .url(RELEASES_URL)
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .header("User-Agent", "Backdisplay/${BuildConfig.VERSION_NAME}")
        if (!etag.isNullOrBlank()) {
            rb.header("If-None-Match", etag)
        }
        http.newCall(rb.build()).execute().use { response ->
            if (response.code == 304) {
                return@withContext Pair(null, etag)
            }
            if (!response.isSuccessful) {
                throw IOException("GitHub update check failed (HTTP ${response.code})")
            }
            val body = response.body?.string()
                ?: throw IOException("GitHub returned an empty release response")
            val newEtag = response.header("ETag")?.takeIf { it.isNotBlank() }
            Pair(parseRelease(body), newEtag)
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
            throw IOException("GitHub returned an unexpected release link")
        }
        val edition = BuildConfig.EDITION_LABEL.lowercase()
        var matchedApk = ""
        var fallbackApk = ""
        val assetsEl = root["assets"]
        if (assetsEl != null) {
            runCatching {
                for (el in assetsEl.jsonArray) {
                    val obj = el.jsonObject
                    val aname = (obj["name"] as? JsonPrimitive)?.contentOrNull.orEmpty().trim()
                    val aurl = (obj["browser_download_url"] as? JsonPrimitive)?.contentOrNull.orEmpty().trim()
                    if (!aname.lowercase().endsWith(".apk") || !aurl.startsWith("https://")) continue
                    if (fallbackApk.isEmpty()) fallbackApk = aurl
                    if (aname.lowercase().contains(edition)) {
                        matchedApk = aurl
                        break
                    }
                }
            }
        }
        return Release(
            tag = tag,
            name = optional("name")?.takeIf(String::isNotBlank) ?: tag,
            notes = optional("body").orEmpty(),
            url = url,
            apkUrl = matchedApk.ifBlank { fallbackApk },
        )
    }

    private fun save(context: Context, release: Release, etag: String? = null) {
        val ed = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putLong(CHECKED_AT, System.currentTimeMillis())
            .putString(RELEASE_TAG, release.tag)
            .putString(RELEASE_NAME, release.name)
            .putString(RELEASE_NOTES, release.notes)
            .putString(RELEASE_URL, release.url)
            .putString(RELEASE_APK_URL, release.apkUrl)
        if (!etag.isNullOrBlank()) ed.putString(RELEASE_ETAG, etag)
        ed.apply()
    }

    private fun cachedRelease(context: Context): Release? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val tag = prefs.getString(RELEASE_TAG, null) ?: return null
        val url = prefs.getString(RELEASE_URL, null) ?: return null
        return Release(
            tag = tag,
            name = prefs.getString(RELEASE_NAME, null) ?: tag,
            notes = prefs.getString(RELEASE_NOTES, null).orEmpty(),
            url = url,
            apkUrl = prefs.getString(RELEASE_APK_URL, null).orEmpty(),
        )
    }

    /** Maps the transitional `beta14` release tag to `gamma1` for display; leaves all other tags unchanged. */
    fun displayTag(tag: String): String {
        val trimmed = tag.trim()
        val withoutV = trimmed.replaceFirst(Regex("^v", RegexOption.IGNORE_CASE), "")
        return if (withoutV.equals("beta14", ignoreCase = true)) "gamma1" else trimmed
    }

    /** Compares semver-style versions and release channels (`alpha`, `beta`, and `gamma`-only channel). */
    fun newer(remoteTag: String, local: String): Boolean {
        fun cleanTag(value: String): String =
            value.trim().replaceFirst(Regex("^v", RegexOption.IGNORE_CASE), "")

        fun gammaNumber(value: String): Int? {
            val match = Regex("^gamma[\\s_-]*(\\d*)$", RegexOption.IGNORE_CASE)
                .matchEntire(cleanTag(value))
                ?: return null
            return match.groupValues[1].toIntOrNull() ?: 0
        }

        val localGamma = gammaNumber(local)
        val remoteGamma = gammaNumber(remoteTag)
        // Once on Gamma, accept future Gamma tags only (ignore alpha/beta/numeric).
        if (localGamma != null) {
            return remoteGamma != null && remoteGamma > localGamma
        }

        fun numbers(value: String): List<Int>? {
            val base = cleanTag(value).substringBefore("-").substringBefore("+")
            if (!base.matches(Regex("\\d+(\\.\\d+)*"))) return null
            return base.split(".").map { it.toIntOrNull() ?: return null }
        }

        fun compareNumbers(remote: List<Int>, current: List<Int>): Int {
            for (i in 0 until maxOf(remote.size, current.size)) {
                val a = remote.getOrElse(i) { 0 }
                val b = current.getOrElse(i) { 0 }
                if (a != b) return a.compareTo(b)
            }
            return 0
        }

        val remoteNumbers = numbers(remoteTag)
        val localNumbers = numbers(local)
        if (remoteNumbers != null && localNumbers != null) {
            return compareNumbers(remoteNumbers, localNumbers) > 0
        }
        if (remoteGamma != null) return true
        if (remoteNumbers != null) return true
        if (localNumbers != null) return false

        fun betaRank(value: String): Int? {
            val match = Regex("^(alpha|beta)[\\s_-]*(\\d*)$", RegexOption.IGNORE_CASE)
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
        .replace(Regex("\\*\\*(.+?)\\*\\*"), "$1")
        .replace(Regex("`([^`]*)`"), "$1")
        .replace(Regex("^#+[ \\t]*", RegexOption.MULTILINE), "")
        .replace(Regex("^[ \\t]*[-*]{1}[ \\t]+", RegexOption.MULTILINE), "• ")
        .replace(Regex("\\[([^\\]]+)\\]\\([^)]*\\)"), "$1")
        .trim()

    private val dlHttp = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun downloadApk(
        context: Context,
        apkUrl: String,
        tag: String,
        onProgress: (Int, String) -> Unit,
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        dir.listFiles()?.forEach { runCatching { it.delete() } }
        val cleanTag = tag.trim().replace(Regex("[^A-Za-z0-9._-]"), "").ifBlank { "latest" }
        val tmp = File(dir, "Backdisplay_$cleanTag.apk.tmp")
        val out = File(dir, "Backdisplay_$cleanTag.apk")
        val req = Request.Builder()
            .url(apkUrl)
            .header("User-Agent", "Backdisplay/${BuildConfig.VERSION_NAME}")
            .build()
        dlHttp.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw IOException("Download HTTP ${resp.code}")
            val body = resp.body ?: throw IOException("Leere Antwort beim APK-Download")
            val total = body.contentLength()
            body.byteStream().use { input ->
                FileOutputStream(tmp).use { output ->
                    val buf = ByteArray(32768)
                    var got = 0L
                    var lastPct = -1
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        output.write(buf, 0, n)
                        got += n
                        val pct = if (total > 0L) ((got * 100L) / total).toInt().coerceIn(2, 99) else 50
                        if (pct != lastPct) {
                            lastPct = pct
                            val mb = String.format(java.util.Locale.GERMAN, "%.1f MB", got / (1024.0 * 1024.0))
                            val tot = if (total > 0L) String.format(java.util.Locale.GERMAN, " / %.1f MB", total / (1024.0 * 1024.0)) else ""
                            onProgress(pct, AppLang.t("Lade APK ($mb$tot)…", "Downloading APK ($mb$tot)…"))
                        }
                    }
                }
            }
        }
        val hdr = ByteArray(4)
        val nRead = tmp.inputStream().use { it.read(hdr) }
        if (nRead != 4 || hdr[0] != 0x50.toByte() || hdr[1] != 0x4B.toByte() || tmp.length() < 200_000L) {
            tmp.delete()
            throw IOException(AppLang.t("Ungültige APK-Datei", "Invalid APK file"))
        }
        if (out.exists()) out.delete()
        if (!tmp.renameTo(out)) {
            tmp.copyTo(out, overwrite = true)
            tmp.delete()
        }
        out
    }

    fun installIntent(context: Context, apkFile: File): Intent {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun unknownSourcesIntent(context: Context): Intent =
        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
}
