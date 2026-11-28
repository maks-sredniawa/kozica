package app.kozica.data.hikes

import app.kozica.data.BikeRouteKind
import app.kozica.data.KindTally
import app.kozica.data.Mode
import app.kozica.data.routes.DEAD_BAND_METRES
import app.kozica.data.routes.Router
import app.kozica.data.routes.TrailNetwork
import app.kozica.data.routes.offNetworkMetresPerSecondIn
import app.kozica.data.routes.ridingStretch
import kotlin.math.abs

/** docs/phase-7c.md § 5. */
const val RIDE_MATCH_METRES = 30.0

/** The Bike route edge a piece matched, with what the riding rule reads of it and its kinds, `SET_TOURING`, `SET_MTB` or both. */
data class RideEdge(
    val edge: Int,
    val surface: Int,
    val mtb: Int,
    val mtbUp: Int,
    val kinds: Int,
)

/** One piece of a Ride's Track, between two neighbouring fixes: on a Bike route edge, or off the Bike routes when [on] is null. */
data class RidePiece(
    val metres: Double,
    val on: RideEdge?,
) {
    val edge: Int? get() = on?.edge
}

/** The rule's time for a Ride, null unless every point has the grid's height, and the kind of Pace it teaches. */
data class RideTiming(
    val ruleSeconds: Double?,
    val kind: BikeRouteKind,
)

/** Each stretch's pieces, each matched by its midpoint to the nearest Bike route edge within [RIDE_MATCH_METRES]. */
fun Router.matchRide(track: Track): List<List<RidePiece>> =
    track.map { stretch ->
        stretch.zipWithNext { a, b ->
            val snap = nearest((a.latitude + b.latitude) / 2, (a.longitude + b.longitude) / 2, Mode.CYCLING)
            RidePiece(
                Router.metres(a.latitude, a.longitude, b.latitude, b.longitude),
                snap?.takeIf { it.metresAway <= RIDE_MATCH_METRES }?.let { network.rideEdge(it.edge) },
            )
        }
    }

/** Every piece off the Bike routes, as a build without the network has to take them. */
fun Track.offTheBikeRoutes(): List<List<RidePiece>> =
    map { stretch ->
        stretch.zipWithNext { a, b -> RidePiece(Router.metres(a.latitude, a.longitude, b.latitude, b.longitude), null) }
    }

private fun TrailNetwork.rideEdge(edge: Int) =
    RideEdge(
        edge,
        edgeSurface[edge].toInt(),
        edgeMtb[edge].toInt(),
        edgeMtbUphill[edge].toInt(),
        edgeSets[edge].toInt() and (TrailNetwork.SET_TOURING or TrailNetwork.SET_MTB),
    )

/**
 * docs/phase-7c.md § 5: each stretch timed alone, its height changes found by the dead band over the
 * grid's [heights] as a Hike's are, each change shared among the pieces it spans by their length.
 * A matched piece is timed by `ridingStretch()`, one off the Bike routes at the planner's join speed.
 *
 * @param pieces this Track's, one list per stretch, as [matchRide] gives them.
 * @param heights one per point of this Track in order.
 */
fun Track.rideTiming(
    pieces: List<List<RidePiece>>,
    heights: List<Height?>,
): RideTiming {
    require(pieces.size == size) { "one list of pieces per stretch" }
    val tally = KindTally()
    pieces.flatten().forEach { piece -> piece.on?.let { tally.add(it.kinds, piece.metres) } }
    if (heights.size != sumOf { it.size }) return RideTiming(null, tally.kind)
    val grid = heights.map { it?.takeIf { h -> h.source == HeightSource.GRID }?.metres }
    if (grid.any { it == null }) return RideTiming(null, tally.kind)
    var at = 0
    var seconds = 0.0
    for ((stretch, stretchPieces) in zip(pieces)) {
        seconds += stretchSeconds(stretchPieces, grid.subList(at, at + stretch.size).map { it!! })
        at += stretch.size
    }
    return RideTiming(seconds, tally.kind)
}

private val OFF_ROUTE_METRES_PER_SECOND = offNetworkMetresPerSecondIn(Mode.CYCLING)

private fun stretchSeconds(
    pieces: List<RidePiece>,
    heights: List<Double>,
): Double {
    if (pieces.isEmpty()) return 0.0
    var seconds = 0.0
    var reference = heights.first()
    var runStart = 0
    for (i in 1 until heights.size) {
        val change = heights[i] - reference
        if (abs(change) < DEAD_BAND_METRES && i < heights.size - 1) continue
        val run = pieces.subList(runStart, i)
        val runMetres = run.sumOf { it.metres }
        for (piece in run) {
            val on = piece.on
            seconds +=
                if (on == null) {
                    piece.metres / OFF_ROUTE_METRES_PER_SECOND
                } else if (runMetres > 0) {
                    ridingStretch(piece.metres, change * piece.metres / runMetres, on.surface, on.mtb, on.mtbUp)
                } else {
                    0.0
                }
        }
        reference = heights[i]
        runStart = i
    }
    return seconds
}
