package com.newrearui.launcher.ui

import android.content.Context
import android.graphics.BitmapFactory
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
import com.newrearui.launcher.data.WebSceneItem
import com.newrearui.launcher.data.WebSceneStore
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
                        text = AppLang.t("Ausblenden", "Disable"),
                        primary = false,
                        onClick = { activity.setActiveWebScene(null) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            val activeScene = WebSceneStore.activeItem(webState)
            if (activeScene != null) {
                val currentPos = WebSceneStore.effectiveClockPos(webState, activeScene)
                ClockPositionGrid(
                    title = AppLang.t("Uhr & Datum Position („${activeScene.title}“)", "Clock & Date position (“${activeScene.title}”)"),
                    selected = currentPos,
                    showOff = true,
                    onSelect = { pos ->
                        activity.setWebSceneClockPos(activeScene.id, pos)
                    },
                )
                Text(
                    text = AppLang.t(
                        "Schrift, Farbe, Größe, Sekunden & Feinversatz kommen aus dem Uhr-Tab. Auf der Rückseite 0,45 s halten öffnet den Screen-Wechsler.",
                        "Font, color, size, seconds & fine offset come from the Clock tab. Hold 0.45s on the rear screen to open the screen switcher.",
                    ),
                    fontSize = 11.5.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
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
    var clockPos by remember(initial) { mutableStateOf(initial.clockPos) }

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

            ClockPositionGrid(
                title = AppLang.t("Uhr- & Datum-Position", "Clock & Date position"),
                selected = clockPos,
                showOff = true,
                onSelect = { clockPos = it },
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
                                    clockPos = clockPos,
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
            if (showOff) {
                val isOff = normalized == WebSceneItem.CLOCK_OFF
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isOff) accentBlue else idleBg)
                        .border(
                            1.dp,
                            if (isOff) accentBlue else if (dark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f),
                            CircleShape,
                        )
                        .clickable { onSelect(WebSceneItem.CLOCK_OFF) }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = AppLang.t("Aus", "Off"),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isOff) Color.White else MiuixTheme.colorScheme.onSurfaceVariantSummary,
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
