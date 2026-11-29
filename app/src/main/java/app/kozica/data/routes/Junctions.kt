package app.kozica.data.routes

import app.kozica.data.BikeRouteFilter
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos

/** What the Route does at a Junction, by the signed change of bearing there (docs/phase-7d.md § 3). */
enum class Turn {
    STRAIGHT,
    SLIGHT_LEFT,
    SLIGHT_RIGHT,
    LEFT,
    RIGHT,
    SHARP_LEFT,
    SHARP_RIGHT,
}

/** The Bike route or Trail a Route turns onto: [colour] is [TrailColour.OTHER] for one with no marking colour. */
data class Marking(
    val colour: TrailColour,
    val mtb: Boolean = false,
)

/**
 * A Junction of docs/phase-7d.md § 3, [metres] along the Route's line.
 *
 * @param leaves whether no Bike route or Trail the Route was on goes on past [node].
 * @param onto what it leaves onto, the one ridden furthest from [node]; null where it does not leave, or
 *   leaves onto none.
 */
data class Junction(
    val node: Int,
    val metres: Double,
    val turn: Turn,
    val leaves: Boolean,
    val onto: Marking?,
)

/**
 * Every Junction of [planned], in order. [routesOfEdge] names every route on an edge, Trails and Bike routes
 * alike; [colourOf] is null for an id that is not the Route's Mode's, which is how the other Mode's routes on
 * a shared edge are left out of the leaving test.
 */
fun junctionsOf(
    planned: PlannedRoute,
    network: TrailNetwork,
    filter: BikeRouteFilter,
    routesOfEdge: (Int) -> LongArray,
    colourOf: (Long) -> TrailColour?,
    isMtb: (Long) -> Boolean = { false },
): List<Junction> {
    val travel = Travel(network, planned.mode, filter)
    val colours = HashMap<Long, TrailColour?>()

    fun routes(edge: Int): List<Long> = routesOfEdge(edge).filter { colours.getOrPut(it) { colourOf(it) } != null }

    val junctions = mutableListOf<Junction>()
    var matched = -1
    for (leg in planned.legs) {
        val steps = leg?.steps ?: continue
        val walk = LegWalk(network, steps)
        for (k in 0 until steps.lastIndex) {
            val before = steps[k]
            val after = steps[k + 1]
            val node = if (before.forward) network.edgeTo[before.edge] else network.edgeFrom[before.edge]
            matched = matchNode(planned.line, network.nodeLat[node] * 1e-7, network.nodeLon[node] * 1e-7, matched)
            if (degree(network, travel, node) < JUNCTION_DEGREE) continue
            val at = walk.boundary[k]
            val turn = turnOf(walk.bearing(at - BEARING_REACH_METRES, at), walk.bearing(at, at + BEARING_REACH_METRES))
            val wasOn = routes(before.edge)
            val nowOn = routes(after.edge)
            val leaves = wasOn.isNotEmpty() && wasOn.none { it in nowOn }
            if (turn == Turn.STRAIGHT && !leaves) continue
            val onto =
                if (leaves) {
                    nowOn
                        .maxByOrNull { id -> riddenOn(network, steps, k + 1, id, routesOfEdge) }
                        ?.let { Marking(colours[it] ?: TrailColour.OTHER, isMtb(it)) }
                } else {
                    null
                }
            junctions += Junction(node, planned.line[matched].metres, turn, leaves, onto)
        }
    }
    return junctions
}

internal fun turnOf(
    bearingIn: Double,
    bearingOut: Double,
): Turn {
    val change = ((bearingOut - bearingIn) % 360 + 540) % 360 - 180
    val size = abs(change)
    val right = change > 0
    return when {
        size < STRAIGHT_UNDER_DEGREES -> Turn.STRAIGHT
        size <= SLIGHT_UP_TO_DEGREES -> if (right) Turn.SLIGHT_RIGHT else Turn.SLIGHT_LEFT
        size <= TURN_UP_TO_DEGREES -> if (right) Turn.RIGHT else Turn.LEFT
        else -> if (right) Turn.SHARP_RIGHT else Turn.SHARP_LEFT
    }
}

private fun degree(
    network: TrailNetwork,
    travel: Travel,
    node: Int,
): Int =
    (network.adjacencyStart[node] until network.adjacencyStart[node + 1])
        .count { travel.allows(network.adjacentEdges[it]) }

/** Metres the Route stays on route [id] from step [from] of its leg. */
private fun riddenOn(
    network: TrailNetwork,
    steps: List<Step>,
    from: Int,
    id: Long,
    routesOfEdge: (Int) -> LongArray,
): Double {
    var metres = 0.0
    for (k in from until steps.size) {
        val step = steps[k]
        if (id !in routesOfEdge(step.edge)) break
        metres += abs(step.to - step.from) * network.edgeLength[step.edge]
    }
    return metres
}

