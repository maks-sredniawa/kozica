package app.kozica.ui.map

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import app.kozica.R
import app.kozica.data.BikeRouteFilter
import app.kozica.data.Mode
import app.kozica.theme.Spacing
import app.kozica.ui.common.either

/** The row that closes the search results, switching to [mode] and keeping the text. */
@Composable
fun OtherModeHint(
    mode: Mode,
    matches: Int,
    onSwitch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (matches == 0) return
    Text(
        pluralStringResource(
            mode.either(R.plurals.search_hint_trails, R.plurals.search_hint_bike_routes),
            matches,
            matches,
        ),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onSwitch, role = Role.Button)
                .padding(horizontal = Spacing.base, vertical = Spacing.snug),
    )
}

/** The Mode row (docs/phase-7c.md § 8): one line in every language. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModeSwitch(
    mode: Mode,
    filter: BikeRouteFilter,
    onMode: (Mode) -> Unit,
    onFilter: (BikeRouteFilter) -> Unit,
    layersHidden: Boolean,
    layersShown: Boolean,
    onLayers: () -> Unit,
    modifier: Modifier = Modifier,
    layersButton: Boolean = true,
    layersFocus: FocusRequester = FocusRequester.Default,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.tight),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        SingleChoiceSegmentedButtonRow {
            Mode.entries.forEachIndexed { index, each ->
                val label = stringResource(if (each == Mode.HIKING) R.string.mode_hiking else R.string.mode_cycling)
                SegmentedButton(
                    selected = mode == each,
                    onClick = { onMode(each) },
                    shape = SegmentedButtonDefaults.itemShape(index, Mode.entries.size),
                    colors =
                        SegmentedButtonDefaults.colors(
                            inactiveContainerColor = MaterialTheme.colorScheme.surface,
                        ),
                    icon = {},
                    label = {
                        Icon(
                            painterResource(if (each == Mode.HIKING) R.drawable.ic_hike else R.drawable.ic_bike),
                            contentDescription = label,
                        )
                    },
                    modifier = Modifier.width(LocalMinimumInteractiveComponentSize.current),
                )
            }
        }
        Box(Modifier.weight(1f)) { if (mode == Mode.CYCLING) FilterMenu(filter, onFilter) }
        if (layersButton) {
            MapLayersButton(
                anyHidden = layersHidden,
                open = layersShown,
                onClick = onLayers,
                modifier = Modifier.focusRequester(layersFocus),
            )
        }
    }
}

/** A menu's trigger, not a toggle: the chip names the current filter and opens the three. */
@Composable
private fun FilterMenu(
    filter: BikeRouteFilter,
    onFilter: (BikeRouteFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val label = stringResource(filter.label)
    val description = stringResource(R.string.filter_menu, label)
    Box(modifier) {
        AssistChip(
            onClick = { expanded = true },
            label = { Text(label, Modifier.clearAndSetSemantics {}, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) },
            colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier =
                Modifier.semantics {
                    role = Role.DropdownList
                    contentDescription = description
                    if (expanded) {
                        collapse {
                            expanded = false
                            true
                        }
                    } else {
                        expand {
                            expanded = true
                            true
                        }
                    }
                },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            BikeRouteFilter.entries.forEach { each ->
                DropdownMenuItem(
                    text = { Text(stringResource(each.label)) },
                    onClick = {
                        expanded = false
                        onFilter(each)
                    },
                    trailingIcon =
                        if (each == filter) {
                            { Icon(Icons.Filled.Check, contentDescription = null) }
                        } else {
                            null
                        },
                    modifier = Modifier.semantics { selected = each == filter },
                )
            }
        }
    }
}

private val BikeRouteFilter.label: Int
    get() =
        when (this) {
            BikeRouteFilter.ALL -> R.string.filter_all
            BikeRouteFilter.TOURING -> R.string.filter_touring
            BikeRouteFilter.MTB -> R.string.filter_mtb
        }
