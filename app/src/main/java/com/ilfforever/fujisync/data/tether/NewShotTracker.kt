package com.ilfforever.fujisync.data.tether

/**
 * Remembers which camera objects FujiSync has already seen, so only shots taken after the page
 * opened are pulled. Pure bookkeeping with no USB, so it is unit tested on its own.
 *
 * The camera lists every object it holds (GetObjectHandles). The first list becomes the
 * baseline: whatever was already there (older files on the card, folders) is never downloaded.
 * After that, a handle that was not in any earlier list is a new shot. The live view frame
 * object is never a shot. This is the same approach libgphoto2 uses for Fujifilm bodies, which
 * often send no ObjectAdded event.
 */
class NewShotTracker(
    private val ignored: Set<Int> = setOf(TetherProtocol.LIVE_VIEW_HANDLE),
    private val maxTries: Int = DEFAULT_MAX_TRIES,
) {
    private val seen = HashSet<Int>()
    private val tries = HashMap<Int, Int>()

    var hasBaseline: Boolean = false
        private set

    /** Marks everything the camera already holds as seen. */
    fun setBaseline(handles: List<Int>) {
        seen += handles
        hasBaseline = true
    }

    /** Handles in [handles] that are new, in the camera's order. Before a baseline, none are. */
    fun unseen(handles: List<Int>): List<Int> {
        if (!hasBaseline) return emptyList()
        return handles.filter { it !in seen && it !in ignored }.distinct()
    }

    /**
     * Claims [handle] for download. Returns false when it was already claimed, is ignored, or
     * came before the baseline was set, so an event and a poll never pull the same shot twice.
     */
    fun claim(handle: Int): Boolean {
        if (!hasBaseline || handle in ignored || handle in seen) return false
        seen += handle
        tries[handle] = (tries[handle] ?: 0) + 1
        return true
    }

    /**
     * Hands a claimed handle back after the camera said it was busy, so the next poll tries it
     * again. Returns false once it has had [maxTries] tries; it then stays seen and is skipped.
     */
    fun retryLater(handle: Int): Boolean {
        if ((tries[handle] ?: 0) >= maxTries) return false
        seen -= handle
        return true
    }

    /**
     * Forgets [handle] after DeleteObject released it from the camera's tether buffer, so if the
     * body recycles handle numbers (e.g. 0x00000001) for the next shot it will still be pulled.
     */
    fun release(handle: Int) {
        seen -= handle
        tries -= handle
    }

    private companion object {
        const val DEFAULT_MAX_TRIES = 5
    }
}
