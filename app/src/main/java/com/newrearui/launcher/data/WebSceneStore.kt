package com.newrearui.launcher.data

import android.content.Context
import android.content.Intent
import com.newrearui.launcher.rear.RearActivity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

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
)

/**
 * Persists custom Web/Server URLs, the active Web/HTML scene selection, and the global
 * clock anchor in a process-safe JSON file shared between MainActivity and RearActivity (:rear).
 * Originating from Rueckdisplay-Mod (MIT License, based on Dustnator/rueckdisplay).
 */
object WebSceneStore {
    private const val FILE_NAME = "backdisplay_web_scenes.json"

    const val THUMB_CLOCK = "scene_thumbs/p_clock.jpg"
    const val THUMB_FITNESS = "scene_thumbs/p_fitness.jpg"
    const val THUMB_WEATHER = "scene_thumbs/p_weather.jpg"
    const val THUMB_WEB = "scene_thumbs/p_web.jpg"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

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
        WebSceneItem("scene_countdown", "Countdown", "file:///android_asset/scenes/Countdown.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_countdown.jpg"),
        WebSceneItem("scene_lavalampe", "Lavalampe", "file:///android_asset/scenes/Lavalampe.html", safeArea = false, builtin = true, thumbAsset = "scene_thumbs/p_lavalampe.jpg"),
    )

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
