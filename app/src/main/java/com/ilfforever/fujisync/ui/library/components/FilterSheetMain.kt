package com.ilfforever.fujisync.ui.library.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** The library's sort orders, in the order the sheet lists them. Keys match the view model's. */
internal val LibrarySortOptions = listOf(
    "NEWEST" to "Newest first",
    "OLDEST" to "Oldest first",
    "NAME_ASC" to "Name A to Z",
    "NAME_DESC" to "Name Z to A",
)

/** Which filter a Show row opens. */
internal enum class FilterPicker(val title: String) {
    FilmSim("Film simulation"),
    Photos("Photos"),
    Group("Group"),
    Source("Source"),
}

/**
 * The first page of the filter sheet: a title with Clear, the sort list, then the Show list,
 * where each filter row says what it's set to and opens its own picker.
 */
@Composable
internal fun FilterSheetMain(
    sortBy: String,
    onChangeSort: (String) -> Unit,
    filterFavorites: Boolean,
    onToggleFilterFavorites: () -> Unit,
    filmSimValue: String?,
    photosValue: String?,
    groupValue: String?,
    sourceValue: String?,
    showGroup: Boolean,
    showSource: Boolean,
    activeFilterCount: Int,
    onClearFilters: () -> Unit,
    onOpenPicker: (FilterPicker) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Filter and sort", fontFamily = SansFamily, fontSize = 24.sp, color = TextPrimary, modifier = Modifier.weight(1f))
            if (activeFilterCount > 0) {
                Text(
                    text = "Clear",
                    fontFamily = SansFamily,
                    fontSize = 15.sp,
                    color = Gold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onClearFilters)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                )
            }
        }

        SectionLabel(text = "Sort by", modifier = Modifier.padding(start = 4.dp, top = 20.dp, bottom = 10.dp))
        FilterRowGroup(
            rows = LibrarySortOptions.map { (key, label) ->
                @Composable { FilterChoiceRow(label = label, selected = sortBy == key, onClick = { onChangeSort(key) }) }
            },
        )

        SectionLabel(text = "Show", modifier = Modifier.padding(start = 4.dp, top = 20.dp, bottom = 10.dp))
        val showRows = buildList<@Composable () -> Unit> {
            add { FilterSwitchRow(title = "Favorites only", checked = filterFavorites, onToggle = onToggleFilterFavorites) }
            add { FilterValueRow(title = "Film simulation", value = filmSimValue, onClick = { onOpenPicker(FilterPicker.FilmSim) }) }
            add { FilterValueRow(title = "Photos", value = photosValue, onClick = { onOpenPicker(FilterPicker.Photos) }) }
            if (showGroup) add { FilterValueRow(title = "Group", value = groupValue, onClick = { onOpenPicker(FilterPicker.Group) }) }
            if (showSource) add { FilterValueRow(title = "Source", value = sourceValue, onClick = { onOpenPicker(FilterPicker.Source) }) }
        }
        FilterRowGroup(rows = showRows)
    }
}
