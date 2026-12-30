package com.newrearui.launcher.rear

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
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
import com.newrearui.launcher.data.WebSceneItem

/**
 * Pure WebView underlay for local HTTP/HTTPS dashboards and offline HTML scenes
 * (from Rueckdisplay-Mod). Sits directly behind [RearDialView] so the single native
 * Clock, Date & Battery engine renders 100% identically over both the standard Clock
 * screen and every HTML/Web scene.
 */
class WebSceneOverlayView(
    context: Context,
    private val previewMode: Boolean = false,
) : FrameLayout(context) {

    private var webView: WebView? = null
    private var currentItem: WebSceneItem? = null
    private var displayActive: Boolean = true
    private var hiddenBySystem: Boolean = false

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

    init {
        setBackgroundColor(Color.BLACK)
        visibility = View.GONE
    }

    fun hasActiveScene(): Boolean = currentItem != null

    fun isCurrentWebUrl(): Boolean = currentItem?.isWebUrl() == true

    fun canWebScrollVertically(direction: Int): Boolean = webView?.canScrollVertically(direction) == true

    fun applyScene(item: WebSceneItem?) {
        val sameUrl = item != null && currentItem?.url == item.url && webView != null
        val sameItem = item != null && currentItem == item && webView != null
        currentItem = item
        handler.removeCallbacks(reloadTask)
        if (item == null) {
            visibility = View.GONE
            destroyWeb()
            return
        }
        updateVisibility()
        applySafeAreaPadding(item)
        if (!sameUrl) {
            val wv = ensureWebView()
            wv?.loadUrl(item.url)
        } else if (!sameItem) {
            webView?.let { applyWebOptimize(it, item) }
        }
        scheduleReload()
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
        } else {
            handler.removeCallbacks(reloadTask)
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

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        currentItem?.let { applySafeAreaPadding(it) }
    }

    private fun applySafeAreaPadding(item: WebSceneItem) {
        val leftPad = if (item.safeArea && item.isWebUrl() && width > 0) {
            ((Panel.CUTOUT_RIGHT.toFloat() / Panel.WIDTH.toFloat()) * width).toInt()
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
                    if (view != null && item.isWebUrl()) {
                        applyWebOptimize(view, item)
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
        addView(wv, 0, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        webView = wv
        currentItem?.let { applySafeAreaPadding(it) }
        return wv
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
        webView?.let { wv ->
            runCatching {
                wv.stopLoading()
                removeView(wv)
                wv.destroy()
            }
        }
        webView = null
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
}
