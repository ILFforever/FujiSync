package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/**
 * The clock for the How to connect animation. Every beat is a fixed time in milliseconds inside
 * one [LOOP_MS] loop, so the stage, the step track and the caption all read the same number and
 * can never drift apart. Beats are spaced so each result holds long enough to be read.
 */
internal object ConnectTimeline {
    // Step 1: push in on the camera's rear screen and walk the real X-H2 menu:
    // SET UP > CONNECTION SETTING > 5: USB RAW CONV./BACKUP RESTORE.
    const val LCD_WAKE_START = 250f
    const val LCD_WAKE_END = 550f
    const val PUSH_LCD_START = 500f
    const val PUSH_LCD_END = 1_550f
    const val PAGE1_MOVE_START = 1_950f
    const val PAGE1_MOVE_END = 3_150f
    const val PAGE1_PRESS = 3_500f
    const val PAGE2_MOVE_START = 4_150f
    const val PAGE2_MOVE_END = 4_950f
    const val PAGE2_PRESS = 5_300f
    const val CHECK_END = 5_420f
    const val PULL_WIDE_START = 6_250f
    const val PULL_WIDE_END = 7_350f

    // Step 2, all on the wide shot: plug into the phone, carry the cable over, seat it in the
    // camera, the camera's lamp lights.
    const val STEP2_START = 6_900f
    const val PHONE_PLUG_START = 7_350f
    const val PHONE_PLUG_END = 7_700f
    const val CABLE_START = 7_800f
    const val CABLE_END = 9_200f
    const val SEAT_START = 9_350f
    const val SEAT_END = 9_590f
    const val LAMP_ON = 9_530f

    // Step 3: move to the phone; the screen wakes on FujiSync, a quick quiet tap on Scan USB
    // Camera, then the Android USB prompt comes up (the shot drifts up to it), waits, and OK is
    // tapped. FujiSync then reads the slots while the shot pulls back.
    const val STEP3_START = 9_950f
    const val MOVE_PHONE_START = 9_950f
    const val MOVE_PHONE_END = 10_950f
    const val PHONE_WAKE_START = 10_950f
    const val PHONE_WAKE_END = 11_070f
    const val SCAN_FINGER_IN = 11_250f
    const val SCAN_TAP = 11_520f
    const val SCAN_UP = 11_600f
    const val FRAME_PROMPT_START = 11_850f
    const val FRAME_PROMPT_END = 12_450f
    const val PROMPT_IN_START = 11_950f
    const val PROMPT_IN_END = 12_130f
    const val FINGER_IN = 12_900f
    const val TAP = 13_270f
    const val TAP_UP = 13_370f
    const val PROMPT_OUT_START = 13_450f
    const val PROMPT_OUT_END = 13_590f
    const val APP_IN_END = 13_800f
    const val READ_END = 15_000f
    const val PULL_END_START = 13_900f
    const val PULL_END_END = 15_000f
    const val STEPS_DONE = 13_950f

    // Reset: dip to the page colour, hold, and the loop opens by coming up from it.
    const val FADE_OUT_START = 16_900f
    const val FADE_OUT_END = 17_400f
    const val FADE_IN_END = 320f
    const val LOOP_MS = 17_700

    /** The frame shown when system animations are off: wide, connected, slots read. */
    const val STATIC_FRAME = 16_000f

    /** Rows on each menu page, and the row the cursor lands on. */
    const val PAGE1_ROWS = 7
    const val PAGE1_TARGET = 6 // CONNECTION SETTING
    const val PAGE2_ROWS = 8
    const val PAGE2_TARGET = 4 // 5: USB RAW CONV./BACKUP RESTORE

    /** Camera moves: slow to leave, slower to arrive, so the frame lands with weight. */
    val CameraMove: Easing = CubicBezierEasing(0.55f, 0f, 0.15f, 1f)

    /** The cable: lifted gently, carried quickly, eased into line with the port. */
    val CableCarry: Easing = CubicBezierEasing(0.42f, 0f, 0.22f, 1f)

    /** Quick decelerate, for things that appear (screens, the prompt, a page change). */
    val Appear: Easing = CubicBezierEasing(0f, 0f, 0.2f, 1f)

    /** Linear 0..1 progress of [t] between [start] and [end], clamped. */
    fun span(t: Float, start: Float, end: Float): Float = ((t - start) / (end - start)).coerceIn(0f, 1f)

    fun eased(t: Float, start: Float, end: Float, easing: Easing): Float = easing.transform(span(t, start, end))

    /**
     * The reset: an editorial dip to the page colour at the end of the loop and back up from it
     * at the start, so the jump from the connected frame to the opening frame is never seen.
     */
    fun dip(t: Float): Float = maxOf(
        Appear.transform(span(t, FADE_OUT_START, FADE_OUT_END)),
        1f - Appear.transform(span(t, 0f, FADE_IN_END)),
    )

    /** The step track drains as the dip starts. */
    fun trackAlive(t: Float): Float = 1f - span(t, FADE_OUT_START, FADE_OUT_END)

    /**
     * The plug seating: a firm push that passes its mark by a hair and settles back, like a
     * USB-C plug clicking home. Returns travel 0..1 with a small overshoot.
     */
    fun seat(t: Float): Float {
        val p = span(t, SEAT_START, SEAT_END)
        if (p < 0.6f) return Appear.transform(p / 0.6f) * 1.08f
        return 1.08f - 0.08f * Appear.transform((p - 0.6f) / 0.4f)
    }

    /** Which step is current: 0, 1, 2, or 3 once all are done. */
    fun stepAt(t: Float): Int = when {
        t < STEP2_START -> 0
        t < STEP3_START -> 1
        t < STEPS_DONE -> 2
        else -> 3
    }

    /**
     * Which caption shows: 0 menu path, 1 cable, 2 tap Scan, 3 tap OK on the prompt,
     * 4 connected. Step 3 has two captions because it is two taps.
     */
    fun captionAt(t: Float): Int = when {
        t < STEP2_START -> 0
        t < STEP3_START -> 1
        t < PROMPT_IN_START -> 2
        t < PROMPT_OUT_END -> 3
        else -> 4
    }

    /** How full each step's bar on the track is. */
    fun stepFill(t: Float, step: Int): Float = when (step) {
        0 -> span(t, 0f, STEP2_START)
        1 -> span(t, STEP2_START, STEP3_START)
        else -> span(t, STEP3_START, STEPS_DONE)
    } * trackAlive(t)

    /** How deep the menu breadcrumb has got: 0 none, 1..3 parts reached. */
    fun menuDepth(t: Float): Int = when {
        t < PUSH_LCD_END -> 0
        t < PAGE1_MOVE_END -> 1
        t < PAGE2_MOVE_END -> 2
        else -> 3
    }

    /**
     * Menu cursor position in rows. Like the camera's own cursor it snaps a row at a time: a
     * 70 ms hop, then a rest, reaching [rows] at [end].
     */
    fun hop(t: Float, start: Float, end: Float, rows: Int): Float {
        if (rows == 0 || t <= start) return 0f
        if (t >= end) return rows.toFloat()
        val per = (end - start) / rows
        val k = ((t - start) / per).toInt()
        val within = (t - start) - k * per
        return k + Appear.transform((within / 70f).coerceAtMost(1f))
    }
}
