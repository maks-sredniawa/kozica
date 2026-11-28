package app.kozica.ui.map

import kotlin.math.ceil
import kotlin.math.min

/** A camera fit's padding in pixels, in the order `newLatLngBounds` takes it. */
data class FitPadding(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
)

/**
 * Clear of the [rows] over the map's top and a [margin] beyond them, five below for the buttons and the
 * credit. Where that leaves less than [LEAST_FRAME] of the map, the margins give way, and only then the
 * rows: MapLibre answers a fit with no room by showing everything.
 */
fun fitPadding(
    mapHeight: Int,
    rows: Int,
    margin: Int,
): FitPadding {
    val full = FitPadding(margin, rows + margin, margin, margin * BOTTOM_MARGINS)
    val least = ceil(mapHeight * LEAST_FRAME).toInt()
    if (mapHeight - full.top - full.bottom >= least) return full
    val padding = (mapHeight - least).coerceAtLeast(0)
    val clear = min(rows, padding)
    val margins = padding - clear
    val top = margins / (BOTTOM_MARGINS + 1)
    return FitPadding(margin, clear + top, margin, margins - top)
}

private const val BOTTOM_MARGINS = 5
private const val LEAST_FRAME = 0.4
