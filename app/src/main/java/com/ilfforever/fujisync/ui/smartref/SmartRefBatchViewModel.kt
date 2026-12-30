package com.ilfforever.fujisync.ui.smartref

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ilfforever.fujisync.data.exif.FujiExifReader
import com.ilfforever.fujisync.data.exif.toPreset
import com.ilfforever.fujisync.data.local.LocalStore
import com.ilfforever.fujisync.di.IoDispatcher
import com.ilfforever.fujisync.ui.library.LibraryStateHolder
import com.ilfforever.fujisync.ui.model.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Smart reference for several photos at once: reads each photo's settings, finds the library
 * recipe it was shot with, and adds each one to its own recipe once the matches are confirmed.
 * Nothing is copied or saved before [add]. A single photo still goes through ImportViewModel.
 */
@HiltViewModel
class SmartRefBatchViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val localStore: LocalStore,
    private val library: LibraryStateHolder,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val _state = MutableStateFlow<SmartRefBatchUiState>(SmartRefBatchUiState.Idle)
    val state: StateFlow<SmartRefBatchUiState> = _state.asStateFlow()

    private var reading: Job? = null

    fun read(uris: List<Uri>) {
        reading?.cancel()
        _state.value = SmartRefBatchUiState.Reading(current = 1, total = uris.size)
        reading = viewModelScope.launch(ioDispatcher) {
            val threshold = localStore.loadSettings().smartRefSimilarityPct / 100f
            val photos = uris.mapIndexed { index, uri ->
                ensureActive()
                _state.value = SmartRefBatchUiState.Reading(current = index + 1, total = uris.size)
                readPhoto(uri, threshold)
            }
            ensureActive()
            _state.value = SmartRefBatchUiState.Review(photos)
        }
    }

    private fun readPhoto(uri: Uri, threshold: Float): SmartRefPhoto {
        val exif = runCatching { FujiExifReader.readRecipe(appContext, uri) }.getOrNull()
            ?: return SmartRefPhoto(uri, match = null, readable = false)
        val recipe = exif.toPreset("").toUiModel().copy(slot = "")
        return SmartRefPhoto(uri, match = library.findDuplicate(recipe, threshold), readable = true)
    }

    fun toggle(photo: SmartRefPhoto) {
        _state.update { state ->
            if (state !is SmartRefBatchUiState.Review || state.adding) return@update state
            state.copy(photos = state.photos.map { if (it.uri == photo.uri) it.copy(included = !it.included) else it })
        }
    }

    fun add() {
        val review = _state.value as? SmartRefBatchUiState.Review ?: return
        if (review.adding || review.includedCount == 0) return
        _state.value = review.copy(adding = true)
        viewModelScope.launch(ioDispatcher) {
            val results = review.groups.map { addToRecipe(it) }
            _state.value = SmartRefBatchUiState.Done(
                SmartRefBatchReport(
                    added = results.sumOf { it.added },
                    recipes = results.count { it.added > 0 },
                    alreadyThere = results.sumOf { it.alreadyThere },
                    failed = results.sumOf { it.failed },
                    noRoom = results.sumOf { it.noRoom },
                    fullRecipes = results.flatMap { it.fullRecipes },
                ),
            )
        }
    }

    /** Copies one recipe's included photos in, leaving out repeats and any past the photo limit. */
    private suspend fun addToRecipe(group: SmartRefRecipeGroup): SmartRefBatchReport {
        val existing = library.referenceUrisFor(group.recipe.id)
        val fresh = mutableListOf<String>()
        var alreadyThere = 0
        var failed = 0
        var noRoom = 0
        for (photo in group.photos.filter { it.included }) {
            val copy = localStore.copyReferenceImage(photo.uri)
            if (copy == null) {
                failed++
                continue
            }
            val held = existing + fresh
            when {
                // deduplicate deletes the new copy itself when it returns one already held.
                localStore.deduplicateReferenceImage(copy, held) != copy -> alreadyThere++
                held.size >= library.maxReferenceImages -> {
                    localStore.deleteReferenceImageFile(copy)
                    noRoom++
                }
                else -> fresh += copy
            }
        }
        if (fresh.isNotEmpty()) library.applyReferenceImages(group.recipe.id, fresh)
        return SmartRefBatchReport(
            added = fresh.size,
            recipes = if (fresh.isEmpty()) 0 else 1,
            alreadyThere = alreadyThere,
            failed = failed,
            noRoom = noRoom,
            fullRecipes = if (noRoom > 0) listOf(group.recipe.name) else emptyList(),
        )
    }

    /** Stops reading, or closes the review or the report. Photos being added are left to finish. */
    fun close() {
        if ((_state.value as? SmartRefBatchUiState.Review)?.adding == true) return
        reading?.cancel()
        _state.value = SmartRefBatchUiState.Idle
    }
}
