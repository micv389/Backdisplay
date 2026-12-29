package com.newrearui.launcher.rear

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import com.newrearui.launcher.Panel
import com.newrearui.launcher.data.AppLang
import com.newrearui.launcher.data.PanelConfig
import com.newrearui.launcher.data.WebSceneStore

/**
 * Unified rear hold-to-switch screen chooser shown right of the camera lenses.
 * Works regardless of whether a standard screen (Clock, Mi Fitness, Weather),
 * a saved Web/Server dashboard, or an offline HTML scene is currently active.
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
        val accent: Int,
        val isMainScreen: Boolean,
    )

    private val contentBox = LinearLayout(context)
    private val titleView = TextView(context)
    private val closeBtn = TextView(context)
    private val scrollView = HorizontalScrollView(context)
    private val cardsRow = LinearLayout(context)

    val isOpen: Boolean get() = visibility == View.VISIBLE

    init {
        setBackgroundColor(0xD80A0C12.toInt())
        visibility = View.GONE
        isClickable = true
        isFocusable = true

        contentBox.orientation = LinearLayout.VERTICAL
        contentBox.gravity = Gravity.CENTER_VERTICAL
        addView(contentBox, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))

        // Header row: title + close button
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        titleView.apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, 28f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        closeBtn.apply {
            text = "×"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, 32f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(0x33FFFFFF)
            }
            setOnClickListener { close() }
        }
        header.addView(
            titleView,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f),
        )
        header.addView(
            closeBtn,
            LinearLayout.LayoutParams(52, 52),
        )
        contentBox.addView(
            header,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = 18
            },
        )

        cardsRow.orientation = LinearLayout.HORIZONTAL
        cardsRow.gravity = Gravity.CENTER_VERTICAL
        scrollView.isHorizontalScrollBarEnabled = false
        scrollView.overScrollMode = View.OVER_SCROLL_NEVER
        scrollView.addView(cardsRow, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT))

        contentBox.addView(
            scrollView,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f),
        )

        // Tapping outside the cards dismisses the switcher cleanly.
        setOnClickListener { close() }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        applySafePadding(w, h)
    }

    private fun applySafePadding(w: Int, h: Int) {
        if (w <= 0 || h <= 0) return
        val leftPad = ((Panel.CUTOUT_RIGHT.toFloat() / Panel.WIDTH.toFloat()) * w).toInt() + 20
        val vertPad = (h * 0.08f).toInt().coerceAtLeast(18)
        contentBox.setPadding(leftPad, vertPad, 22, vertPad)
    }

    fun open(activeMainScreen: String) {
        applySafePadding(width, height)
        val webState = WebSceneStore.load(context)
        val activeWebId = webState.activeId?.takeIf { it.isNotBlank() }

        titleView.text = AppLang.t("Screen wählen", "Choose screen")

        val entries = buildList {
            add(
                Entry(
                    id = PanelConfig.MAIN_SCREEN_CLOCK,
                    title = AppLang.t("Uhr", "Clock"),
                    badge = AppLang.t("Hauptscreen", "Main"),
                    accent = 0xFF3482FF.toInt(),
                    isMainScreen = true,
                ),
            )
            add(
                Entry(
                    id = PanelConfig.MAIN_SCREEN_MI_FITNESS,
                    title = "Mi Fitness",
                    badge = AppLang.t("Hauptscreen", "Main"),
                    accent = 0xFF10B981.toInt(),
                    isMainScreen = true,
                ),
            )
            add(
                Entry(
                    id = PanelConfig.MAIN_SCREEN_WEATHER,
                    title = AppLang.t("Wetter", "Weather"),
                    badge = AppLang.t("Hauptscreen", "Main"),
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
                        accent = 0xFF8B5CF6.toInt(),
                        isMainScreen = false,
                    ),
                )
            }
        }

        cardsRow.removeAllViews()
        var activeCardView: View? = null
        val cardW = ((width.takeIf { it > 0 } ?: Panel.WIDTH) * 0.25f).toInt().coerceIn(210, 290)
        val cardH = ((height.takeIf { it > 0 } ?: Panel.HEIGHT) * 0.56f).toInt().coerceIn(220, 340)

        for (entry in entries) {
            val isActive = if (activeWebId != null) {
                !entry.isMainScreen && entry.id == activeWebId
            } else {
                entry.isMainScreen && entry.id == activeMainScreen
            }
            val card = buildCard(entry, isActive, cardW, cardH)
            cardsRow.addView(
                card,
                LinearLayout.LayoutParams(cardW, cardH).apply {
                    marginEnd = 16
                },
            )
            if (isActive) activeCardView = card
        }

        visibility = View.VISIBLE
        bringToFront()
        alpha = 0f
        animate().alpha(1f).setDuration(150L).start()

        activeCardView?.let { target ->
            scrollView.post {
                val scrollX = (target.left - 32).coerceAtLeast(0)
                scrollView.smoothScrollTo(scrollX, 0)
            }
        }
    }

    private fun buildCard(entry: Entry, active: Boolean, w: Int, h: Int): View {
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(22, 20, 22, 20)
            background = GradientDrawable().apply {
                cornerRadius = 28f
                setColor(if (active) 0xFF1A2844.toInt() else 0xFF171923.toInt())
                setStroke(
                    if (active) 5 else 2,
                    if (active) entry.accent else 0x33FFFFFF,
                )
            }
            setOnClickListener {
                close()
                if (entry.isMainScreen) {
                    onPickMainScreen(entry.id)
                } else {
                    onPickWebScene(entry.id)
                }
            }
        }

        val badgeView = TextView(context).apply {
            text = if (active) AppLang.t("● Aktiv · ${entry.badge}", "● Active · ${entry.badge}") else entry.badge
            setTextColor(if (active) entry.accent else 0xB3CBD5E1.toInt())
            setTextSize(TypedValue.COMPLEX_UNIT_PX, 19f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        val nameView = TextView(context).apply {
            text = entry.title
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, 28f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        val bar = View(context).apply {
            background = GradientDrawable().apply {
                cornerRadius = 8f
                setColor(entry.accent)
            }
        }

        card.addView(
            badgeView,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT),
        )
        card.addView(
            nameView,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f).apply {
                topMargin = 14
            },
        )
        card.addView(
            bar,
            LinearLayout.LayoutParams((w * 0.42f).toInt(), 8).apply {
                topMargin = 12
            },
        )
        return card
    }

    fun close() {
        if (visibility != View.VISIBLE) return
        visibility = View.GONE
        onClosed()
    }
}
