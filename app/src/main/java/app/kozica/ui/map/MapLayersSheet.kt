package app.kozica.ui.map

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import app.kozica.R
import app.kozica.data.MapDetail
import app.kozica.data.MapLayer
import app.kozica.data.Mode
import app.kozica.theme.Spacing
import app.kozica.ui.common.SwitchRow
import app.kozica.ui.common.either

/** Filled in the primary colour while anything is hidden, so a map with less on it says so. */
@Composable
internal fun MapLayersButton(
    anyHidden: Boolean,
    open: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val icon: @Composable () -> Unit = {
        Icon(painterResource(R.drawable.ic_layers), contentDescription = stringResource(R.string.map_layers))
    }
    val toggle = {
        onClick()
        true
    }
    val expandable = modifier.semantics { if (open) collapse(action = toggle) else expand(action = toggle) }
    if (anyHidden) {
        val state = stringResource(R.string.map_layers_some_hidden)
        FilledIconButton(onClick, expandable.semantics { stateDescription = state }, content = icon)
    } else {
        FilledTonalIconButton(onClick, expandable, content = icon)
    }
}

/** Three presets and a switch for each thing the map can leave out (docs/map-layers.md). */
@Composable
internal fun MapLayersSheet(
    hidden: Set<MapLayer>,
    mode: Mode,
    onShow: (MapLayer, Boolean) -> Unit,
    onDetail: (MapDetail) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(R.string.map_layers)
    Surface(
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0), bottomEnd = CornerSize(0)),
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth().semantics { paneTitle = title },
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = Spacing.base, end = Spacing.tight, top = Spacing.tight),
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.map_layers_close))
                }
            }
            Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = Spacing.base)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.tight),
                    modifier = Modifier.padding(horizontal = Spacing.base).selectableGroup(),
                ) {
                    MapDetail.entries.forEach { DetailChip(it, selected = hidden == it.hidden, onDetail) }
                }
                val row: @Composable (MapLayer, Int, Int?) -> Unit = { layer, title, subtitle ->
                    SwitchRow(
                        title = stringResource(title),
                        subtitle = subtitle?.let { stringResource(it) },
                        checked = layer !in hidden,
                        onChange = { onShow(layer, it) },
                    )
                }
                GroupTitle(R.string.map_layers_ground)
                row(MapLayer.LAND_COLOURS, R.string.map_layer_land, R.string.map_layer_land_hint)
                row(MapLayer.HILL_SHADING, R.string.map_layer_shading, null)
                row(MapLayer.CONTOUR_LINES, R.string.map_layer_contours, null)
                GroupTitle(R.string.map_layers_ways)
                row(MapLayer.UNMARKED_WAYS, R.string.map_layer_unmarked, null)
                GroupTitle(R.string.map_layers_routes)
                row(
                    MapLayer.OTHER_MODE,
                    mode.either(R.string.map_layer_bike_routes, R.string.map_layer_trails),
                    mode.either(R.string.map_layer_bike_routes_hint, R.string.map_layer_trails_hint),
                )
                row(MapLayer.BIKE_ROUTE_PLATES, R.string.map_layer_plates, null)
                GroupTitle(R.string.map_layers_places)
                row(MapLayer.PEAKS, R.string.map_layer_peaks, null)
                row(MapLayer.STOPS_AND_VIEWPOINTS, R.string.map_layer_stops, null)
                AlwaysShown()
            }
        }
    }
}

@Composable
private fun DetailChip(
    detail: MapDetail,
    selected: Boolean,
    onDetail: (MapDetail) -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = { onDetail(detail) },
        label = { Text(stringResource(detail.label)) },
        leadingIcon = if (selected) ({ Icon(Icons.Filled.Check, contentDescription = null) }) else null,
        modifier = Modifier.semantics { role = Role.RadioButton },
    )
}

@Composable
private fun GroupTitle(
    @StringRes title: Int,
) {
    Text(
        stringResource(title),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier =
            Modifier
                .padding(start = Spacing.base, end = Spacing.base, top = Spacing.snug)
                .semantics { heading() },
    )
}

@Composable
private fun AlwaysShown() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {}
                .padding(horizontal = Spacing.base, vertical = Spacing.snug),
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.map_layer_huts), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.map_layer_huts_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@get:StringRes
private val MapDetail.label: Int
    get() =
        when (this) {
            MapDetail.FULL -> R.string.map_detail_full
            MapDetail.CALM -> R.string.map_detail_calm
            MapDetail.PLAIN -> R.string.map_detail_plain
        }
