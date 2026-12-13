package com.ilfforever.fujisync.ui.editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.editor.EditorTextField
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** The editor's top card: the recipe name, its notes and its reference photos. */
@Composable
internal fun EditorNameCard(
    name: String,
    onNameChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    referenceImageUris: List<String>,
    maxReferenceImages: Int,
    onAddReferenceImage: () -> Unit,
    onRemoveReferenceImage: (String) -> Unit,
    onReorderReferenceImages: (Int, Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow)
            .border(1.dp, Border, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        EditorTextField(
            value = name,
            onValueChange = onNameChange,
            placeholder = "Recipe name",
            textStyle = TextStyle(
                fontFamily = SansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                color = TextPrimary,
            ),
        )
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(if (name.isBlank()) Border else Gold.copy(alpha = 0.6f)))
        Spacer(Modifier.height(16.dp))
        EditorTextField(
            value = description,
            onValueChange = onDescriptionChange,
            placeholder = "Notes, or what the look is for",
            singleLine = false,
            minHeight = 72.dp,
            textStyle = TextStyle(
                fontFamily = SansFamily,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = TextPrimary,
            ),
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(PanelHigh)
                .padding(12.dp),
        )
        EditorReferenceImages(
            referenceImageUris = referenceImageUris,
            maxReferenceImages = maxReferenceImages,
            onAddReferenceImage = onAddReferenceImage,
            onRemoveReferenceImage = onRemoveReferenceImage,
            onReorderReferenceImages = onReorderReferenceImages,
        )
    }
}
