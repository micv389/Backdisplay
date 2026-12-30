package com.newrearui.launcher.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.newrearui.launcher.data.AppLang
import com.newrearui.launcher.data.CountdownEventItem
import com.newrearui.launcher.data.WebSceneItem
import com.newrearui.launcher.data.WebSceneState
import com.newrearui.launcher.data.WebSceneStore
import java.util.Calendar
import java.util.Locale
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.miuixShape

/**
 * Integrated Web-/Server-Manager & offline HTML scenes section (from Rueckdisplay-Mod)
 * rendered inside the Screens tab of Backdisplay.
 */
internal fun LazyListScope.webScenesSectionItems(activity: MainActivity) {
    item(key = "screens_web_manager") {
        WebScenesManagerCard(activity = activity)
    }
}

@Composable
private fun WebScenesManagerCard(activity: MainActivity) {
    val webState = activity.uiWebSceneState.value
    val activeId = webState.activeId
    val dark = isSystemInDarkTheme()
    val accentBlue = Color(0xFF3482FF)
    val idleBg = if (dark) Color(0xFF121215) else Color(0xFFF0F2F7)
    val activeBg = if (dark) Color(0xFF142033) else Color(0xFFE7F0FF)
    val cardShape = RoundedCornerShape(14.dp)

    var editorItem by remember { mutableStateOf<WebSceneItem?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    MiuixSectionCard(title = AppLang.t("Web / Server & HTML-Szenen", "Web / Server & HTML Scenes")) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = AppLang.t(
                    "Zeige lokale Server-IPs (z. B. ZimaOS, Home Assistant, Smart Home), Webseiten oder interaktive Offline-HTML-Szenen direkt auf dem Rückdisplay.",
                    "Show local server IPs (e.g. ZimaOS, Home Assistant, smart home), web pages or offline interactive HTML scenes directly on the rear display.",
                ),
                fontSize = 12.5.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiuixButton(
                    text = AppLang.t("+ Web / Server", "+ Web / Server"),
                    primary = true,
                    onClick = {
                        editorItem = WebSceneItem(id = "", title = "", url = "http://192.168.")
                        showEditor = true
                    },
                    modifier = Modifier.weight(1f),
                )
                if (!activeId.isNullOrBlank()) {
                    MiuixButton(
                        text = AppLang.t("Szene beenden", "Stop scene"),
                        primary = false,
                        onClick = { activity.setActiveWebScene(null) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }


            if (webState.customItems.isNotEmpty()) {
                Text(
                    text = AppLang.t("Gespeicherte Webseiten & Server", "Saved Websites & Servers"),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MiuixTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp),
                )
                for (entry in webState.customItems) {
                    val isActive = activeId == entry.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(if (isActive) activeBg else idleBg)
                            .border(
                                1.dp,
                                if (isActive) accentBlue.copy(alpha = 0.65f)
                                else if (dark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f),
                                cardShape,
                            )
                            .clickable {
                                activity.setActiveWebScene(if (isActive) null else entry.id)
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SceneThumbThumbnail(
                            assetPath = WebSceneStore.thumbFor(entry),
                            contentDescription = entry.title,
                            modifier = Modifier
                                .width(64.dp)
                                .height(42.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = entry.title,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MiuixTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = entry.url,
                                fontSize = 11.5.sp,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = AppLang.t("Edit", "Edit"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MiuixTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    editorItem = entry
                                    showEditor = true
                                }
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                        )
                        Text(
                            text = "×",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEF4444),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { activity.deleteWebScene(entry.id) }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (isActive) accentBlue
                                    else if (dark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.07f),
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = if (isActive) AppLang.t("Aktiv", "Active") else AppLang.t("Start", "Use"),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isActive) Color.White else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                }
            }

            Text(
                text = AppLang.t("Interaktive HTML-Szenen (Offline)", "Interactive HTML Scenes (Offline)"),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MiuixTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 6.dp),
            )

            val previewCardShape = RoundedCornerShape(16.dp)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                WebSceneStore.BUILTIN_SCENES.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowItems.forEach { scene ->
                            val isActive = activeId == scene.id
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.56f)
                                    .clip(previewCardShape)
                                    .background(if (isActive) activeBg else idleBg)
                                    .border(
                                        width = if (isActive) 2.dp else 1.dp,
                                        color = if (isActive) accentBlue
                                        else if (dark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f),
                                        shape = previewCardShape,
                                    )
                                    .clickable {
                                        activity.setActiveWebScene(if (isActive) null else scene.id)
                                    },
                            ) {
                                SceneThumbThumbnail(
                                    assetPath = WebSceneStore.thumbFor(scene),
                                    contentDescription = scene.title,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Black.copy(alpha = 0.08f),
                                                    Color.Black.copy(alpha = 0.18f),
                                                    Color.Black.copy(alpha = 0.80f),
                                                ),
                                            ),
                                        ),
                                )
                                if (isActive) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .clip(CircleShape)
                                            .background(accentBlue)
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                    ) {
                                        Text(
                                            text = AppLang.t("Aktiv", "Active"),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                        )
                                    }
                                }
                                Text(
                                    text = scene.title,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                        }
                        if (rowItems.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = activeId == WebSceneStore.SCENE_COUNTDOWN_ID,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                CountdownEventsManager(
                    activity = activity,
                    webState = webState,
                )
            }
        }
    }

    if (showEditor && editorItem != null) {
        WebSceneEditorDialog(
            initial = editorItem!!,
            onDismiss = { showEditor = false },
            onSave = { saved ->
                activity.saveWebScene(saved, activate = true)
                showEditor = false
            },
        )
    }
}

