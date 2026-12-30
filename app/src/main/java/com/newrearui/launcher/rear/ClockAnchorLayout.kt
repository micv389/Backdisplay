package com.newrearui.launcher.rear

import com.newrearui.launcher.data.PanelConfig
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Unified, bounds-safe 3x3 anchor & edge-clamping layout shared by BOTH [RearDialView]
 * (standard Clock screen) and [WebSceneOverlayView] (all HTML scenes & Web dashboards).
 *
 * Guarantees:
 * - Tapping any 3x3 quick-position button places the element flush against the safe display edges
 *   based on its actual visual size (never clipping outside the display regardless of font, face,
 *   seconds, or scale).
 * - Fine offset sliders shift relative to the chosen anchor and are clamped inside [safeArea].
 * - When Date is set to [PanelConfig.ANCHOR_FOLLOW_CLOCK], it automatically aligns left/center/right
 *   with the Clock and sits cleanly above (for bottom anchors) or below (for top/middle anchors)
 *   with zero overlap and zero edge clipping.
 */
object ClockAnchorLayout {

    data class Box(
        val left: Float,
        val top: Float,
        val right: Float,
        val bottom: Float,
    ) {
        val width: Float get() = (right - left).coerceAtLeast(0f)
        val height: Float get() = (bottom - top).coerceAtLeast(0f)
        val centerX: Float get() = (left + right) * 0.5f
        val centerY: Float get() = (top + bottom) * 0.5f
    }

    data class Placement(
        val dx: Float,
        val dy: Float,
        val box: Box,
    )

    fun horizMode(anchor: String): Int = when (anchor) {
        PanelConfig.ANCHOR_TOP_LEFT,
        PanelConfig.ANCHOR_CENTER_LEFT,
        PanelConfig.ANCHOR_BOTTOM_LEFT,
        -> -1
        PanelConfig.ANCHOR_TOP_RIGHT,
        PanelConfig.ANCHOR_CENTER_RIGHT,
        PanelConfig.ANCHOR_BOTTOM_RIGHT,
        -> 1
        else -> 0
    }

    fun vertMode(anchor: String): Int = when (anchor) {
        PanelConfig.ANCHOR_TOP_LEFT,
        PanelConfig.ANCHOR_TOP,
        PanelConfig.ANCHOR_TOP_RIGHT,
        -> -1
        PanelConfig.ANCHOR_BOTTOM_LEFT,
        PanelConfig.ANCHOR_BOTTOM,
        PanelConfig.ANCHOR_BOTTOM_RIGHT,
        -> 1
        else -> 0
    }

    /** Computes the axis-aligned bounding box of a rectangle after scaling and rotating around (pivotX, pivotY). */
    fun scaleRotateBox(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        pivotX: Float,
        pivotY: Float,
        scale: Float,
        rotDeg: Float,
    ): Box {
        var l = pivotX + (left - pivotX) * scale
        var t = pivotY + (top - pivotY) * scale
        var r = pivotX + (right - pivotX) * scale
        var b = pivotY + (bottom - pivotY) * scale
        if (abs(rotDeg) > 0.05f) {
            val rad = Math.toRadians(rotDeg.toDouble())
            val cosA = abs(cos(rad)).toFloat()
            val sinA = abs(sin(rad)).toFloat()
            val hw = (r - l) * 0.5f
            val hh = (b - t) * 0.5f
            val rcx = (l + r) * 0.5f
            val rcy = (t + b) * 0.5f
            val nHw = hw * cosA + hh * sinA
            val nHh = hw * sinA + hh * cosA
            val dx = rcx - pivotX
            val dy = rcy - pivotY
            val cR = cos(rad).toFloat()
            val sR = sin(rad).toFloat()
            val fcx = pivotX + dx * cR - dy * sR
            val fcy = pivotY + dx * sR + dy * cR
            l = fcx - nHw
            t = fcy - nHh
            r = fcx + nHw
            b = fcy + nHh
        }
        return Box(minOf(l, r), minOf(t, b), maxOf(l, r), maxOf(t, b))
    }

