package com.ilfforever.fujisync.ui.monitor

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.ilfforever.fujisync.data.monitor.FrameProcessor
import com.ilfforever.fujisync.data.monitor.LutLibrary
import com.ilfforever.fujisync.data.monitor.MonitorTools
import com.ilfforever.fujisync.data.monitor.MonitorToolsStore
import com.ilfforever.fujisync.data.monitor.ProcessedFrame
import com.ilfforever.fujisync.data.monitor.PunchIn
import com.ilfforever.fujisync.data.monitor.ReferenceFrameStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The Monitor tools' state: which tools are on, the imported LUTs, and the live view frames
 * with the pixel tools applied. Frames are processed one at a time on a background thread;
 * when the phone falls behind, it skips to the newest frame rather than queueing.
 *
 * Everything here runs on the phone. Nothing is sent to the camera.
 */
class MonitorToolsHolder(
    context: Context,
    private val scope: CoroutineScope,
    private val frames: StateFlow<Bitmap?>,
) {
    private val store = MonitorToolsStore(context)
    private val library = LutLibrary(context)
    private val processor = FrameProcessor()

    private val _tools = MutableStateFlow(store.load())
    val tools: StateFlow<MonitorTools> = _tools.asStateFlow()

    private val _luts = MutableStateFlow<List<String>>(emptyList())
    val luts: StateFlow<List<String>> = _luts.asStateFlow()

    /** A line about the last LUT import or load that went wrong, or null. */
    private val _lutMessage = MutableStateFlow<String?>(null)
    val lutMessage: StateFlow<String?> = _lutMessage.asStateFlow()

    private val _processed = MutableStateFlow<ProcessedFrame?>(null)
    /** The newest frame with the pixel tools applied, or null when no pixel tool is on. */
    val processed: StateFlow<ProcessedFrame?> = _processed.asStateFlow()

    private val _punchIn = MutableStateFlow(PunchIn())
    /** Punch-in on the tether picture. Not kept between visits: the page opens on the whole frame. */
    val punchIn: StateFlow<PunchIn> = _punchIn.asStateFlow()

    private val referenceStore = ReferenceFrameStore(context)
    private val _reference = MutableStateFlow<Bitmap?>(null)
    /** The saved frame laid over the picture for shot matching, or null when none is saved. */
    val reference: StateFlow<Bitmap?> = _reference.asStateFlow()

    @Volatile
    private var lutTable: IntArray? = null

    init {
        scope.launch(Dispatchers.IO) {
            _luts.value = library.names()
            _tools.value.lut?.let(::loadLut)
            _reference.value = referenceStore.load()
        }
        scope.launch(Dispatchers.Default) {
            combine(frames, _tools) { frame, tools -> frame to tools }
                .conflate()
                .collect { (frame, tools) ->
                    _processed.value = if (frame == null || !tools.touchesPixels) {
                        null
                    } else {
                        runCatching { processor.process(frame, tools, lutTable) }.getOrNull()
                    }
                }
        }
    }

    /** Steps the zoom button: whole frame, 2x, 4x, then back. */
    fun cyclePunchIn() = _punchIn.update { it.next() }

    /** Moves the punched-in view by a share of the picture area. */
    fun panPunchIn(dx: Float, dy: Float) = _punchIn.update { it.pan(dx, dy) }

    fun resetPunchIn() {
        _punchIn.value = PunchIn()
    }

    /**
     * Saves the frame on screen, as the camera sent it (no LUT or aids), as the reference, and
     * shows it at half strength if it was hidden.
     */
    fun grabReference() {
        val frame = frames.value ?: return
        val copy = frame.copy(Bitmap.Config.ARGB_8888, false) ?: return
        _reference.value = copy
        if (_tools.value.referenceOpacity == 0) commit(_tools.value.copy(referenceOpacity = 50))
        scope.launch(Dispatchers.IO) { referenceStore.save(copy) }
    }

    fun clearReference() {
        _reference.value = null
        commit(_tools.value.copy(referenceOpacity = 0))
        scope.launch(Dispatchers.IO) { referenceStore.clear() }
    }

    fun update(change: (MonitorTools) -> MonitorTools) {
        val next = change(_tools.value)
        if (next.lut != _tools.value.lut) {
            chooseLut(next.lut)
            return
        }
        commit(next)
    }

    /** Previews [name] over the picture, or turns the LUT off when null. */
    fun chooseLut(name: String?) {
        if (name == null) {
            lutTable = null
            commit(_tools.value.copy(lut = null))
            return
        }
        scope.launch(Dispatchers.IO) { loadLut(name) }
    }

    fun importLut(uri: Uri) {
        scope.launch(Dispatchers.IO) {
            library.import(uri)
                .onSuccess { name ->
                    _luts.value = library.names()
                    loadLut(name)
                }
                .onFailure { _lutMessage.value = it.message ?: "That file could not be read as a .cube LUT." }
        }
    }

    fun removeLut(name: String) {
        scope.launch(Dispatchers.IO) {
            library.delete(name)
            _luts.value = library.names()
            if (_tools.value.lut == name) chooseLut(null)
        }
    }

    fun dismissLutMessage() {
        _lutMessage.value = null
    }

    /** Builds the preview table off the main thread, then switches to it. */
    private fun loadLut(name: String) {
        library.load(name)
            .onSuccess { lut ->
                lutTable = lut.previewTable()
                _lutMessage.value = null
                commit(_tools.value.copy(lut = name))
            }
            .onFailure {
                lutTable = null
                _lutMessage.value = "$name could not be read: ${it.message ?: "unknown error"}"
                commit(_tools.value.copy(lut = null))
            }
    }

    private fun commit(tools: MonitorTools) {
        _tools.update { tools }
        scope.launch(Dispatchers.IO) { store.save(tools) }
    }
}