@Composable
private fun WebSceneEditorDialog(
    initial: WebSceneItem,
    onDismiss: () -> Unit,
    onSave: (WebSceneItem) -> Unit,
) {
    var title by remember(initial) { mutableStateOf(initial.title) }
    var url by remember(initial) { mutableStateOf(initial.url) }
    var scaleIdx by remember(initial) {
        val opts = listOf(0, 60, 75, 85, 100)
        mutableIntStateOf(opts.indexOf(initial.scale).coerceAtLeast(0))
    }
    var optIdx by remember(initial) {
        val opts = listOf(WebSceneItem.OPT_SOFT, WebSceneItem.OPT_FOCUS, WebSceneItem.OPT_OFF)
        mutableIntStateOf(opts.indexOf(initial.optMode).coerceAtLeast(0))
    }
    var reloadIdx by remember(initial) {
        val opts = listOf(0, 15, 30, 60, 300)
        mutableIntStateOf(opts.indexOf(initial.reloadSec).coerceAtLeast(0))
    }
    var safeArea by remember(initial) { mutableStateOf(initial.safeArea) }

    val scaleValues = listOf(0, 60, 75, 85, 100)
    val optValues = listOf(WebSceneItem.OPT_SOFT, WebSceneItem.OPT_FOCUS, WebSceneItem.OPT_OFF)
    val reloadValues = listOf(0, 15, 30, 60, 300)
    val dark = isSystemInDarkTheme()
    val chipBg = if (dark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(miuixShape(22.dp))
                .background(MiuixTheme.colorScheme.surface)
                .border(1.dp, MiuixTheme.colorScheme.dividerLine, miuixShape(22.dp))
                .padding(18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = AppLang.t("Web / Server einrichten", "Configure Web / Server"),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface,
            )

            TextField(
                value = title,
                onValueChange = { title = it },
                label = AppLang.t("Name (z. B. Home Server)", "Name (e.g. Home Server)"),
                modifier = Modifier.fillMaxWidth(),
            )

            TextField(
                value = url,
                onValueChange = { url = it },
                label = AppLang.t("Adresse / URL", "Address / URL"),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (prefix in listOf("http://192.168.", "http://", "https://")) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(chipBg)
                            .clickable { url = prefix }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = prefix,
                            fontSize = 11.5.sp,
                            color = MiuixTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            MiuixPillsRow(
                label = "Zoom",
                options = listOf("Auto", "60%", "75%", "85%", "100%"),
                selectedIndex = scaleIdx,
                onSelect = { scaleIdx = it },
            )

            MiuixPillsRow(
                label = AppLang.t("Darstellung", "Layout"),
                options = listOf(
                    AppLang.t("Sanft", "Soft"),
                    AppLang.t("Fokus", "Focus"),
                    AppLang.t("Aus", "Off"),
                ),
                selectedIndex = optIdx,
                onSelect = { optIdx = it },
            )

            MiuixPillsRow(
                label = "Auto-Reload",
                options = listOf(AppLang.t("Aus", "Off"), "15s", "30s", "60s", "5m"),
                selectedIndex = reloadIdx,
                onSelect = { reloadIdx = it },
            )

            MiuixSwitchRow(
                title = AppLang.t("Kamera-Safe-Area", "Camera safe area"),
                summary = AppLang.t(
                    "Hält Webseiten rechts neben den Kameralinsen",
                    "Keeps web content right of the camera lenses",
                ),
                checked = safeArea,
                onCheckedChange = { safeArea = it },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MiuixButton(
                    text = AppLang.t("Abbrechen", "Cancel"),
                    primary = false,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                MiuixButton(
                    text = AppLang.t("Speichern & zeigen", "Save & Show"),
                    primary = true,
                    onClick = {
                        if (url.trim().isNotEmpty()) {
                            onSave(
                                initial.copy(
                                    title = title.trim(),
                                    url = url.trim(),
                                    scale = scaleValues[scaleIdx],
                                    optMode = optValues[optIdx],
                                    reloadSec = reloadValues[reloadIdx],
                                    safeArea = safeArea,
                                ),
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}


/**
 * Compact 3x3 position preset grid (Oben links .. Unten rechts, plus optional Aus)
 * used both for HTML/Web scenes and for quick positioning in the Clock tab.
 */
@Composable
internal fun ClockPositionGrid(
    title: String,
    selected: String?,
    showOff: Boolean,
    headerPillLabel: String? = null,
    headerPillValue: String? = null,
    onSelect: (String) -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val accentBlue = Color(0xFF3482FF)
    val idleBg = if (dark) Color(0xFF14161D) else Color(0xFFF0F2F7)
    val activeBg = if (dark) Color(0xFF162742) else Color(0xFFE3EEFF)
    val shape = RoundedCornerShape(12.dp)
    val normalized = if (selected == WebSceneItem.CLOCK_AUTO) WebSceneItem.CLOCK_CENTER else selected

    val rows = listOf(
        listOf(
            WebSceneItem.CLOCK_TOP_LEFT to AppLang.t("Oben links", "Top left"),
            WebSceneItem.CLOCK_TOP to AppLang.t("Oben Mitte", "Top center"),
            WebSceneItem.CLOCK_TOP_RIGHT to AppLang.t("Oben rechts", "Top right"),
        ),
        listOf(
            WebSceneItem.CLOCK_CENTER_LEFT to AppLang.t("Mitte links", "Mid left"),
            WebSceneItem.CLOCK_CENTER to AppLang.t("Mitte", "Center"),
            WebSceneItem.CLOCK_CENTER_RIGHT to AppLang.t("Mitte rechts", "Mid right"),
        ),
        listOf(
            WebSceneItem.CLOCK_BOTTOM_LEFT to AppLang.t("Unten links", "Bottom left"),
            WebSceneItem.CLOCK_BOTTOM to AppLang.t("Unten Mitte", "Bottom center"),
            WebSceneItem.CLOCK_BOTTOM_RIGHT to AppLang.t("Unten rechts", "Bottom right"),
        ),
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MiuixTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            val pillText = headerPillLabel ?: if (showOff) AppLang.t("Aus", "Off") else null
            val pillVal = headerPillValue ?: if (showOff) WebSceneItem.CLOCK_OFF else null
            if (pillText != null && pillVal != null) {
                val isPillActive = normalized == pillVal
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isPillActive) accentBlue else idleBg)
                        .border(
                            1.dp,
                            if (isPillActive) accentBlue else if (dark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f),
                            CircleShape,
                        )
                        .clickable { onSelect(pillVal) }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = pillText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isPillActive) Color.White else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
        }
        for (row in rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for ((key, label) in row) {
                    val active = normalized == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(if (active) activeBg else idleBg)
                            .border(
                                1.dp,
                                if (active) accentBlue.copy(alpha = 0.8f)
                                else if (dark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f),
                                shape,
                            )
                            .clickable { onSelect(key) }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (active) accentBlue else MiuixTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}


private val sceneThumbCache = ConcurrentHashMap<String, ImageBitmap>()

@Composable
internal fun SceneThumbThumbnail(
    assetPath: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var bitmap by remember(assetPath) { mutableStateOf(sceneThumbCache[assetPath]) }
    LaunchedEffect(assetPath) {
        if (bitmap == null && assetPath.isNotBlank()) {
            val loaded = withContext(Dispatchers.IO) {
                loadSceneThumbBitmap(context, assetPath)
            }
            if (loaded != null) {
                sceneThumbCache[assetPath] = loaded
                bitmap = loaded
            }
        }
    }
    val bmp = bitmap
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        Box(modifier = modifier.background(Color(0xFF151822)))
    }
}

private fun loadSceneThumbBitmap(context: Context, assetPath: String): ImageBitmap? =
    runCatching {
        context.assets.open(assetPath).use { stream ->
            BitmapFactory.decodeStream(stream)?.asImageBitmap()
        }
    }.getOrNull()


private fun parseHexColorSafe(hex: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Color(0xFF38BDF8))

private fun formatCountdownSubtitle(item: CountdownEventItem): String {
    val m = Regex("""^(\d{4})-(\d{2})-(\d{2})$""").matchEntire(item.dateIso.trim())
    val dateStr = if (m != null) {
        val y = m.groupValues[1]
        val mo = m.groupValues[2]
        val d = m.groupValues[3]
        if (item.repeatYearly) {
            if (AppLang.isGerman()) "$d.$mo." else "$mo/$d"
        } else {
            if (AppLang.isGerman()) "$d.$mo.$y" else "$y-$mo-$d"
        }
    } else {
        item.dateIso
    }
    val yearlyTag = if (item.repeatYearly) AppLang.t(" · Jährlich", " · Yearly") else ""
    return "$dateStr · ${item.timeHm}$yearlyTag"
}

@Composable
private fun CountdownEventsManager(
    activity: MainActivity,
    webState: WebSceneState,
) {
    val events = remember(webState.countdownEvents, webState.countdownCustomized) {
        WebSceneStore.effectiveCountdowns(webState)
    }
    val dark = isSystemInDarkTheme()
    val containerBg = if (dark) Color(0xFF10131C) else Color(0xFFF3F6FC)
    val rowBg = if (dark) Color(0xFF171B26) else Color.White
    val borderCol = if (dark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.07f)
    val cardShape = RoundedCornerShape(14.dp)

    var editingEvent by remember { mutableStateOf<CountdownEventItem?>(null) }
    var showCountdownEditor by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(containerBg)
            .border(1.dp, borderCol, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = AppLang.t("Countdown-Termine", "Countdown Events"),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onSurface,
                )
                Text(
                    text = AppLang.t(
                        "Bearbeiten, sortieren, löschen oder neue Termine anlegen",
                        "Edit, reorder, delete, or add custom countdown dates",
                    ),
                    fontSize = 11.5.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
            if (webState.countdownCustomized) {
                Text(
                    text = AppLang.t("Standard", "Reset"),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { activity.resetCountdownEvents() }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                )
            }
        }

        MiuixButton(
            text = AppLang.t("+ Neuer Countdown", "+ Add Countdown"),
            primary = true,
            onClick = {
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, 30)
                val defaultDate = String.format(
                    Locale.US,
                    "%04d-%02d-%02d",
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH),
                )
                val nextColor = WebSceneStore.COUNTDOWN_COLORS[events.size % WebSceneStore.COUNTDOWN_COLORS.size]
                editingEvent = CountdownEventItem(
                    id = "",
                    title = "",
                    dateIso = defaultDate,
                    timeHm = "00:00",
                    colorHex = nextColor,
                    repeatYearly = false,
                )
                showCountdownEditor = true
            },
            modifier = Modifier.fillMaxWidth(),
        )

        if (events.isEmpty()) {
            Text(
                text = AppLang.t(
                    "Noch keine Countdown-Termine vorhanden. Tippe oben auf „+ Neuer Countdown“.",
                    "No countdown events yet. Tap “+ Add Countdown” above.",
                ),
                fontSize = 12.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        } else {
            events.forEachIndexed { idx, ev ->
                val canUp = idx > 0
                val canDown = idx < events.lastIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(rowBg)
                        .border(1.dp, borderCol, cardShape)
                        .clickable {
                            editingEvent = ev
                            showCountdownEditor = true
                        }
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(parseHexColorSafe(ev.colorHex)),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(
                            text = ev.title,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MiuixTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = formatCountdownSubtitle(ev),
                            fontSize = 11.sp,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    // Move Up
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                if (canUp) (if (dark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f))
                                else Color.Transparent,
                            )
                            .clickable(enabled = canUp) { activity.moveCountdownEvent(idx, -1) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "↑",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (canUp) MiuixTheme.colorScheme.onSurface else MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.28f),
                        )
                    }
                    // Move Down
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                if (canDown) (if (dark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f))
                                else Color.Transparent,
                            )
                            .clickable(enabled = canDown) { activity.moveCountdownEvent(idx, +1) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "↓",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (canDown) MiuixTheme.colorScheme.onSurface else MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.28f),
                        )
                    }
                    // Edit
                    Text(
                        text = AppLang.t("Edit", "Edit"),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MiuixTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                editingEvent = ev
                                showCountdownEditor = true
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                    // Delete
                    Text(
                        text = "×",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEF4444),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { activity.deleteCountdownEvent(ev.id) }
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }

    if (showCountdownEditor && editingEvent != null) {
        CountdownEditorDialog(
            activity = activity,
            initial = editingEvent!!,
            onDismiss = { showCountdownEditor = false },
            onSave = { saved ->
                activity.saveCountdownEvent(saved)
                showCountdownEditor = false
            },
        )
    }
}

@Composable
private fun CountdownEditorDialog(
    activity: MainActivity,
    initial: CountdownEventItem,
    onDismiss: () -> Unit,
    onSave: (CountdownEventItem) -> Unit,
) {
    var title by remember(initial) { mutableStateOf(initial.title) }
    var dateIso by remember(initial) { mutableStateOf(WebSceneStore.normalizeDateIso(initial.dateIso)) }
    var timeHm by remember(initial) { mutableStateOf(WebSceneStore.normalizeTimeHm(initial.timeHm)) }
    var colorHex by remember(initial) { mutableStateOf(WebSceneStore.normalizeColorHex(initial.colorHex)) }
    var repeatYearly by remember(initial) { mutableStateOf(initial.repeatYearly) }

    val dark = isSystemInDarkTheme()
    val chipBg = if (dark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)

    fun parseDateParts(): Triple<Int, Int, Int> {
        val m = Regex("""^(\d{4})-(\d{2})-(\d{2})$""").matchEntire(dateIso)
        return if (m != null) {
            Triple(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].toInt())
        } else {
            val c = Calendar.getInstance()
            Triple(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
        }
    }

    fun parseTimeParts(): Pair<Int, Int> {
        val m = Regex("""^(\d{2}):(\d{2})$""").matchEntire(timeHm)
        return if (m != null) m.groupValues[1].toInt() to m.groupValues[2].toInt() else 0 to 0
    }

    val (curY, curM, curD) = parseDateParts()
    val formattedDate = if (AppLang.isGerman()) {
        String.format(Locale.US, "%02d.%02d.%04d", curD, curM, curY)
    } else {
        dateIso
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(miuixShape(22.dp))
                .background(MiuixTheme.colorScheme.surface)
                .border(1.dp, MiuixTheme.colorScheme.dividerLine, miuixShape(22.dp))
                .padding(18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (initial.id.isBlank()) {
                    AppLang.t("Neuer Countdown", "New Countdown")
                } else {
                    AppLang.t("Countdown bearbeiten", "Edit Countdown")
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface,
            )

            TextField(
                value = title,
                onValueChange = { title = it.take(36) },
                label = AppLang.t("Name (z. B. Urlaub, Geburtstag)", "Title (e.g. Vacation, Birthday)"),
                modifier = Modifier.fillMaxWidth(),
            )

            // Date & Time Picker buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(chipBg)
                        .clickable {
                            val (y, mo, d) = parseDateParts()
                            DatePickerDialog(
                                activity,
                                { _, py, pm, pd ->
                                    dateIso = String.format(Locale.US, "%04d-%02d-%02d", py, pm + 1, pd)
                                },
                                y,
                                mo - 1,
                                d,
                            ).show()
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = AppLang.t("Zieldatum", "Target date"),
                        fontSize = 11.sp,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    Text(
                        text = formattedDate,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MiuixTheme.colorScheme.primary,
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(chipBg)
                        .clickable {
                            val (h, mn) = parseTimeParts()
                            TimePickerDialog(
                                activity,
                                { _, ph, pm ->
                                    timeHm = String.format(Locale.US, "%02d:%02d", ph, pm)
                                },
                                h,
                                mn,
                                true,
                            ).show()
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = AppLang.t("Uhrzeit", "Target time"),
                        fontSize = 11.sp,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    Text(
                        text = "$timeHm Uhr".takeIf { AppLang.isGerman() } ?: timeHm,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MiuixTheme.colorScheme.primary,
                    )
                }
            }

            // Quick time presets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (preset in listOf("00:00", "08:00", "12:00", "18:00", "20:00")) {
                    val active = timeHm == preset
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (active) MiuixTheme.colorScheme.primary.copy(alpha = 0.18f) else chipBg)
                            .border(
                                1.dp,
                                if (active) MiuixTheme.colorScheme.primary else Color.Transparent,
                                CircleShape,
                            )
                            .clickable { timeHm = preset }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = preset,
                            fontSize = 11.5.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (active) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            MiuixSwitchRow(
                title = AppLang.t("Jährlich wiederholen", "Repeat yearly"),
                summary = AppLang.t(
                    "Springt nach dem Termin automatisch auf das nächste Jahr (ideal für Geburtstage & Feiertage)",
                    "Automatically rolls over to next year once reached (great for birthdays & holidays)",
                ),
                checked = repeatYearly,
                onCheckedChange = { repeatYearly = it },
            )

            // Accent color picker
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = AppLang.t("Akzentfarbe", "Accent color"),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MiuixTheme.colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (hex in WebSceneStore.COUNTDOWN_COLORS) {
                        val selected = colorHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(parseHexColorSafe(hex))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) Color.White else Color.Black.copy(alpha = 0.25f),
                                    shape = CircleShape,
                                )
                                .clickable { colorHex = hex },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MiuixButton(
                    text = AppLang.t("Abbrechen", "Cancel"),
                    primary = false,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                MiuixButton(
                    text = AppLang.t("Speichern", "Save"),
                    primary = true,
                    onClick = {
                        onSave(
                            initial.copy(
                                title = title.trim().ifBlank { AppLang.t("Mein Countdown", "My Countdown") },
                                dateIso = dateIso,
                                timeHm = timeHm,
                                colorHex = colorHex,
                                repeatYearly = repeatYearly,
                            ),
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
