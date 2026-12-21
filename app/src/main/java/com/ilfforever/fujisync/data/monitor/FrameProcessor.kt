package com.ilfforever.fujisync.data.monitor

import android.graphics.Bitmap

/** One live view frame after the tools ran: the picture to draw and the scope to show beside it. */
class ProcessedFrame(
    val picture: Bitmap,
    val histogram: IntArray?,
    /** [WAVEFORM_COLUMNS] by [WAVEFORM_ROWS] pixels, or null when the waveform is off. */
    val waveform: Bitmap?,
    /** [VECTORSCOPE_SIZE] pixels square, or null when the vectorscope is off. */
    val vectorscope: Bitmap? = null,
    /** [WAVEFORM_COLUMNS] by [WAVEFORM_ROWS] pixels, or null when the RGB parade is off. */
    val parade: Bitmap? = null,
)

const val WAVEFORM_COLUMNS = 192
const val WAVEFORM_ROWS = 96
const val VECTORSCOPE_SIZE = 128

/**
 * Runs the pixel tools on a frame: the LUT first, then the black and white peaking background,
 * then zebra or false color, then focus peaking on top. Zebra, false color and peaking measure
 * the picture as shown, with the LUT. Log stops always measures the camera's own picture from
 * before the LUT, since it reads levels back through the log curve; the scopes measure either,
 * as [MonitorTools.scopesBeforeLut] says. Not thread safe; one caller feeds it frames in turn.
 * Reuses its buffers between frames of the same size.
 */
class FrameProcessor {
    private var pixels = IntArray(0)
    private var luma = IntArray(0)
    /** The camera's own picture and its brightness, kept from before the LUT when something reads them. */
    private var rawPixels = IntArray(0)
    private var rawLuma = IntArray(0)
    private val ring = arrayOfNulls<Bitmap>(RING)
    private var next = 0
    private var logTable: IntArray? = null
    private var logTableCurve: LogCurve? = null

    fun process(frame: Bitmap, tools: MonitorTools, lutTable: IntArray?): ProcessedFrame {
        val w = frame.width
        val h = frame.height
        val n = w * h
        if (pixels.size != n) {
            pixels = IntArray(n)
            luma = IntArray(n)
        }
        frame.getPixels(pixels, 0, w, 0, 0, w, h)

        // Keep the picture from before the LUT when Log stops or the scopes read it.
        val keepRaw = lutTable != null && (tools.exposure == ExposureAid.LogStops || tools.scopesBeforeLut)
        if (keepRaw) {
            if (rawPixels.size != n) {
                rawPixels = IntArray(n)
                rawLuma = IntArray(n)
            }
            pixels.copyInto(rawPixels)
            for (i in 0 until n) rawLuma[i] = luma(rawPixels[i])
        }

        if (lutTable != null) for (i in 0 until n) pixels[i] = lutTable[CubeLut.tableIndex(pixels[i])]
        for (i in 0 until n) luma[i] = luma(pixels[i])

        val scopeRaw = keepRaw && tools.scopesBeforeLut
        val scopePixels = if (scopeRaw) rawPixels else pixels
        val scopeLuma = if (scopeRaw) rawLuma else luma
        val logLuma = if (keepRaw) rawLuma else luma

        val histogram = if (tools.scope == Scope.Histogram) Scopes.histogram(scopeLuma) else null
        val waveform = if (tools.scope == Scope.Waveform) {
            val dots = Scopes.waveform(scopeLuma, w, h, WAVEFORM_COLUMNS, WAVEFORM_ROWS)
            Bitmap.createBitmap(dots, WAVEFORM_COLUMNS, WAVEFORM_ROWS, Bitmap.Config.ARGB_8888)
        } else {
            null
        }
        val vectorscope = if (tools.scope == Scope.Vectorscope) {
            val dots = Scopes.vectorscope(scopePixels, VECTORSCOPE_SIZE)
            Bitmap.createBitmap(dots, VECTORSCOPE_SIZE, VECTORSCOPE_SIZE, Bitmap.Config.ARGB_8888)
        } else {
            null
        }
        val parade = if (tools.scope == Scope.Parade) {
            val dots = Scopes.parade(scopePixels, w, h, WAVEFORM_COLUMNS, WAVEFORM_ROWS)
            Bitmap.createBitmap(dots, WAVEFORM_COLUMNS, WAVEFORM_ROWS, Bitmap.Config.ARGB_8888)
        } else {
            null
        }

        // Black and white under the peaking marks; any exposure aid still draws over it.
        if (tools.peaking && tools.peakingMono) FocusPeaking.monochrome(pixels, luma)

        when (tools.exposure) {
            ExposureAid.Zebra -> ExposureAids.zebra(pixels, luma, w, tools.zebraLevel)
            ExposureAid.FalseColor -> ExposureAids.falseColor(pixels, luma)
            ExposureAid.LogStops -> LogFalseColor.apply(pixels, logLuma, logTableFor(tools.logCurve))
            ExposureAid.Off -> Unit
        }
        if (tools.peaking) {
            FocusPeaking.apply(pixels, luma, w, h, tools.peakingLevel.threshold, tools.peakingColor.argb)
        }

        val out = target(w, h)
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return ProcessedFrame(out, histogram, waveform, vectorscope, parade)
    }

    /** The stop colours for [curve], built once and kept until the curve changes. */
    private fun logTableFor(curve: LogCurve): IntArray {
        val cached = logTable
        if (cached != null && logTableCurve == curve) return cached
        return LogFalseColor.table(curve).also {
            logTable = it
            logTableCurve = curve
        }
    }

    /**
     * Frames go out through a ring of three bitmaps, so the one being written is never the one
     * on screen or the one just handed over.
     */
    private fun target(w: Int, h: Int): Bitmap {
        val existing = ring[next]
        val bitmap = if (existing != null && existing.width == w && existing.height == h) {
            existing
        } else {
            Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { ring[next] = it }
        }
        next = (next + 1) % RING
        return bitmap
    }

    private companion object {
        const val RING = 3
    }
}
