package app.kozica.ui.map

/** How the map's own buttons fit between the Mode row and the credit, which a sheet over a small screen squeezes. */
internal enum class ControlsRoom {
    STACKED,
    ONE_ROW,

    /** Not even one row: whichever of the layers button and these the open sheet does not need gives way. */
    NONE,
}

internal fun controlsRoom(
    map: Int,
    rows: Int,
    credit: Int,
    button: Int,
    gap: Int,
): ControlsRoom {
    val left = map - rows - credit - 2 * gap
    return when {
        map == 0 || left >= 2 * (button + gap) -> ControlsRoom.STACKED
        left >= button + gap -> ControlsRoom.ONE_ROW
        else -> ControlsRoom.NONE
    }
}
