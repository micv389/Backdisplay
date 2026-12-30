package com.newrearui.launcher.data

import android.content.Context
import android.content.Intent
import com.newrearui.launcher.rear.RearActivity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.Calendar
import java.util.Locale
import java.util.UUID

@Serializable
data class CountdownEventItem(
    val id: String,
    val title: String,
    val dateIso: String,          // YYYY-MM-DD
    val timeHm: String = "00:00", // HH:mm
    val colorHex: String = "#38bdf8",
    val repeatYearly: Boolean = false,
)

@Serializable
data class WebSceneItem(
    val id: String,
    val title: String,
    val url: String,
    val scale: Int = 0,          // 0 = Auto-Zoom (~415px target width), otherwise percent (60..120)
    val optMode: String = OPT_SOFT, // soft | focus | off
    val reloadSec: Int = 0,      // 0 = off
    val safeArea: Boolean = true,
    val builtin: Boolean = false,
    // Legacy field kept for JSON backwards compatibility; clock positioning is global in the Clock tab.
    val clockPos: String = CLOCK_AUTO,
    val thumbAsset: String = "",
) {
    fun isWebUrl(): Boolean = url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true)

    companion object {
        const val OPT_SOFT = "soft"
        const val OPT_FOCUS = "focus"
        const val OPT_OFF = "off"

        const val CLOCK_AUTO = "auto"
        const val CLOCK_TOP_LEFT = "top_left"
        const val CLOCK_TOP = "top"
        const val CLOCK_TOP_RIGHT = "top_right"
        const val CLOCK_CENTER_LEFT = "center_left"
        const val CLOCK_CENTER = "center"
        const val CLOCK_CENTER_RIGHT = "center_right"
        const val CLOCK_BOTTOM_LEFT = "bottom_left"
        const val CLOCK_BOTTOM = "bottom"
        const val CLOCK_BOTTOM_RIGHT = "bottom_right"
        const val CLOCK_OFF = "off"
    }
}

@Serializable
data class WebSceneState(
    val activeId: String? = null,
    val customItems: List<WebSceneItem> = emptyList(),
    /** Global clock position preset shared across ALL HTML scenes, Web/Server dashboards, and Clock tab. */
    val globalClockPos: String = WebSceneItem.CLOCK_CENTER,
    // Legacy per-scene map kept only so older JSON files deserialize cleanly.
    val sceneClockPos: Map<String, String> = emptyMap(),
    /** User-managed Countdown events for the built-in Countdown HTML scene. */
    val countdownEvents: List<CountdownEventItem> = emptyList(),
    val countdownCustomized: Boolean = false,
)

/**
 * Persists custom Web/Server URLs, the active Web/HTML scene selection, custom Countdown
 * events, and the global clock anchor in a process-safe JSON file shared between
 * MainActivity and RearActivity (:rear).
 * Originating from Rueckdisplay-Mod (MIT License, based on Dustnator/rueckdisplay).
 */
object WebSceneStore {
    private const val FILE_NAME = "backdisplay_web_scenes.json"

    const val SCENE_COUNTDOWN_ID = "scene_countdown"

    const val THUMB_CLOCK = "scene_thumbs/p_clock.jpg"
    const val THUMB_FITNESS = "scene_thumbs/p_fitness.jpg"
    const val THUMB_WEATHER = "scene_thumbs/p_weather.jpg"
    const val THUMB_WEB = "scene_thumbs/p_web.jpg"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    private val compactJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    val COUNTDOWN_COLORS: List<String> = listOf(
        "#38bdf8", // Cyan
        "#fbbf24", // Amber
        "#34d399", // Emerald
        "#a78bfa", // Violet
        "#fb7185", // Rose
        "#fb923c", // Orange
        "#60a5fa", // Blue
        "#f8fafc", // White
    )

    val BUILTIN_SCENES: List<WebSceneItem> = listOf(
        WebSceneItem("scene_fuchs", "Fuchs", "file:///android_asset/scenes/s_fuchs.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_fuchs.jpg"),
        WebSceneItem("scene_galaxie", "Galaxie", "file:///android_asset/scenes/s_galaxie.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_galaxie.jpg"),
        WebSceneItem("scene_nordlicht", "Nordlicht", "file:///android_asset/scenes/s_nordlicht.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_nordlicht.jpg"),
        WebSceneItem("scene_feuerwerk", "Feuerwerk", "file:///android_asset/scenes/s_feuerwerk.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_feuerwerk.jpg"),
        WebSceneItem("scene_quallen", "Quallen", "file:///android_asset/scenes/s_quallen.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_quallen.jpg"),
        WebSceneItem("scene_schnee", "Schnee", "file:///android_asset/scenes/s_schnee.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_schnee.jpg"),
        WebSceneItem("scene_wal", "Wal", "file:///android_asset/scenes/s_wal.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_wal.jpg"),
        WebSceneItem("scene_gluehwurm", "Glühwürmchen", "file:///android_asset/scenes/s_gluehwurm.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_gluehwurm.jpg"),
        WebSceneItem("scene_meteore", "Meteore", "file:///android_asset/scenes/s_meteore.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_meteore.jpg"),
        WebSceneItem("scene_neon", "Neon", "file:///android_asset/scenes/s_neon.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_neon.jpg"),
        WebSceneItem("scene_seide", "Seide", "file:///android_asset/scenes/s_seide.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_seide.jpg"),
        WebSceneItem("scene_sterne", "Sterne", "file:///android_asset/scenes/s_sterne.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_sterne.jpg"),
        WebSceneItem(SCENE_COUNTDOWN_ID, "Countdown", "file:///android_asset/scenes/Countdown.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_countdown.jpg"),
        WebSceneItem("scene_lavalampe", "Lavalampe", "file:///android_asset/scenes/Lavalampe.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_lavalampe.jpg"),
    )

