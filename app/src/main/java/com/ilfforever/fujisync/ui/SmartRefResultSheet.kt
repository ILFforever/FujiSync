package com.ilfforever.fujisync.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ilfforever.fujisync.ui.components.IconImage
import com.ilfforever.fujisync.ui.components.PanelButton
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.components.SheetDifferencesRow
import com.ilfforever.fujisync.ui.components.SheetNote
import com.ilfforever.fujisync.ui.components.SheetPanel
import com.ilfforever.fujisync.ui.components.SheetPanelDivider
import com.ilfforever.fujisync.ui.model.DuplicateMatchKind
import com.ilfforever.fujisync.ui.model.SmartRefResult
import com.ilfforever.fujisync.ui.model.recipeDifferences
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The library recipe a photo's settings matched. The photo and the recipe sit in one panel
 * with a Differences row (photo against recipe) that opens on tap. The picked action runs
 * once the sheet has slid away; closing it any other way calls [onDismiss].
 */
@Composable
internal fun SmartRefResultSheet(
    result: SmartRefResult,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    onScanAnother: (() -> Unit)? = null,
) {
    var pick by remember { mutableStateOf<(() -> Unit)?>(null) }
    val recipe = result.matchedRecipe
    val differences = remember(result) { result.photoRecipe?.let { recipeDifferences(recipe, it) } }
    val matchWord = when (result.matchKind) {
        DuplicateMatchKind.ExactSettings -> "exact match"
        DuplicateMatchKind.SameName -> "name match"
        DuplicateMatchKind.Similar -> "close match"
    }
    val note = when {
        result.isAlreadyRef -> "This photo is already a reference image on ${recipe.name}."
        result.fullAtLimit != null ->
            "This photo can't be added. ${recipe.name} is at its limit of ${result.fullAtLimit} " +
                "${if (result.fullAtLimit == 1) "photo" else "photos"}. " +
                "Remove one from the recipe, or raise the photo limit in Settings."
        else -> "This photo goes on ${recipe.name} as a reference image."
    }

    PopupSheet(
        label = "Smart reference",
        title = "Recipe found",
        line = "The photo's settings match one in your library.",
        onDismiss = { pick?.invoke() ?: onDismiss() },
    ) { sheet ->
        fun choose(action: () -> Unit) {
            if (pick != null) return
            pick = action
            sheet.dismiss()
        }
        SheetPanel(modifier = Modifier.padding(top = 18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)).background(Border),
                ) {
                    AsyncImage(
                        model = result.localImageUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipe.name,
                        fontFamily = SansFamily,
                        fontSize = 15.sp,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${recipe.sim} · $matchWord",
                        fontFamily = SansFamily,
                        fontSize = 13.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (differences != null) {
                SheetPanelDivider()
                SheetDifferencesRow(differences = differences, beforeLabel = "Recipe", afterLabel = "Photo")
            }
        }
        SheetNote(text = note, modifier = Modifier.padding(top = 12.dp))
        Spacer(Modifier.height(20.dp))
        PrimaryCTA(
            label = if (result.canAdd) "Add to ${recipe.name}" else "Done",
            onClick = { choose(if (result.canAdd) onConfirm else onDismiss) },
        )
        if (onScanAnother != null) {
            PanelButton(
                label = if (result.canAdd) "Add and scan another" else "Scan another photo",
                onClick = { choose(onScanAnother) },
                icon = IconImage,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )
        }
    }
}
