package com.ilfforever.fujisync.ui.camera.components

import com.ilfforever.fujisync.ui.theme.ControlBg
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel
import com.ilfforever.fujisync.ui.model.RecipeUiModel

/** Control fill used by the Compose a set rows and fields. */
internal val ComposeControlBg: Color get() = ControlBg

/** A library recipe placed into [slotLabel] of a composed set. */
internal fun LibraryRecipeUiModel.toSlotRecipe(slotLabel: String) = RecipeUiModel(
    libraryId = id,
    slot = slotLabel,
    name = name,
    sim = sim,
    pills = pills,
    description = description,
    effects = effects,
    tone = tone,
    wb = wb,
    saved = saved,
    sourceCameraName = sourceCameraName,
    sourceCameraModel = sourceCameraModel,
    sourceUsbId = sourceUsbId,
    sourceUrl = sourceUrl,
    sourceLabel = sourceLabel,
    referenceImageUris = referenceImageUris,
    groupIds = groupIds,
    favorite = favorite,
    isoMin = isoMin,
    isoMax = isoMax,
    exposureCompMin = exposureCompMin,
    exposureCompMax = exposureCompMax,
    sensorGens = sensorGens,
)

