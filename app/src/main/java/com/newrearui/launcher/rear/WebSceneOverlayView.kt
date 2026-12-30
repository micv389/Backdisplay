package com.newrearui.launcher.rear

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.text.format.DateFormat
import android.view.MotionEvent
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import com.newrearui.launcher.Panel
import com.newrearui.launcher.data.AppLang
import com.newrearui.launcher.data.PanelConfig
import com.newrearui.launcher.data.WebSceneItem
import com.newrearui.launcher.data.XiaomiDevice
import com.newrearui.launcher.data.XiaomiRearModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Renders either a local HTTP/HTTPS dashboard URL or an offline HTML scene
 * (from Rueckdisplay-Mod) directly on the rear display AND inside the front
 * live preview, complete with a live Clock / Date / Battery HUD synced to
 * Backdisplay's Clock tab settings (font, color, 12h/24h, seconds, scale,
 * offsets, rotation, vertical layout, and per-scene clock position).
 */
class WebSceneOverlayView(
    context: Context,
    private val previewMode: Boolean = false,
) : FrameLayout(context) {

    private var webView: WebView? = null
    private val clockHud = ClockHudView(context)
    private var currentItem: WebSceneItem? = null
    private var currentClockPos: String = WebSceneItem.CLOCK_AUTO
    private var currentConfig: PanelConfig = PanelConfig.DEFAULT
    private var batteryPercent: Int = readInitialBattery(context)
    private var displayActive: Boolean = true
    private var hiddenBySystem: Boolean = false
    private var sceneHidesClock: Boolean = false
    private val deviceCutoutFraction: Float by lazy { resolveDeviceCutoutFraction(context) }

    private val handler = Handler(Looper.getMainLooper())
    private val reloadTask = object : Runnable {
        override fun run() {
            val item = currentItem ?: return
            if (!previewMode && item.reloadSec > 0 && displayActive && !hiddenBySystem && visibility == View.VISIBLE) {
                webView?.reload()
                handler.postDelayed(this, item.reloadSec * 1000L)
            }
        }
    }
    private val clockTickTask = object : Runnable {
        override fun run() {
            if (isClockActive()) {
                clockHud.invalidate()
                val delay = if (currentConfig.clockSeconds) 1_000L else 5_000L
                handler.postDelayed(this, delay)
            }
        }
    }

    init {
        setBackgroundColor(Color.BLACK)
        visibility = View.GONE
        addView(clockHud, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }

    private fun readInitialBattery(ctx: Context): Int = runCatching {
        val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.takeIf { it in 0..100 } ?: 85
    }.getOrDefault(85)

    fun hasActiveScene(): Boolean = currentItem != null

    fun isCurrentWebUrl(): Boolean = currentItem?.isWebUrl() == true

    fun canWebScrollVertically(direction: Int): Boolean = webView?.canScrollVertically(direction) == true

    fun invalidateClock() {
        clockHud.invalidate()
        val item = currentItem
        if (item != null && !item.isWebUrl()) {
            webView?.let { applyLocalSceneEnv(it) }
        }
    }

    fun applyConfig(config: PanelConfig) {
        currentConfig = config
        clockHud.invalidate()
        scheduleClockTick()
    }

    fun setBatteryPercent(percent: Int) {
        if (percent in 0..100 && batteryPercent != percent) {
            batteryPercent = percent
            clockHud.invalidate()
        }
    }

    fun applyScene(item: WebSceneItem?, clockPos: String = item?.clockPos ?: WebSceneItem.CLOCK_AUTO) {
        val sameUrl = item != null && currentItem?.url == item.url && webView != null
        val sameItem = item != null && currentItem == item && webView != null
        currentItem = item
        currentClockPos = clockPos
        sceneHidesClock = item?.id == "scene_countdown"
        handler.removeCallbacks(reloadTask)
        if (item == null) {
            visibility = View.GONE
            handler.removeCallbacks(clockTickTask)
            destroyWeb()
            return
        }
        updateVisibility()
        applySafeAreaPadding(item)
        if (!sameUrl) {
            val wv = ensureWebView()
            wv?.loadUrl(item.url)
        } else if (!sameItem) {
            webView?.let {
                if (item.isWebUrl()) applyWebOptimize(it, item) else applyLocalSceneEnv(it)
            }
        }
        clockHud.bringToFront()
        clockHud.invalidate()
        scheduleReload()
        scheduleClockTick()
    }

    fun setSystemHidden(hidden: Boolean) {
        if (hiddenBySystem == hidden) return
        hiddenBySystem = hidden
        updateVisibility()
        syncWebLifecycle()
    }

    fun setDisplayActive(active: Boolean) {
        if (displayActive == active) return
        displayActive = active
        syncWebLifecycle()
    }

    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean {
        // In front preview mode, never steal scroll/tap events from the settings list.
        return previewMode
    }

    private fun isClockActive(): Boolean =
        currentItem != null &&
            !sceneHidesClock &&
            displayActive &&
            !hiddenBySystem &&
            visibility == View.VISIBLE &&
            currentClockPos != WebSceneItem.CLOCK_OFF &&
            (currentConfig.infoClockOn || currentConfig.infoDateOn || currentConfig.infoBatteryOn(noReadout = true))

    private fun updateVisibility() {
        val shouldShow = currentItem != null && !hiddenBySystem
        visibility = if (shouldShow) View.VISIBLE else View.GONE
    }

    private fun syncWebLifecycle() {
        val running = currentItem != null && displayActive && !hiddenBySystem && visibility == View.VISIBLE
        if (running) {
            webView?.onResume()
            webView?.resumeTimers()
            scheduleReload()
            scheduleClockTick()
        } else {
            handler.removeCallbacks(reloadTask)
            handler.removeCallbacks(clockTickTask)
            webView?.onPause()
        }
    }

    private fun scheduleReload() {
        handler.removeCallbacks(reloadTask)
        val item = currentItem ?: return
        if (!previewMode && item.reloadSec > 0 && displayActive && !hiddenBySystem && visibility == View.VISIBLE) {
            handler.postDelayed(reloadTask, item.reloadSec * 1000L)
        }
    }

    private fun scheduleClockTick() {
        handler.removeCallbacks(clockTickTask)
        if (isClockActive()) {
            val delay = if (currentConfig.clockSeconds) 1_000L else 5_000L
            handler.postDelayed(clockTickTask, delay)
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        currentItem?.let {
            applySafeAreaPadding(it)
            if (!it.isWebUrl()) webView?.let { wv -> applyLocalSceneEnv(wv) }
        }
    }

    private fun resolveDeviceCutoutFraction(ctx: Context): Float {
        val geom = RearGeometry.of(ctx)
        val model = XiaomiDevice.current()
        // Use measured DisplayCutout / real rear display width when present; otherwise model-matched ratio.
        val raw = if (geom.widthPx > 0 && geom.cutoutPx > 0 && geom != RearGeometry.PRO17) {
            geom.cutoutPx.toFloat() / geom.widthPx.toFloat()
        } else {
            when (model) {
                XiaomiRearModel.XIAOMI_17_PRO_MAX,
                XiaomiRearModel.XIAOMI_18_PRO_MAX,
                -> Panel.CUTOUT_RIGHT.toFloat() / 976f
                else -> Panel.CUTOUT_RIGHT.toFloat() / Panel.WIDTH.toFloat()
            }
        }
        return raw.coerceIn(0.28f, 0.38f)
    }

    private fun applySafeAreaPadding(item: WebSceneItem) {
        val leftPad = if (item.safeArea && item.isWebUrl() && width > 0) {
            (deviceCutoutFraction * width).toInt()
        } else {
            0
        }
        webView?.let { wv ->
            val lp = (wv.layoutParams as? LayoutParams) ?: LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
            if (lp.leftMargin != leftPad) {
                lp.leftMargin = leftPad
                wv.layoutParams = lp
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun ensureWebView(): WebView? {
        webView?.let { return it }
        ensureProcessWebViewDataDir()
        val wv = runCatching { WebView(context) }.getOrNull() ?: return null
        wv.apply {
            setBackgroundColor(Color.BLACK)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            // Suppress Chrome's text-selection/context popup so holding opens our rear screen switcher cleanly.
            isLongClickable = false
            setOnLongClickListener { true }
            if (previewMode) {
                isClickable = false
                isFocusable = false
            }
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                useWideViewPort = true
                loadWithOverviewMode = true
                builtInZoomControls = false
                displayZoomControls = false
                mediaPlaybackRequiresUserGesture = false
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                cacheMode = WebSettings.LOAD_DEFAULT
            }
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    val item = currentItem ?: return
                    if (view != null) {
                        if (item.isWebUrl()) {
                            applyWebOptimize(view, item)
                        } else {
                            applyLocalSceneEnv(view)
                        }
                    }
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?,
                ) {
                    super.onReceivedError(view, request, error)
                }
            }
        }
        // Insert WebView below clockHud so the clock & date always render cleanly on top.
        addView(wv, 0, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        webView = wv
        currentItem?.let { applySafeAreaPadding(it) }
        return wv
    }

    companion object {
        private val dataDirConfigured = java.util.concurrent.atomic.AtomicBoolean(false)

        internal fun ensureProcessWebViewDataDir() {
            if (!dataDirConfigured.compareAndSet(false, true)) return
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                val proc = android.app.Application.getProcessName().orEmpty()
                val colon = proc.indexOf(':')
                if (colon >= 0 && colon + 1 < proc.length) {
                    val suffix = proc.substring(colon + 1)
                        .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                        .ifEmpty { "secondary" }
                    runCatching { WebView.setDataDirectorySuffix(suffix) }
                }
            }
        }
    }

    /**
     * Injects device-matched camera cutout safe-area & active UI language into offline HTML scenes
     * (adapts cleanly to Xiaomi 17 Pro, 17 Pro Max, 18 Pro, 18 Pro Max and the front preview)
     * and respects `<meta name="uhr" content="aus">` so built-in UI scenes don't get double-clocked.
     */
    private fun applyLocalSceneEnv(v: WebView) {
        val cutoutPctVal = ((deviceCutoutFraction * 100f) + 1.0f).coerceIn(30.5f, 36.5f)
        val cutoutCss = String.format(Locale.US, "%.1f%%", cutoutPctVal)
        val lang = if (AppLang.isGerman()) "de" else "en"
        val model = XiaomiDevice.current().name
        val js = """
            (function(){
              try {
                var root = document.documentElement;
                root.style.setProperty('--bd-cutout-pct', '$cutoutCss');
                root.style.setProperty('--bd-lang', '$lang');
                root.dataset.bdModel = '$model';
                if (typeof window.__bdApplyEnv === 'function') {
                  window.__bdApplyEnv({ cutoutPct: '$cutoutCss', lang: '$lang', model: '$model' });
                }
                var m = document.querySelector('meta[name="uhr"]');
                return m ? (m.getAttribute('content') || '').trim().toLowerCase() : '';
              } catch(e) { return ''; }
            })();
        """.trimIndent()
        v.evaluateJavascript(js) { raw ->
            val metaVal = raw?.trim()?.trim('"')?.lowercase().orEmpty()
            val hide = metaVal == "aus" || metaVal == "off" || currentItem?.id == "scene_countdown"
            if (hide != sceneHidesClock) {
                sceneHidesClock = hide
                clockHud.invalidate()
                scheduleClockTick()
            }
        }
    }

    private fun applyWebOptimize(v: WebView, item: WebSceneItem) {
        if (!item.isWebUrl()) return
        val opt = item.optMode
        val reqScale = item.scale
        val js = """
            (function(){
              try {
                var opt = '$opt';
                var req = $reqScale;
                var html = document.documentElement;
                var rawW = window.innerWidth || html.clientWidth || 360;
                var targetW = 415;
                var z = 1;
                if (req <= 0) {
                  if (rawW > 0 && rawW < targetW) {
                    z = Math.max(0.32, Math.min(1.0, rawW / targetW));
                  }
                } else {
                  z = req / 100.0;
                }
                if (opt !== 'off' || req > 0) {
                  html.style.zoom = String(Math.round(z * 1000) / 1000);
                }
                var st = document.getElementById('__bd_opt_css');
                if (!st) {
                  st = document.createElement('style');
                  st.id = '__bd_opt_css';
                  (document.head || html).appendChild(st);
                }
                var css = '';
                if (opt !== 'off') {
                  css += 'html,body{max-width:100%!important;overflow-x:hidden!important;scrollbar-width:none!important;}';
                  css += '::-webkit-scrollbar{display:none!important;width:0!important;height:0!important;}';
                  css += 'body{padding:6px!important;}';
                }
                if (opt === 'focus') {
                  css += 'header,.header,.app-header,.topbar,.navbar,nav,footer,.footer,.app-footer{display:none!important;}';
                }
                st.textContent = css;
              } catch(e) {}
            })();
        """.trimIndent()
        v.evaluateJavascript(js, null)
    }

    fun destroyWeb() {
        handler.removeCallbacks(reloadTask)
        handler.removeCallbacks(clockTickTask)
        webView?.let { wv ->
            runCatching {
                wv.stopLoading()
                removeView(wv)
                wv.destroy()
            }
        }
        webView = null
    }

    /**
     * Lightweight transparent HUD rendering Clock, Date & Battery over any HTML/Web scene,
     * staying in lock-step with Backdisplay's Clock tab configuration.
     */
    private inner class ClockHudView(context: Context) : View(context) {
        private val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
        }
        private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
        }
        private val battStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
        }
        private val battFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
        private val battRect = RectF()
        private val customClockArea = RectF()
        private val hyperOsClockFaces = HyperOsClockFaces()
        private val nowCal = Calendar.getInstance()
        private val nowDate = Date()
        private var cachedLoc: Locale? = null
        private var fmtH12: SimpleDateFormat? = null
        private var fmtH24: SimpleDateFormat? = null
        private var fmtMin: SimpleDateFormat? = null
        private var fmtSec: SimpleDateFormat? = null
        private var fmt12: SimpleDateFormat? = null
        private var fmt12Sec: SimpleDateFormat? = null
        private var fmt24: SimpleDateFormat? = null
        private var fmt24Sec: SimpleDateFormat? = null
        private val fmtAmPm = SimpleDateFormat("a", Locale.US)
        private var fmtDate: SimpleDateFormat? = null

        private fun ensureFormatters(loc: Locale, german: Boolean) {
            if (cachedLoc == loc && fmtDate != null) return
            cachedLoc = loc
            fmtH12 = SimpleDateFormat("h", loc)
            fmtH24 = SimpleDateFormat("HH", loc)
            fmtMin = SimpleDateFormat("mm", loc)
            fmtSec = SimpleDateFormat("ss", loc)
            fmt12 = SimpleDateFormat("h:mm", loc)
            fmt12Sec = SimpleDateFormat("h:mm:ss", loc)
            fmt24 = SimpleDateFormat("HH:mm", loc)
            fmt24Sec = SimpleDateFormat("HH:mm:ss", loc)
            fmtDate = SimpleDateFormat(if (german) "EEE, d. MMM" else "EEE, MMM d", loc)
        }

        init {
            isClickable = false
            isFocusable = false
        }

        override fun onDraw(canvas: Canvas) {
            if (currentItem == null || sceneHidesClock || currentClockPos == WebSceneItem.CLOCK_OFF) return
            val w = width.toFloat()
            val h = height.toFloat()
            if (w <= 0f || h <= 0f) return

            val cfg = currentConfig
            val showClock = cfg.infoClockOn
            val showDate = cfg.infoDateOn
            val showBattery = cfg.infoBatteryOn(noReadout = true)
            if (!showClock && !showDate && !showBattery) return

            val sx = w / Panel.WIDTH.toFloat()
            val sy = h / Panel.HEIGHT.toFloat()
            val s = minOf(sx, sy)
            val safeLeft = w * deviceCutoutFraction
            val usableW = (w - safeLeft).coerceAtLeast(1f)
            val edgeMargin = 26f * sx

            val pos = currentClockPos
            val horizMode = when (pos) {
                WebSceneItem.CLOCK_TOP_LEFT, WebSceneItem.CLOCK_CENTER_LEFT, WebSceneItem.CLOCK_BOTTOM_LEFT -> -1
                WebSceneItem.CLOCK_TOP_RIGHT, WebSceneItem.CLOCK_CENTER_RIGHT, WebSceneItem.CLOCK_BOTTOM_RIGHT -> 1
                else -> 0
            }
            val vertMode = when (pos) {
                WebSceneItem.CLOCK_TOP_LEFT, WebSceneItem.CLOCK_TOP, WebSceneItem.CLOCK_TOP_RIGHT -> -1
                WebSceneItem.CLOCK_BOTTOM_LEFT, WebSceneItem.CLOCK_BOTTOM, WebSceneItem.CLOCK_BOTTOM_RIGHT -> 1
                else -> 0
            }

            val anchorAlign = when (horizMode) {
                -1 -> Paint.Align.LEFT
                1 -> Paint.Align.RIGHT
                else -> Paint.Align.CENTER
            }
            val baseX = when (horizMode) {
                -1 -> safeLeft + edgeMargin
                1 -> w - edgeMargin
                else -> safeLeft + usableW * 0.5f
            }
            val baseCy = when (vertMode) {
                -1 -> h * 0.20f
                1 -> h * 0.80f
                else -> h * 0.48f
            }
            // Subtract the global quick-position preset reference so clockOffsetX/Y fine-tune cleanly
            // without double-shifting when sharing offsets with the standard Clock screen.
            val dpToPanel = PanelConfig.PANEL_DP
            val presetRefX = when (horizMode) {
                -1 -> -52f
                1 -> 52f
                else -> 0f
            }
            val presetRefY = when (vertMode) {
                -1 -> -58f
                1 -> 58f
                else -> 0f
            }
            val fineClockX = (cfg.clockOffsetX - presetRefX) * dpToPanel
            val fineClockY = (cfg.clockOffsetY - presetRefY) * dpToPanel

            val face = PanelType.face(resources, cfg.theme, cfg.font)
            nowDate.time = System.currentTimeMillis()
            val isGerman = AppLang.isGerman()
            val loc = if (isGerman) Locale.GERMANY else Locale.US
            ensureFormatters(loc, isGerman)
            val is12h = cfg.twelveHour(DateFormat.is24HourFormat(context))

            // ── 1. Clock (supports ALL 9 HyperOS clock faces + Digital) ──────
            var clockBottomY = baseCy
            var clockTopY = baseCy
            if (showClock) {
                val scale = cfg.clockScale.coerceIn(PanelConfig.ELEMENT_SCALE_MIN, PanelConfig.ELEMENT_SCALE_MAX)
                val useHyperOsFace = hyperOsClockFaces.isCustomFace(cfg.clockFace)
                if (useHyperOsFace) {
                    nowCal.timeInMillis = nowDate.time
                    val panelUsableW = (Panel.WIDTH - Panel.CUTOUT_RIGHT).toFloat()
                    val panelDefaultCx = Panel.CUTOUT_RIGHT + panelUsableW * 0.5f
                    val gridShiftX = when (horizMode) {
                        -1 -> -panelUsableW * 0.20f
                        1 -> panelUsableW * 0.20f
                        else -> 0f
                    }
                    val gridShiftY = when (vertMode) {
                        -1 -> -Panel.HEIGHT * 0.22f
                        1 -> Panel.HEIGHT * 0.22f
                        else -> 0f
                    }
                    val cornerScale = if (horizMode != 0 || vertMode != 0) 0.78f else 1f
                    val effScale = scale * cornerScale
                    val pivotX = panelDefaultCx + gridShiftX + fineClockX
                    val pivotY = Panel.HEIGHT * 0.50f + gridShiftY + fineClockY

                    customClockArea.set(
                        Panel.CUTOUT_RIGHT + 14f,
                        54f,
                        Panel.WIDTH - 16f,
                        Panel.HEIGHT - 36f,
                    )

                    canvas.save()
                    canvas.scale(sx, sy)
                    canvas.translate(gridShiftX + fineClockX, gridShiftY + fineClockY)
                    if (kotlin.math.abs(effScale - 1f) > 0.005f) {
                        canvas.scale(effScale, effScale, panelDefaultCx, Panel.HEIGHT * 0.50f)
                    }
                    if (kotlin.math.abs(cfg.clockRotation) > 0.1f) {
                        canvas.rotate(cfg.clockRotation, panelDefaultCx, Panel.HEIGHT * 0.50f)
                    }
                    hyperOsClockFaces.draw(
                        canvas = canvas,
                        faceId = cfg.clockFace,
                        now = nowCal,
                        area = customClockArea,
                        cx = panelDefaultCx,
                        ink = cfg.infoClockTint,
                        config = cfg,
                        typeface = face.typeface(700),
                        twelveHour = is12h,
                        secondsAlpha = if (cfg.clockSeconds) 1f else 0f,
                        aodBlend = 0f,
                        alpha = 1f,
                        glassClock = false,
                        drawSdf = { _, _, _, _, _ -> false },
                        drawGlassPill = { _, _, _, _ -> false },
                    )
                    canvas.restore()
                    val halfH = 128f * effScale * sy
                    clockTopY = pivotY * sy - halfH
                    clockBottomY = pivotY * sy + halfH
                } else {
                    face.set(timePaint, 700)
                    timePaint.color = cfg.infoClockTint
                    timePaint.textAlign = anchorAlign
                    timePaint.setShadowLayer(12f * s, 0f, 3f * s, 0xCC000000.toInt())

                    val cx = (if (cfg.clockVertical && horizMode == 0) safeLeft + usableW * cfg.verticalClockX.coerceIn(0.15f, 0.85f) else baseX) +
                        fineClockX * sx
                    val cy = baseCy + fineClockY * sy

                    canvas.save()
                    if (kotlin.math.abs(cfg.clockRotation) > 0.1f) {
                        canvas.rotate(cfg.clockRotation, cx, cy)
                    }
                    if (cfg.clockVertical) {
                        val hh = (if (is12h) fmtH12 else fmtH24)!!.format(nowDate)
                        val mm = fmtMin!!.format(nowDate)
                        val cornerFactor = if (horizMode != 0 || vertMode != 0) 0.84f else 1f
                        val textSz = 112f * s * face.scale * scale * cornerFactor
                        timePaint.textSize = textSz
                        val lineGap = textSz * 0.92f
                        val y1 = cy - lineGap * 0.12f
                        val y2 = y1 + lineGap
                        canvas.drawText(hh, cx, y1, timePaint)
                        canvas.drawText(mm, cx, y2, timePaint)
                        if (cfg.clockSeconds) {
                            timePaint.textSize = textSz * 0.44f
                            canvas.drawText(fmtSec!!.format(nowDate), cx, y2 + textSz * 0.50f, timePaint)
                            clockBottomY = y2 + textSz * 0.62f
                        } else {
                            clockBottomY = y2 + textSz * 0.14f
                        }
                        clockTopY = y1 - textSz * 0.82f
                    } else {
                        val timeFmt = when {
                            is12h && cfg.clockSeconds -> fmt12Sec
                            is12h -> fmt12
                            cfg.clockSeconds -> fmt24Sec
                            else -> fmt24
                        }!!
                        val timeText = timeFmt.format(nowDate)
                        val cornerFactor = if (horizMode != 0) 0.78f else 1f
                        val baseSz = (if (cfg.clockSeconds) 96f else 128f) * cornerFactor
                        var textSz = baseSz * s * face.scale * scale
                        timePaint.textSize = textSz
                        val maxW = if (horizMode == 0) usableW * 0.90f else (usableW - edgeMargin * 2f) * 0.92f
                        val measured = timePaint.measureText(timeText)
                        if (measured > maxW && measured > 1f) {
                            textSz *= (maxW / measured)
                            timePaint.textSize = textSz
                        }
                        val fm = timePaint.fontMetrics
                        val baseline = cy - (fm.ascent + fm.descent) * 0.5f
                        val drawText = if (is12h) "$timeText ${fmtAmPm.format(nowDate)}" else timeText
                        if (is12h) {
                            val fullMeasured = timePaint.measureText(drawText)
                            if (fullMeasured > maxW && fullMeasured > 1f) {
                                textSz *= (maxW / fullMeasured)
                                timePaint.textSize = textSz
                            }
                        }
                        canvas.drawText(drawText, cx, baseline, timePaint)
                        clockTopY = baseline + fm.ascent
                        clockBottomY = baseline + fm.descent
                    }
                    canvas.restore()
                }
            }

            // ── 2. Date ──────────────────────────────────────────────────────
            if (showDate && cfg.clockFace != PanelConfig.FACE_SPLIT && cfg.clockFace != PanelConfig.FACE_CORNER) {
                face.set(subPaint, 600)
                subPaint.color = cfg.infoDateTint
                subPaint.textAlign = anchorAlign
                subPaint.setShadowLayer(9f * s, 0f, 2f * s, 0xCC000000.toInt())
                val dScale = cfg.dateScale.coerceIn(0.65f, 2.0f)
                val dateSz = 30f * s * face.scale * dScale
                subPaint.textSize = dateSz
                val dateText = fmtDate!!.format(nowDate)
                val defaultDateY = when (vertMode) {
                    1 -> clockTopY - 20f * s
                    else -> clockBottomY + dateSz * 1.15f
                }.coerceIn(dateSz + 14f * s, h - 18f * s)
                val dx = baseX + cfg.dateOffsetX * dpToPanel * sx
                val dy = defaultDateY + cfg.dateOffsetY * dpToPanel * sy
                canvas.save()
                if (kotlin.math.abs(cfg.dateRotation) > 0.1f) {
                    canvas.rotate(cfg.dateRotation, dx, dy)
                }
                canvas.drawText(dateText, dx, dy, subPaint)
                canvas.restore()
            }

            // ── 3. Battery ───────────────────────────────────────────────────
            if (showBattery) {
                val bScale = cfg.batteryScale.coerceIn(0.65f, 2.0f)
                val defaultBx = if (vertMode == -1 && horizMode == 1) safeLeft + 112f * s else w - 92f * s
                val bx = defaultBx + cfg.batteryOffsetX * dpToPanel * sx
                val by = (44f * s) + cfg.batteryOffsetY * dpToPanel * sy
                val bw = 54f * s * bScale
                val bh = 26f * s * bScale
                val tint = cfg.infoBatteryTint
                canvas.save()
                if (kotlin.math.abs(cfg.batteryRotation) > 0.1f) {
                    canvas.rotate(cfg.batteryRotation, bx, by)
                }
                battStroke.color = tint
                battStroke.strokeWidth = 2.6f * s
                battStroke.setShadowLayer(6f * s, 0f, 1.5f * s, 0xCC000000.toInt())
                battRect.set(bx - bw * 0.5f, by - bh * 0.5f, bx + bw * 0.5f, by + bh * 0.5f)
                canvas.drawRoundRect(battRect, 6f * s, 6f * s, battStroke)
                // Battery cap
                battFill.color = tint
                battFill.setShadowLayer(6f * s, 0f, 1.5f * s, 0xCC000000.toInt())
                canvas.drawRoundRect(
                    battRect.right + 2f * s,
                    by - bh * 0.22f,
                    battRect.right + 6f * s,
                    by + bh * 0.22f,
                    2f * s,
                    2f * s,
                    battFill,
                )
                // Fill level
                val frac = (batteryPercent / 100f).coerceIn(0.05f, 1f)
                val pad = 4f * s
                val fillW = (bw - pad * 2f) * frac
                canvas.drawRoundRect(
                    battRect.left + pad,
                    battRect.top + pad,
                    battRect.left + pad + fillW,
                    battRect.bottom - pad,
                    3f * s,
                    3f * s,
                    battFill,
                )
                // Percentage text next to battery
                face.set(subPaint, 600)
                subPaint.color = tint
                subPaint.textSize = 22f * s * face.scale * cfg.batteryPctScale.coerceIn(0.65f, 2.0f)
                subPaint.textAlign = Paint.Align.RIGHT
                subPaint.setShadowLayer(8f * s, 0f, 2f * s, 0xCC000000.toInt())
                canvas.drawText(
                    "$batteryPercent%",
                    battRect.left - 10f * s + cfg.batteryPctOffsetX * dpToPanel * sx,
                    by + subPaint.textSize * 0.34f + cfg.batteryPctOffsetY * dpToPanel * sy,
                    subPaint,
                )
                subPaint.textAlign = Paint.Align.CENTER
                canvas.restore()
            }
        }
    }
}