    fun defaultCountdowns(): List<CountdownEventItem> {
        val y = Calendar.getInstance().get(Calendar.YEAR)
        val ny = y + 1
        return listOf(
            CountdownEventItem("cd_silvester", "Silvester", String.format(Locale.US, "%04d-01-01", ny), "00:00", "#38bdf8", repeatYearly = true),
            CountdownEventItem("cd_sommer", "Sommeranfang", String.format(Locale.US, "%04d-06-21", ny), "00:00", "#fbbf24", repeatYearly = true),
            CountdownEventItem("cd_weihnachten", "Weihnachten", String.format(Locale.US, "%04d-12-24", y), "18:00", "#34d399", repeatYearly = true),
        )
    }

    fun effectiveCountdowns(state: WebSceneState): List<CountdownEventItem> =
        if (state.countdownCustomized) state.countdownEvents else defaultCountdowns()

    fun countdownsJson(state: WebSceneState): String =
        runCatching { compactJson.encodeToString(effectiveCountdowns(state)) }.getOrDefault("[]")

    fun upsertCountdown(context: Context, item: CountdownEventItem): WebSceneState {
        val cur = load(context)
        val list = effectiveCountdowns(cur).toMutableList()
        val cleanId = item.id.ifBlank { "cd_" + UUID.randomUUID().toString().take(8) }
        val cleanTitle = item.title.trim().ifBlank { "Countdown" }
        val cleanDate = normalizeDateIso(item.dateIso)
        val cleanTime = normalizeTimeHm(item.timeHm)
        val cleanColor = normalizeColorHex(item.colorHex)
        val entry = item.copy(
            id = cleanId,
            title = cleanTitle,
            dateIso = cleanDate,
            timeHm = cleanTime,
            colorHex = cleanColor,
        )
        val idx = list.indexOfFirst { it.id == cleanId }
        if (idx >= 0) list[idx] = entry else list.add(entry)
        return save(context, cur.copy(countdownEvents = list, countdownCustomized = true))
    }

    fun deleteCountdown(context: Context, id: String): WebSceneState {
        val cur = load(context)
        val next = effectiveCountdowns(cur).filterNot { it.id == id }
        return save(context, cur.copy(countdownEvents = next, countdownCustomized = true))
    }

    fun moveCountdown(context: Context, index: Int, delta: Int): WebSceneState {
        val cur = load(context)
        val list = effectiveCountdowns(cur).toMutableList()
        val target = index + delta
        if (index !in list.indices || target !in list.indices) return cur
        val moved = list.removeAt(index)
        list.add(target, moved)
        return save(context, cur.copy(countdownEvents = list, countdownCustomized = true))
    }

    fun resetCountdowns(context: Context): WebSceneState {
        val cur = load(context)
        return save(context, cur.copy(countdownEvents = emptyList(), countdownCustomized = false))
    }

    fun normalizeDateIso(raw: String): String {
        val m = Regex("""^(\d{4})-(\d{1,2})-(\d{1,2})$""").matchEntire(raw.trim())
        if (m != null) {
            val y = m.groupValues[1].toIntOrNull()?.coerceIn(2000, 2199) ?: 2027
            val mo = m.groupValues[2].toIntOrNull()?.coerceIn(1, 12) ?: 1
            val d = m.groupValues[3].toIntOrNull()?.coerceIn(1, 31) ?: 1
            return String.format(Locale.US, "%04d-%02d-%02d", y, mo, d)
        }
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 30)
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun normalizeTimeHm(raw: String): String {
        val m = Regex("""^(\d{1,2}):(\d{1,2})$""").matchEntire(raw.trim())
        if (m != null) {
            val h = m.groupValues[1].toIntOrNull()?.coerceIn(0, 23) ?: 0
            val min = m.groupValues[2].toIntOrNull()?.coerceIn(0, 59) ?: 0
            return String.format(Locale.US, "%02d:%02d", h, min)
        }
        return "00:00"
    }