    /**
     * Resolves the translation (dx, dy) to anchor [scaledBox] inside [safeArea] according to [anchor],
     * applies optional user fine-tuning ([fineDx], [fineDy]), and clamps strictly inside [safeArea].
     */
    fun resolveAnchor(
        scaledBox: Box,
        safeArea: Box,
        anchor: String,
        fineDx: Float,
        fineDy: Float,
    ): Placement {
        val hMode = horizMode(anchor)
        val vMode = vertMode(anchor)
        val anchorDx = when (hMode) {
            -1 -> safeArea.left - scaledBox.left
            1 -> safeArea.right - scaledBox.right
            else -> safeArea.centerX - scaledBox.centerX
        }
        val anchorDy = when (vMode) {
            -1 -> safeArea.top - scaledBox.top
            1 -> safeArea.bottom - scaledBox.bottom
            else -> safeArea.centerY - scaledBox.centerY
        }
        return clampTranslation(scaledBox, safeArea, anchorDx + fineDx, anchorDy + fineDy)
    }

    /**
     * Positions [scaledDateBox] cleanly relative to [finalClockBox]:
     * - Horizontal alignment matches [clockAnchor] (left, center, or right flush with the clock).
     * - Vertical placement sits above the clock for bottom positions (or when no room below),
     *   and below the clock for top/center positions.
     * - Always clamped inside [safeArea].
     */
    fun resolveDateFollowingClock(
        scaledDateBox: Box,
        finalClockBox: Box,
        safeArea: Box,
        clockAnchor: String,
        fineDx: Float,
        fineDy: Float,
        gap: Float = 16f,
    ): Placement {
        val hMode = horizMode(clockAnchor)
        val targetLeft = when (hMode) {
            -1 -> finalClockBox.left
            1 -> finalClockBox.right - scaledDateBox.width
            else -> finalClockBox.centerX - scaledDateBox.width * 0.5f
        }
        val dateH = scaledDateBox.height
        val wantAbove = vertMode(clockAnchor) == 1 || (finalClockBox.bottom + gap + dateH > safeArea.bottom)
        val aboveTop = finalClockBox.top - gap - dateH
        val belowTop = finalClockBox.bottom + gap
        val targetTop = when {
            wantAbove && aboveTop >= safeArea.top -> aboveTop
            belowTop + dateH <= safeArea.bottom -> belowTop
            aboveTop >= safeArea.top -> aboveTop
            else -> safeArea.top
        }
        val baseDx = targetLeft - scaledDateBox.left
        val baseDy = targetTop - scaledDateBox.top
        return clampTranslation(scaledDateBox, safeArea, baseDx + fineDx, baseDy + fineDy)
    }

    /**
     * Reserves vertical space inside [safeArea] for the Date when Date is anchored
     * to follow the Clock, preventing tall clock styles from overlapping the date.
     */
    fun reserveDateSpace(
        safeArea: Box,
        clockAnchor: String,
        reserveH: Float,
    ): Box {
        if (reserveH <= 0f) return safeArea
        return if (vertMode(clockAnchor) == 1) {
            Box(safeArea.left, (safeArea.top + reserveH).coerceAtMost(safeArea.bottom - 80f), safeArea.right, safeArea.bottom)
        } else {
            Box(safeArea.left, safeArea.top, safeArea.right, (safeArea.bottom - reserveH).coerceAtLeast(safeArea.top + 80f))
        }
    }

    /**
     * Returns a shrink multiplier (<= 1f) if [scaledBox] exceeds [safeArea] so tall
     * clock styles smoothly scale down to fit cleanly with the following Date.
     */
    fun fitScale(scaledBox: Box, safeArea: Box, minFactor: Float = 0.62f): Float {
        val fitW = if (scaledBox.width > safeArea.width && scaledBox.width > 1f) safeArea.width / scaledBox.width else 1f
        val fitH = if (scaledBox.height > safeArea.height && scaledBox.height > 1f) safeArea.height / scaledBox.height else 1f
        return minOf(1f, fitW, fitH).coerceAtLeast(minFactor)
    }

    fun clampTranslation(
        scaledBox: Box,
        safeArea: Box,
        rawDx: Float,
        rawDy: Float,
    ): Placement {
        val dx = if (scaledBox.width >= safeArea.width) {
            safeArea.centerX - scaledBox.centerX
        } else {
            rawDx.coerceIn(safeArea.left - scaledBox.left, safeArea.right - scaledBox.right)
        }
        val dy = if (scaledBox.height >= safeArea.height) {
            safeArea.centerY - scaledBox.centerY
        } else {
            rawDy.coerceIn(safeArea.top - scaledBox.top, safeArea.bottom - scaledBox.bottom)
        }
        return Placement(
            dx = dx,
            dy = dy,
            box = Box(
                left = scaledBox.left + dx,
                top = scaledBox.top + dy,
                right = scaledBox.right + dx,
                bottom = scaledBox.bottom + dy,
            ),
        )
    }
}