/**
 * The line's sample at [latitude], [longitude] after the one matched before it: the nearest of the first run
 * within [MATCH_METRES], so a node passed twice is matched at each pass in turn. Every node between two steps
 * is matched, a Junction or not, so a pass that is no Junction still moves the search past itself.
 */
private fun matchNode(
    line: List<RouteSample>,
    latitude: Double,
    longitude: Double,
    after: Int,
): Int {
    var best = -1
    var bestMetres = Double.MAX_VALUE
    for (k in after + 1 until line.size) {
        val away = Router.metres(latitude, longitude, line[k].latitude, line[k].longitude)
        if (away <= MATCH_METRES) {
            if (away < bestMetres) {
                best = k
                bestMetres = away
            }
        } else if (best >= 0) {
            return best
        }
    }
    if (best >= 0) return best
    return (maxOf(after, 0) until line.size).minByOrNull {
        Router.metres(latitude, longitude, line[it].latitude, line[it].longitude)
    } ?: maxOf(after, 0)
}

/** A leg's steps as one line, so a bearing measured past a short edge walks on into the next. */
private class LegWalk(
    network: TrailNetwork,
    steps: List<Step>,
) {
    private val latitude = mutableListOf<Double>()
    private val longitude = mutableListOf<Double>()
    private val metres = mutableListOf<Double>()

    /** Metres along this walk to the end of each step. */
    val boundary = DoubleArray(steps.size)

    init {
        for ((k, step) in steps.withIndex()) {
            val first = network.edgeFirstPoint[step.edge]
            val along = network.along(step.edge)
            val total = along.last()
            val low = minOf(step.from, step.to) * total
            val high = maxOf(step.from, step.to) * total
            val inside = along.indices.filter { along[it] > low && along[it] < high }
            add(network, first, along, step.from * total)
            for (i in if (step.forward) inside else inside.reversed()) {
                add(network.pointLat[first + i] * 1e-7, network.pointLon[first + i] * 1e-7)
            }
            add(network, first, along, step.to * total)
            boundary[k] = metres.last()
        }
    }

    private fun add(
        network: TrailNetwork,
        first: Int,
        along: DoubleArray,
        at: Double,
    ) {
        val k = (1 until along.size).firstOrNull { along[it] >= at } ?: (along.size - 1)
        val span = along[k] - along[k - 1]
        val t = if (span == 0.0) 0.0 else ((at - along[k - 1]) / span).coerceIn(0.0, 1.0)
        val lat = network.pointLat[first + k - 1] + (network.pointLat[first + k] - network.pointLat[first + k - 1]) * t
        val lon = network.pointLon[first + k - 1] + (network.pointLon[first + k] - network.pointLon[first + k - 1]) * t
        add(lat * 1e-7, lon * 1e-7)
    }

    private fun add(
        lat: Double,
        lon: Double,
    ) {
        val step = if (metres.isEmpty()) 0.0 else Router.metres(latitude.last(), longitude.last(), lat, lon)
        if (metres.isNotEmpty() && step == 0.0) return
        latitude += lat
        longitude += lon
        metres += (metres.lastOrNull() ?: 0.0) + step
    }

    /** Degrees clockwise from north, from the point [from] metres along to the one [to] metres along. */
    fun bearing(
        from: Double,
        to: Double,
    ): Double {
        val (lat1, lon1) = at(from)
        val (lat2, lon2) = at(to)
        val east = (lon2 - lon1) * cos(lat1 * PI / 180)
        val north = lat2 - lat1
        return (atan2(east, north) * 180 / PI + 360) % 360
    }

    private fun at(along: Double): Pair<Double, Double> {
        if (metres.size == 1) return latitude[0] to longitude[0]
        val clamped = along.coerceIn(0.0, metres.last())
        val k = metres.indexOfFirst { it >= clamped }.coerceIn(1, metres.lastIndex)
        val span = metres[k] - metres[k - 1]
        val t = if (span == 0.0) 0.0 else (clamped - metres[k - 1]) / span
        return latitude[k - 1] + (latitude[k] - latitude[k - 1]) * t to
            longitude[k - 1] + (longitude[k] - longitude[k - 1]) * t
    }
}

/** docs/phase-7d.md § 3's thresholds, provisional until the replayed rides (R2) and a real one (R6). */
internal const val BEARING_REACH_METRES = 20.0
internal const val STRAIGHT_UNDER_DEGREES = 20.0
internal const val SLIGHT_UP_TO_DEGREES = 45.0
internal const val TURN_UP_TO_DEGREES = 120.0
private const val JUNCTION_DEGREE = 3

/** The line drops vertices under 0.5 m apart, so a node is at most that far from a sample. */
private const val MATCH_METRES = 1.0
