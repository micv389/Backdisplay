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
    private var currentCountdownsJson: String = ""
    private val deviceCutoutFraction: Float by lazy { RearGeometry.cutoutFraction(context) }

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

    fun applyScene(
        item: WebSceneItem?,
        clockPos: String = item?.clockPos ?: WebSceneItem.CLOCK_AUTO,
        countdownsJson: String = currentCountdownsJson,
    ) {
        val sameUrl = item != null && currentItem?.url == item.url && webView != null
        val sameItem = item != null && currentItem == item && webView != null
        val countdownsChanged = countdownsJson != currentCountdownsJson
        currentItem = item
        currentClockPos = clockPos
        currentCountdownsJson = countdownsJson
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
        } else if (!sameItem || countdownsChanged) {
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
        val quotedEvents = org.json.JSONObject.quote(currentCountdownsJson)
        val js = """
            (function(){
              try {
                var root = document.documentElement;
                root.style.setProperty('--bd-cutout-pct', '$cutoutCss');
                root.style.setProperty('--bd-lang', '$lang');
                root.dataset.bdModel = '$model';
                var evs = null;
                try {
                  var rawEv = $quotedEvents;
                  if (rawEv) evs = JSON.parse(rawEv);
                } catch(_) {}
                if (typeof window.__bdApplyEnv === 'function') {
                  var env = { cutoutPct: '$cutoutCss', lang: '$lang', model: '$model' };
                  if (Array.isArray(evs)) env.events = evs;
                  window.__bdApplyEnv(env);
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

        private val textBounds = android.graphics.Rect()
        private val customBandBox = RectF()

        override fun onDraw(canvas: Canvas) {
            if (currentItem == null || sceneHidesClock || currentClockPos == WebSceneItem.CLOCK_OFF) return
            val w = width.toFloat()
            val h = height.toFloat()
            if (w <= 0f || h <= 0f) return

            val cfg = currentConfig
            val showClock = cfg.infoClockOn
            val showDate = cfg.infoDateOn && cfg.clockFace != PanelConfig.FACE_SPLIT && cfg.clockFace != PanelConfig.FACE_CORNER
            val showBattery = cfg.infoBatteryOn(noReadout = true)
            if (!showClock && !showDate && !showBattery) return

            // Render in the EXACT same 904x572 panel-unit coordinate space as RearDialView
            // so Main Screen "Clock" and ALL HTML/Web scenes match pixel-for-pixel.
            val sx = w / Panel.WIDTH.toFloat()
            val sy = h / Panel.HEIGHT.toFloat()
            val pw = Panel.WIDTH.toFloat()
            val ph = Panel.HEIGHT.toFloat()
            val cutoutU = (pw * deviceCutoutFraction).coerceIn(250f, 330f)
            val safeArea = ClockAnchorLayout.Box(
                left = cutoutU + 20f,
                top = 20f,
                right = pw - 20f,
                bottom = ph - 20f,
            )
            val dpToPanel = PanelConfig.PANEL_DP
            val face = PanelType.face(resources, cfg.theme, cfg.font)
            nowDate.time = System.currentTimeMillis()
            val isGerman = AppLang.isGerman()
            val loc = if (isGerman) Locale.GERMANY else Locale.US
            ensureFormatters(loc, isGerman)
            val is12h = cfg.twelveHour(DateFormat.is24HourFormat(context))

            val clockAnchor = cfg.clockAnchor
            val fineClockDx = cfg.clockOffsetX.coerceIn(PanelConfig.CLOCK_OFFSET_X_MIN, PanelConfig.CLOCK_OFFSET_X_MAX) * dpToPanel
            val fineClockDy = cfg.clockOffsetY.coerceIn(PanelConfig.CLOCK_OFFSET_Y_MIN, PanelConfig.CLOCK_OFFSET_Y_MAX) * dpToPanel

            canvas.save()
            canvas.scale(sx, sy)
            try {
                // ── 1. Clock (ALL 9 HyperOS faces + Digital, bounds-clamped via ClockAnchorLayout) ──
                var finalClockBox: ClockAnchorLayout.Box? = null
                if (showClock) {
                    val scale = cfg.clockScale.coerceIn(PanelConfig.ELEMENT_SCALE_MIN, PanelConfig.ELEMENT_SCALE_MAX)
                    val rotDeg = cfg.clockRotation.coerceIn(-PanelConfig.ELEMENT_ROTATION_MAX, PanelConfig.ELEMENT_ROTATION_MAX)
                    val defaultCx = safeArea.centerX
                    val defaultCy = safeArea.centerY
                    val useHyperOsFace = hyperOsClockFaces.isCustomFace(cfg.clockFace)

                    val dateFollows = showDate && cfg.dateAnchor == PanelConfig.ANCHOR_FOLLOW_CLOCK
                    val dateReserveH = if (dateFollows) (30f * face.scale * cfg.dateScale.coerceIn(0.65f, 2.0f) + 22f) else 0f
                    val clockSafe = ClockAnchorLayout.reserveDateSpace(safeArea, clockAnchor, dateReserveH)

                    if (useHyperOsFace) {
                        nowCal.timeInMillis = nowDate.time
                        customClockArea.set(safeArea.left, 72f, safeArea.right, ph - 64f)
                        hyperOsClockFaces.aodBand(cfg.clockFace, defaultCx, customClockArea, customBandBox)
                        val rawBox = if (!customBandBox.isEmpty) {
                            ClockAnchorLayout.Box(customBandBox.left, customBandBox.top, customBandBox.right, customBandBox.bottom)
                        } else {
                            ClockAnchorLayout.Box(defaultCx - 170f, defaultCy - 110f, defaultCx + 170f, defaultCy + 110f)
                        }
                        val pivotX = rawBox.centerX
                        val pivotY = rawBox.centerY
                        var effScale = scale
                        var scaledBox = ClockAnchorLayout.scaleRotateBox(
                            rawBox.left, rawBox.top, rawBox.right, rawBox.bottom,
                            pivotX, pivotY, effScale, rotDeg,
                        )
                        val fitFactor = ClockAnchorLayout.fitScale(scaledBox, clockSafe, minFactor = 0.65f)
                        if (fitFactor < 0.995f) {
                            effScale *= fitFactor
                            scaledBox = ClockAnchorLayout.scaleRotateBox(
                                rawBox.left, rawBox.top, rawBox.right, rawBox.bottom,
                                pivotX, pivotY, effScale, rotDeg,
                            )
                        }
                        val place = ClockAnchorLayout.resolveAnchor(scaledBox, clockSafe, clockAnchor, fineClockDx, fineClockDy)
                        finalClockBox = place.box

                        canvas.save()
                        canvas.translate(place.dx, place.dy)
                        if (kotlin.math.abs(effScale - 1f) > 0.005f) canvas.scale(effScale, effScale, pivotX, pivotY)
                        if (kotlin.math.abs(rotDeg) > 0.1f) canvas.rotate(rotDeg, pivotX, pivotY)
                        hyperOsClockFaces.draw(
                            canvas = canvas,
                            faceId = cfg.clockFace,
                            now = nowCal,
                            area = customClockArea,
                            cx = defaultCx,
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
                    } else {
                        face.set(timePaint, 700)
                        timePaint.color = cfg.infoClockTint
                        timePaint.textAlign = Paint.Align.CENTER
                        timePaint.setShadowLayer(12f, 0f, 3f, 0xCC000000.toInt())

                        if (cfg.clockVertical) {
                            val hh = (if (is12h) fmtH12 else fmtH24)!!.format(nowDate)
                            val mm = fmtMin!!.format(nowDate)
                            val ss = if (cfg.clockSeconds) fmtSec!!.format(nowDate) else ""
                            val textSz = 112f * face.scale
                            timePaint.textSize = textSz
                            val w1 = timePaint.measureText(hh)
                            val w2 = timePaint.measureText(mm)
                            val lineGap = textSz * 0.92f
                            val y1 = defaultCy - lineGap * 0.12f
                            val y2 = y1 + lineGap
                            val halfW = maxOf(w1, w2) * 0.52f
                            val rawTop = y1 - textSz * 0.78f
                            val rawBot = if (cfg.clockSeconds) y2 + textSz * 0.58f else y2 + textSz * 0.10f
                            val pivotX = defaultCx
                            val pivotY = (rawTop + rawBot) * 0.5f
                            var effScale = scale
                            var scaledBox = ClockAnchorLayout.scaleRotateBox(
                                defaultCx - halfW, rawTop, defaultCx + halfW, rawBot,
                                pivotX, pivotY, effScale, rotDeg,
                            )
                            val fitF = ClockAnchorLayout.fitScale(scaledBox, clockSafe, minFactor = 0.65f)
                            if (fitF < 0.995f) {
                                effScale *= fitF
                                scaledBox = ClockAnchorLayout.scaleRotateBox(
                                    defaultCx - halfW, rawTop, defaultCx + halfW, rawBot,
                                    pivotX, pivotY, effScale, rotDeg,
                                )
                            }
                            val place = ClockAnchorLayout.resolveAnchor(scaledBox, clockSafe, clockAnchor, fineClockDx, fineClockDy)
                            finalClockBox = place.box

                            canvas.save()
                            canvas.translate(place.dx, place.dy)
                            if (kotlin.math.abs(effScale - 1f) > 0.005f) canvas.scale(effScale, effScale, pivotX, pivotY)
                            if (kotlin.math.abs(rotDeg) > 0.1f) canvas.rotate(rotDeg, pivotX, pivotY)
                            canvas.drawText(hh, defaultCx, y1, timePaint)
                            canvas.drawText(mm, defaultCx, y2, timePaint)
                            if (cfg.clockSeconds) {
                                timePaint.textSize = textSz * 0.44f
                                canvas.drawText(ss, defaultCx, y2 + textSz * 0.50f, timePaint)
                            }
                            canvas.restore()
                        } else {
                            val timeFmt = when {
                                is12h && cfg.clockSeconds -> fmt12Sec
                                is12h -> fmt12
                                cfg.clockSeconds -> fmt24Sec
                                else -> fmt24
                            }!!
                            val timeText = timeFmt.format(nowDate)
                            val drawText = if (is12h) "$timeText ${fmtAmPm.format(nowDate)}" else timeText
                            var textSz = (if (cfg.clockSeconds) 96f else 124f) * face.scale
                            timePaint.textSize = textSz
                            val maxW = safeArea.width * 0.96f
                            val measured = timePaint.measureText(drawText)
                            if (measured > maxW && measured > 1f) {
                                textSz *= (maxW / measured)
                                timePaint.textSize = textSz
                            }
                            timePaint.getTextBounds(drawText, 0, drawText.length, textBounds)
                            val fm = timePaint.fontMetrics
                            val baseline = defaultCy - (fm.ascent + fm.descent) * 0.5f
                            val halfW = (timePaint.measureText(drawText) * 0.5f).coerceAtLeast(textBounds.width() * 0.5f)
                            val rawTop = baseline + textBounds.top
                            val rawBot = baseline + textBounds.bottom
                            val pivotX = defaultCx
                            val pivotY = (rawTop + rawBot) * 0.5f
                            val scaledBox = ClockAnchorLayout.scaleRotateBox(
                                defaultCx - halfW, rawTop, defaultCx + halfW, rawBot,
                                pivotX, pivotY, scale, rotDeg,
                            )
                            val place = ClockAnchorLayout.resolveAnchor(scaledBox, clockSafe, clockAnchor, fineClockDx, fineClockDy)
                            finalClockBox = place.box

                            canvas.save()
                            canvas.translate(place.dx, place.dy)
                            if (kotlin.math.abs(scale - 1f) > 0.005f) canvas.scale(scale, scale, pivotX, pivotY)
                            if (kotlin.math.abs(rotDeg) > 0.1f) canvas.rotate(rotDeg, pivotX, pivotY)
                            canvas.drawText(drawText, defaultCx, baseline, timePaint)
                            canvas.restore()
                        }
                    }
                }

                // ── 2. Date (follows Clock cleanly OR independent 3x3 corner, always clamped!) ──
                if (showDate) {
                    face.set(subPaint, 600)
                    subPaint.color = cfg.infoDateTint
                    subPaint.textAlign = Paint.Align.CENTER
                    subPaint.setShadowLayer(9f, 0f, 2f, 0xCC000000.toInt())
                    val dScale = cfg.dateScale.coerceIn(PanelConfig.ELEMENT_SCALE_MIN, PanelConfig.ELEMENT_SCALE_MAX)
                    val dRot = cfg.dateRotation.coerceIn(-PanelConfig.ELEMENT_ROTATION_MAX, PanelConfig.ELEMENT_ROTATION_MAX)
                    val fineDateDx = cfg.dateOffsetX.coerceIn(PanelConfig.DATE_OFFSET_X_MIN, PanelConfig.DATE_OFFSET_X_MAX) * dpToPanel
                    val fineDateDy = cfg.dateOffsetY.coerceIn(PanelConfig.DATE_OFFSET_Y_MIN, PanelConfig.DATE_OFFSET_Y_MAX) * dpToPanel

                    val dateSz = 30f * face.scale
                    subPaint.textSize = dateSz
                    val dateText = fmtDate!!.format(nowDate)
                    subPaint.getTextBounds(dateText, 0, dateText.length, textBounds)
                    val baseCx = safeArea.centerX
                    val baseY = safeArea.centerY
                    val halfW = (subPaint.measureText(dateText) * 0.5f).coerceAtLeast(textBounds.width() * 0.5f)
                    val rawTop = baseY + textBounds.top
                    val rawBot = baseY + textBounds.bottom
                    val pivotX = baseCx
                    val pivotY = (rawTop + rawBot) * 0.5f

                    val scaledDateBox = ClockAnchorLayout.scaleRotateBox(
                        baseCx - halfW, rawTop, baseCx + halfW, rawBot,
                        pivotX, pivotY, dScale, dRot,
                    )
                    val datePlace = if (cfg.dateAnchor == PanelConfig.ANCHOR_FOLLOW_CLOCK && finalClockBox != null) {
                        ClockAnchorLayout.resolveDateFollowingClock(
                            scaledDateBox = scaledDateBox,
                            finalClockBox = finalClockBox,
                            safeArea = safeArea,
                            clockAnchor = clockAnchor,
                            fineDx = fineDateDx,
                            fineDy = fineDateDy,
                            gap = 16f,
                        )
                    } else {
                        val effAnchor = if (cfg.dateAnchor == PanelConfig.ANCHOR_FOLLOW_CLOCK) PanelConfig.ANCHOR_CENTER else cfg.dateAnchor
                        ClockAnchorLayout.resolveAnchor(
                            scaledBox = scaledDateBox,
                            safeArea = safeArea,
                            anchor = effAnchor,
                            fineDx = fineDateDx,
                            fineDy = fineDateDy,
                        )
                    }

                    canvas.save()
                    canvas.translate(datePlace.dx, datePlace.dy)
                    if (kotlin.math.abs(dScale - 1f) > 0.005f) canvas.scale(dScale, dScale, pivotX, pivotY)
                    if (kotlin.math.abs(dRot) > 0.1f) canvas.rotate(dRot, pivotX, pivotY)
                    canvas.drawText(dateText, baseCx, baseY, subPaint)
                    canvas.restore()
                }

                // ── 3. Battery (clamped inside safeArea; dodges top-right when Clock is top-right) ──
                if (showBattery) {
                    val bScale = cfg.batteryScale.coerceIn(PanelConfig.ELEMENT_SCALE_MIN, PanelConfig.ELEMENT_SCALE_MAX)
                    val hMode = ClockAnchorLayout.horizMode(clockAnchor)
                    val vMode = ClockAnchorLayout.vertMode(clockAnchor)
                    val defaultBx = if (vMode == -1 && hMode == 1) safeArea.left + 86f else safeArea.right - 36f
                    val defaultBy = safeArea.top + 18f
                    val bx = (defaultBx + cfg.batteryOffsetX * dpToPanel).coerceIn(safeArea.left + 32f, safeArea.right - 32f)
                    val by = (defaultBy + cfg.batteryOffsetY * dpToPanel).coerceIn(safeArea.top + 16f, safeArea.bottom - 16f)
                    val bw = 54f * bScale
                    val bh = 26f * bScale
                    val tint = cfg.infoBatteryTint
                    canvas.save()
                    if (kotlin.math.abs(cfg.batteryRotation) > 0.1f) {
                        canvas.rotate(cfg.batteryRotation, bx, by)
                    }
                    battStroke.color = tint
                    battStroke.strokeWidth = 2.6f
                    battStroke.setShadowLayer(6f, 0f, 1.5f, 0xCC000000.toInt())
                    battRect.set(bx - bw * 0.5f, by - bh * 0.5f, bx + bw * 0.5f, by + bh * 0.5f)
                    canvas.drawRoundRect(battRect, 6f, 6f, battStroke)
                    battFill.color = tint
                    battFill.setShadowLayer(6f, 0f, 1.5f, 0xCC000000.toInt())
                    canvas.drawRoundRect(
                        battRect.right + 2f,
                        by - bh * 0.22f,
                        battRect.right + 6f,
                        by + bh * 0.22f,
                        2f,
                        2f,
                        battFill,
                    )
                    val frac = (batteryPercent / 100f).coerceIn(0.05f, 1f)
                    val pad = 4f
                    val fillW = (bw - pad * 2f) * frac
                    canvas.drawRoundRect(
                        battRect.left + pad,
                        battRect.top + pad,
                        battRect.left + pad + fillW,
                        battRect.bottom - pad,
                        3f,
                        3f,
                        battFill,
                    )
                    face.set(subPaint, 600)
                    subPaint.color = tint
                    subPaint.textSize = 22f * face.scale * cfg.batteryPctScale.coerceIn(0.65f, 2.0f)
                    subPaint.textAlign = Paint.Align.RIGHT
                    subPaint.setShadowLayer(8f, 0f, 2f, 0xCC000000.toInt())
                    canvas.drawText(
                        "$batteryPercent%",
                        battRect.left - 10f + cfg.batteryPctOffsetX * dpToPanel,
                        by + subPaint.textSize * 0.34f + cfg.batteryPctOffsetY * dpToPanel,
                        subPaint,
                    )
                    subPaint.textAlign = Paint.Align.CENTER
                    canvas.restore()
                }
            } finally {
                canvas.restore()
            }
        }
    }
}
