package com.ilfforever.fujisync.data.uvc

/** The two frame formats the UVC library can decode and draw. */
enum class UvcFrameFormat(val label: String) {
    Mjpeg("MJPEG"),
    Yuyv("YUYV"),
}

/** One size and frame rate the camera offers over UVC, as the host would ask for it. */
data class UvcStreamOption(
    val format: UvcFrameFormat,
    val width: Int,
    val height: Int,
    val fps: Int,
) {
    val sizeLabel: String get() = "$width × $height"
    val label: String get() = "$width × $height at $fps fps"
}

/** Picks and orders stream options. Pure so it can be unit tested without a camera. */
object UvcStreamOptions {
    const val DEFAULT_WIDTH = 1920
    const val DEFAULT_HEIGHT = 1080
    const val DEFAULT_FPS = 30

    /**
     * 1080p is the default: it streamed at about 28 fps on a Mac, and 4K over USB 2.0 is
     * unproven. MJPEG wins over YUYV, because raw YUYV at 1080p cannot fit through USB 2.0
     * at a usable rate. Within the chosen size, the rate nearest 30 fps wins (29.97 is
     * reported as 29 by the library), the lower rate on a tie.
     */
    fun pickDefault(options: List<UvcStreamOption>): UvcStreamOption? {
        if (options.isEmpty()) return null
        val pool = options.filter { it.format == UvcFrameFormat.Mjpeg }.ifEmpty { options }
        val atDefault = pool.filter { it.width == DEFAULT_WIDTH && it.height == DEFAULT_HEIGHT }
        val sizePool = atDefault.ifEmpty {
            val fitting = pool.filter { it.height <= DEFAULT_HEIGHT }
            if (fitting.isNotEmpty()) {
                val best = fitting.maxOf { it.width * it.height }
                fitting.filter { it.width * it.height == best }
            } else {
                val smallest = pool.minOf { it.width * it.height }
                pool.filter { it.width * it.height == smallest }
            }
        }
        return sizePool.minWith(
            compareBy<UvcStreamOption> { kotlin.math.abs(it.fps - DEFAULT_FPS) }.thenBy { it.fps },
        )
    }

    /** MJPEG first, then largest size, then highest rate: the order the picker shows. */
    fun sorted(options: List<UvcStreamOption>): List<UvcStreamOption> =
        options.distinct().sortedWith(
            compareBy<UvcStreamOption> { it.format.ordinal }
                .thenByDescending { it.width * it.height }
                .thenByDescending { it.fps },
        )
}
