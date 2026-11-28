package app.kozica.data

import app.kozica.data.routes.TrailNetwork

/** The one switch the map, search, planning and recording all follow (`CONTEXT.md`). */
enum class Mode {
    HIKING,
    CYCLING,
    ;

    val other: Mode get() = if (this == HIKING) CYCLING else HIKING
}

/** The chips beside the switch in Cycling; `kind` is the tiles' own value, null for every Bike route. */
enum class BikeRouteFilter(
    val kind: String?,
) {
    ALL(null),
    TOURING("touring"),
    MTB("mtb"),
}

/** A Bike route's kind, which is also the kind of Pace a Ride teaches (docs/phase-7c.md § 5). */
enum class BikeRouteKind {
    TOURING,
    MTB,
}

/**
 * docs/phase-7c.md § 5's majority: MTB when more of the length lies on MTB routes alone than on Touring
 * routes alone, else Touring. Length on both kinds, or on neither, counts for neither side.
 */
class KindTally {
    private var touring = 0.0
    private var mtb = 0.0

    /** [metres] on an edge of [kinds], `TrailNetwork.SET_TOURING`, `SET_MTB`, both or neither. */
    fun add(
        kinds: Int,
        metres: Double,
    ) {
        val onTouring = kinds and TrailNetwork.SET_TOURING != 0
        val onMtb = kinds and TrailNetwork.SET_MTB != 0
        if (onTouring && !onMtb) touring += metres
        if (onMtb && !onTouring) mtb += metres
    }

    val kind: BikeRouteKind get() = if (mtb > touring) BikeRouteKind.MTB else BikeRouteKind.TOURING
}
