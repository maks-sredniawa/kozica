package app.kozica.data

/** What the Map layers sheet can hide (docs/map-layers.md); stored by name, as the list of what is hidden. */
enum class MapLayer {
    LAND_COLOURS,
    HILL_SHADING,
    CONTOUR_LINES,
    UNMARKED_WAYS,
    OTHER_MODE,
    BIKE_ROUTE_PLATES,
    PEAKS,
    STOPS_AND_VIEWPOINTS,
}

/** The sheet's presets; any other mix of [hidden] layers is the user's own and matches none. */
enum class MapDetail(
    val hidden: Set<MapLayer>,
) {
    FULL(emptySet()),
    CALM(
        setOf(
            MapLayer.CONTOUR_LINES,
            MapLayer.UNMARKED_WAYS,
            MapLayer.OTHER_MODE,
            MapLayer.BIKE_ROUTE_PLATES,
            MapLayer.STOPS_AND_VIEWPOINTS,
        ),
    ),
    PLAIN(CALM.hidden + MapLayer.LAND_COLOURS + MapLayer.HILL_SHADING),
}
