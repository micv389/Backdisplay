package com.newrearui.launcher.rear

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.newrearui.launcher.Panel
import com.newrearui.launcher.data.AppLang
import com.newrearui.launcher.data.PanelConfig
import com.newrearui.launcher.data.WebSceneStore
import kotlin.math.roundToInt

/**
 * Unified visual rear hold-to-switch screen chooser shown cleanly in the usable area
 * right of the camera lenses — with full-bleed preview thumbnails, smooth snap-to-center
 * scrolling, active glow border, and automatic inactivity timeout.
 */
class RearSceneSwitcherOverlay(
    context: Context,
    private val onPickMainScreen: (String) -> Unit,
    private val onPickWebScene: (String) -> Unit,
    private val onClosed: () -> Unit = {},
) : FrameLayout(context) {

    data class Entry(
        val id: String,
        val title: String,
        val badge: String,
        val thumbAsset: String,
        val accent: Int,
        val isMainScreen: Boolean,
    )

    private val mainHandler = Handler(Looper.getMainLooper())
    private val autoCloseTask = Runnable { close() }
    private val thumbCache = HashMap<String, Bitmap>()
    private val cutoutFraction: Float by lazy { RearGeometry.cutoutFraction(context) }

    private val titleView = TextView(context)
    private val closeBtn = TextView(context)
    private var strip: SnapStrip? = null

    val isOpen: Boolean get() = visibility == View.VISIBLE

    init {
        setBackgroundColor(0xEB070910.toInt())
        visibility = View.GONE
        isClickable = true
        isFocusable = true

        titleView.apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, 28f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        closeBtn.apply {
            text = "×"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, 30f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(0x38FFFFFF)
            }
            setOnClickListener { close() }
        }
        addView(titleView)
        addView(closeBtn)

        // Tapping the background dismisses the switcher cleanly.
        setOnClickListener { close() }
    }

    fun touched() {
        mainHandler.removeCallbacks(autoCloseTask)
        if (isOpen) mainHandler.postDelayed(autoCloseTask, AUTO_CLOSE_MS)
    }

    fun open(activeMainScreen: String) {
        AppLang.reload(context)
        val w = width.takeIf { it > 0 } ?: resources.displayMetrics.widthPixels.coerceAtLeast(Panel.WIDTH)
        val h = height.takeIf { it > 0 } ?: resources.displayMetrics.heightPixels.coerceAtLeast(Panel.HEIGHT)
        val cutout = (cutoutFraction * w).roundToInt()
        val usableLeft = cutout + 14
        val usableRight = w - 14
        val usableW = (usableRight - usableLeft).coerceAtLeast(240)
        val midX = (usableLeft + usableRight) / 2

        val webState = WebSceneStore.load(context)
        val activeWebId = webState.activeId?.takeIf { it.isNotBlank() }

        titleView.text = AppLang.t("Screen wählen", "Choose screen")
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (h * 0.056f).coerceIn(22f, 34f))
        titleView.layoutParams = LayoutParams(usableW - 64, LayoutParams.WRAP_CONTENT).apply {
            leftMargin = usableLeft + 8
            topMargin = (h * 0.065f).roundToInt()
        }
        val closeSz = (h * 0.095f).roundToInt().coerceIn(44, 58)
        closeBtn.layoutParams = LayoutParams(closeSz, closeSz).apply {
            leftMargin = usableRight - closeSz - 6
            topMargin = (h * 0.055f).roundToInt()
        }

        val entries = buildList {
            add(
                Entry(
                    id = PanelConfig.MAIN_SCREEN_CLOCK,
                    title = AppLang.t("Uhr", "Clock"),
                    badge = AppLang.t("Hauptscreen", "Main"),
                    thumbAsset = WebSceneStore.THUMB_CLOCK,
                    accent = 0xFF3482FF.toInt(),
                    isMainScreen = true,
                ),
            )
            add(
                Entry(
                    id = PanelConfig.MAIN_SCREEN_MI_FITNESS,
                    title = "Mi Fitness",
                    badge = AppLang.t("Hauptscreen", "Main"),
                    thumbAsset = WebSceneStore.THUMB_FITNESS,
                    accent = 0xFF10B981.toInt(),
                    isMainScreen = true,
                ),
            )
            add(
                Entry(
                    id = PanelConfig.MAIN_SCREEN_WEATHER,
                    title = AppLang.t("Wetter", "Weather"),
                    badge = AppLang.t("Hauptscreen", "Main"),
                    thumbAsset = WebSceneStore.THUMB_WEATHER,
                    accent = 0xFF38BDF8.toInt(),
                    isMainScreen = true,
                ),
            )
            for (custom in webState.customItems) {
                add(
                    Entry(
                        id = custom.id,
                        title = custom.title,
                        badge = "Web / Server",
                        thumbAsset = WebSceneStore.thumbFor(custom),
                        accent = 0xFF06B6D4.toInt(),
                        isMainScreen = false,
                    ),
                )
            }
            for (scene in WebSceneStore.BUILTIN_SCENES) {
                add(
                    Entry(
                        id = scene.id,
                        title = scene.title,
                        badge = "HTML",
                        thumbAsset = WebSceneStore.thumbFor(scene),
                        accent = 0xFF8B5CF6.toInt(),
                        isMainScreen = false,
                    ),
                )
            }
        }

        // Rebuild snapping strip so geometry always fits the exact rear screen dimensions cleanly.
        strip?.let { removeView(it) }
        val cardW = (usableW * 0.68f).roundToInt().coerceIn(240, 440)
        val cardH = (cardW * 596f / 976f).roundToInt().coerceAtMost((h * 0.66f).roundToInt())
        val gap = (cardW * 0.06f).roundToInt().coerceAtLeast(16)
        val step = cardW + gap

        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            // Center first & last card exactly at midX (right of the camera lenses!)
            setPadding(
                (midX - cardW / 2).coerceAtLeast(usableLeft),
                0,
                (w - midX - cardW / 2).coerceAtLeast(24),
                0,
            )
            clipToPadding = false
        }

        var activeIndex = 0
        entries.forEachIndexed { idx, entry ->
            val isActive = if (activeWebId != null) {
                !entry.isMainScreen && entry.id == activeWebId
            } else {
                entry.isMainScreen && entry.id == activeMainScreen
            }
            if (isActive) activeIndex = idx
            val card = buildPreviewCard(entry, isActive, cardW, cardH)
            row.addView(
                card,
                LinearLayout.LayoutParams(cardW, cardH).apply {
                    if (idx > 0) leftMargin = gap
                },
            )
        }

        val newStrip = SnapStrip(context, step, entries.size) { touched() }.apply {
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            addView(row, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
        }
        val stripTop = ((h * 0.21f).roundToInt()).coerceAtLeast(70)
        addView(
            newStrip,
            LayoutParams(LayoutParams.MATCH_PARENT, cardH + 20).apply {
                topMargin = stripTop
            },
        )
        strip = newStrip
        titleView.bringToFront()
        closeBtn.bringToFront()

        val initialScrollX = activeIndex * step
        newStrip.addOnLayoutChangeListener(object : OnLayoutChangeListener {
            override fun onLayoutChange(
                v: View?, l: Int, t: Int, r: Int, b: Int,
                ol: Int, ot: Int, or: Int, ob: Int,
            ) {
                newStrip.removeOnLayoutChangeListener(this)
                newStrip.scrollTo(initialScrollX, 0)
            }
        })

        visibility = View.VISIBLE
        bringToFront()
        alpha = 0f
        animate().alpha(1f).setDuration(150L).start()
        touched()
    }

    private fun loadThumb(assetPath: String): Bitmap? {
        thumbCache[assetPath]?.let { return it }
        val bmp = runCatching {
            context.assets.open(assetPath).use { BitmapFactory.decodeStream(it) }
        }.getOrNull() ?: return null
        thumbCache[assetPath] = bmp
        return bmp
    }

    private fun buildPreviewCard(entry: Entry, active: Boolean, w: Int, h: Int): View {
        val radiusPx = (w * 0.075f).coerceIn(22f, 34f)
        val container = FrameLayout(context).apply {
            clipToOutline = true
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(0, 0, view.width, view.height, radiusPx)
                }
            }
            setBackgroundColor(0xFF141824.toInt())
            setOnClickListener {
                close()
                if (entry.isMainScreen) {
                    onPickMainScreen(entry.id)
                } else {
                    onPickWebScene(entry.id)
                }
            }
        }

        // 1. Full-bleed preview thumbnail image
        val img = ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            loadThumb(entry.thumbAsset)?.let { setImageBitmap(it) }
        }
        container.addView(img, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))

        // 2. Smooth top/bottom dark scrim so text & badge are always legible
        val scrim = View(context).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0x66000000, 0x18000000, 0xD805070D.toInt()),
            )
        }
        container.addView(scrim, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))

        // 3. Top-left badge pill (Active / Category)
        val badgeText = if (active) {
            AppLang.t("● Aktiv · ${entry.badge}", "● Active · ${entry.badge}")
        } else {
            entry.badge
        }
        val badge = TextView(context).apply {
            text = badgeText
            setTextColor(if (active) Color.WHITE else 0xE6E2E8F0.toInt())
            setTextSize(TypedValue.COMPLEX_UNIT_PX, (h * 0.072f).coerceIn(14f, 20f))
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setPadding(16, 6, 16, 6)
            background = GradientDrawable().apply {
                cornerRadius = 999f
                setColor(if (active) 0xE63482FF.toInt() else 0x990D111A.toInt())
            }
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        container.addView(
            badge,
            LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.START).apply {
                leftMargin = 16
                topMargin = 14
            },
        )

        // 4. Crisp title at the bottom
        val title = TextView(context).apply {
            text = entry.title
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, (h * 0.125f).coerceIn(22f, 34f))
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(8f, 0f, 2f, 0xCC000000.toInt())
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        container.addView(
            title,
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.START).apply {
                leftMargin = 18
                rightMargin = 18
                bottomMargin = 14
            },
        )

        // 5. Crisp selection border overlay
        val border = View(context).apply {
            background = GradientDrawable().apply {
                cornerRadius = radiusPx
                setColor(Color.TRANSPARENT)
                setStroke(
                    if (active) 6 else 2,
                    if (active) 0xFF3482FF.toInt() else 0x44FFFFFF,
                )
            }
        }
        container.addView(border, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        return container
    }

    fun close() {
        mainHandler.removeCallbacks(autoCloseTask)
        if (visibility != View.VISIBLE) return
        visibility = View.GONE
        onClosed()
    }

    /** Releases cached preview thumbnails when RearActivity is destroyed. */
    fun release() {
        close()
        strip?.let { removeView(it) }
        strip = null
        thumbCache.values.forEach { bmp -> if (!bmp.isRecycled) bmp.recycle() }
        thumbCache.clear()
    }

    /** HorizontalScrollView that always snaps cleanly to the nearest centered card. */
    private class SnapStrip(
        context: Context,
        private val step: Int,
        private val count: Int,
        private val onTouchActivity: () -> Unit,
    ) : HorizontalScrollView(context) {
        private var flung = false

        override fun fling(velocityX: Int) {
            flung = true
            settle(velocityX)
        }

        override fun onTouchEvent(ev: MotionEvent): Boolean {
            onTouchActivity()
            val action = ev.actionMasked
            flung = false
            val handled = super.onTouchEvent(ev)
            if (!flung && (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL)) {
                settle(0)
            }
            return handled
        }

        private fun settle(velocityX: Int) {
            if (step <= 0 || count <= 1) return
            val targetIdx = when {
                velocityX > 450 -> (scrollX / step + 1)
                velocityX < -450 -> ((scrollX + step - 1) / step - 1)
                else -> (scrollX + step / 2) / step
            }.coerceIn(0, count - 1)
            val targetX = targetIdx * step
            post { smoothScrollTo(targetX, 0) }
        }
    }

    companion object {
        private const val AUTO_CLOSE_MS = 15_000L
    }
}