    fun normalizeColorHex(raw: String): String {
        val s = raw.trim()
        return if (Regex("""^#[0-9a-fA-F]{6}$""").matches(s)) s.lowercase(Locale.US) else "#38bdf8"
    }

    fun thumbFor(item: WebSceneItem): String =
        item.thumbAsset.ifBlank {
            BUILTIN_SCENES.firstOrNull { it.id == item.id }?.thumbAsset ?: THUMB_WEB
        }

    fun thumbForMainScreen(screenId: String): String = when (screenId) {
        PanelConfig.MAIN_SCREEN_MI_FITNESS -> THUMB_FITNESS
        PanelConfig.MAIN_SCREEN_WEATHER -> THUMB_WEATHER
        else -> THUMB_CLOCK
    }

    private fun storeFile(context: Context): File = File(context.applicationContext.filesDir, FILE_NAME)

    fun load(context: Context): WebSceneState {
        val f = storeFile(context)
        if (!f.exists()) return WebSceneState()
        return runCatching {
            json.decodeFromString<WebSceneState>(f.readText(Charsets.UTF_8))
        }.getOrElse { WebSceneState() }
    }

    fun save(context: Context, state: WebSceneState): WebSceneState {
        val f = storeFile(context)
        runCatching {
            val encoded = json.encodeToString(state)
            val tmp = File(f.parentFile, "$FILE_NAME.tmp")
            tmp.writeText(encoded, Charsets.UTF_8)
            if (!tmp.renameTo(f)) {
                f.writeText(encoded, Charsets.UTF_8)
                tmp.delete()
            }
        }
        notifyRear(context)
        return state
    }

    fun activeItem(context: Context): WebSceneItem? = activeItem(load(context))

    fun activeItem(state: WebSceneState): WebSceneItem? {
        val id = state.activeId?.takeIf { it.isNotBlank() } ?: return null
        return state.customItems.firstOrNull { it.id == id }
            ?: BUILTIN_SCENES.firstOrNull { it.id == id }
    }

    /** Returns the single global clock position preset for all HTML scenes & Web/Server pages. */
    fun effectiveClockPos(state: WebSceneState, item: WebSceneItem?): String {
        if (item == null) return WebSceneItem.CLOCK_OFF
        val raw = state.globalClockPos
        return when {
            raw.isBlank() || raw == WebSceneItem.CLOCK_AUTO || raw == WebSceneItem.CLOCK_OFF -> WebSceneItem.CLOCK_CENTER
            else -> raw
        }
    }

    fun setGlobalClockPos(context: Context, pos: String): WebSceneState {
        val cur = load(context)
        val clean = if (pos.isBlank() || pos == WebSceneItem.CLOCK_AUTO || pos == WebSceneItem.CLOCK_OFF) {
            WebSceneItem.CLOCK_CENTER
        } else {
            pos
        }
        return save(context, cur.copy(globalClockPos = clean, sceneClockPos = emptyMap()))
    }

    fun upsertCustom(context: Context, item: WebSceneItem, activate: Boolean = false): WebSceneState {
        val cur = load(context)
        val cleanId = item.id.ifBlank { "web_" + UUID.randomUUID().toString().take(8) }
        val cleanUrl = normalizeUrl(item.url)
        val cleanTitle = item.title.trim().ifBlank { deriveTitle(cleanUrl) }
        val entry = item.copy(
            id = cleanId,
            title = cleanTitle,
            url = cleanUrl,
            builtin = false,
            thumbAsset = item.thumbAsset.ifBlank { THUMB_WEB },
        )
        val updatedList = cur.customItems.toMutableList()
        val idx = updatedList.indexOfFirst { it.id == cleanId }
        if (idx >= 0) updatedList[idx] = entry else updatedList.add(0, entry)
        val nextActive = if (activate) cleanId else cur.activeId
        return save(context, cur.copy(activeId = nextActive, customItems = updatedList))
    }

    fun deleteCustom(context: Context, id: String): WebSceneState {
        val cur = load(context)
        val nextList = cur.customItems.filterNot { it.id == id }
        val nextActive = if (cur.activeId == id) null else cur.activeId
        return save(context, cur.copy(activeId = nextActive, customItems = nextList))
    }

    fun setActive(context: Context, id: String?): WebSceneState {
        val cur = load(context)
        return save(context, cur.copy(activeId = id?.takeIf { it.isNotBlank() }))
    }

    fun notifyRear(context: Context) {
        runCatching {
            context.sendBroadcast(
                Intent(RearActivity.ACTION_WEB_SCENE).setPackage(context.packageName),
            )
        }
    }

    fun normalizeUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("file://", ignoreCase = true)
        ) {
            return trimmed
        }
        return "http://$trimmed"
    }

    private fun deriveTitle(url: String): String {
        val stripped = url
            .removePrefix("https://")
            .removePrefix("http://")
            .substringBefore("/")
        return stripped.ifBlank { "Web / Server" }
    }
}
