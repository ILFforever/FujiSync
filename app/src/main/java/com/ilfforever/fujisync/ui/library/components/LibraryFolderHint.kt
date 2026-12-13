package com.ilfforever.fujisync.ui.library.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim

/** The line under the album list that tells people how to reach a folder's settings. */
@Composable
internal fun LibraryFolderHint(modifier: Modifier = Modifier) {
    Text(
        text = "Press and hold a folder for its settings.",
        fontFamily = SansFamily,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = TextDim,
        modifier = modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 8.dp),
    )
}
