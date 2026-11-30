package app.kozica.data.routes

import java.nio.ByteBuffer
import java.nio.ByteOrder

/** The colours the map draws a Trail in, by the name the build stores; [OTHER] is any colour outside the five, or none. */
enum class TrailColour(
    val stored: String,
) {
    RED("red"),
    BLUE("blue"),
    GREEN("green"),
    YELLOW("yellow"),
    BLACK("black"),
    OTHER("other"),
    ;

    companion object {
        fun of(stored: String?): TrailColour = entries.firstOrNull { it.stored == stored } ?: OTHER
    }
}

/** What the camera is fitted to when a selection is shown whole. */
interface Bounded {
    val south: Double
    val west: Double
    val north: Double
    val east: Double
}

/**
 * A row of `places.sqlite`'s `trails` table (docs/phase-6c.md § 2). [ascent] and [descent] are along the
 * walk, from its start to its end; walked the other way, the two swap.
 *
 * @param from the start a mapper wrote, null where none was written, and so [to].
 */
data class TrailFacts(
    val id: Long,
    val name: String?,
    val namePl: String?,
    val ref: String?,
    val colour: TrailColour,
    val symbol: String?,
    val from: String?,
    val to: String?,
    val longDistanceId: Long?,
    val longDistanceName: String?,
    val startLatitude: Double,
    val startLongitude: Double,
    val endLatitude: Double,
    val endLongitude: Double,
    val metres: Double,
    val ascent: Double,
    val descent: Double,
    val gaps: Int,
    override val south: Double,
    override val west: Double,
    override val north: Double,
    override val east: Double,
) : Bounded

/**
 * A Trail as the map shows it: its row, its walk as a line, and where it has neither a name nor ends a
 * mapper wrote, the places nearest the walk's two ends, for its title.
 */
data class TrailDetail(
    val facts: TrailFacts,
    val line: List<TrailPoint>,
    val nearestFrom: String? = null,
    val nearestTo: String? = null,
) {
    val id: Long get() = facts.id
}

/** One vertex of a Trail's walk, [metres] along it, the walk broken before it where the Trail has a gap. */
data class TrailPoint(
    val latitude: Double,
    val longitude: Double,
    val metres: Double,
    val heightMetres: Double,
    val breakBefore: Boolean,
)

/**
 * `trails.edges`, each route's walk as steps into the network's edges, and a Bike route's back walk where it is
 * not the walk turned (docs/phase-7b.md § 6): `scripts/build-network.py`'s `write_walks` is the other end of this
 * format, and `TrailWalksTest` holds the two together.
 */
class TrailWalks private constructor(
    private val ids: LongArray,
    private val firstStep: IntArray,
    private val stepCount: IntArray,
    private val backFirstStep: IntArray,
    private val backStepCount: IntArray,
    private val steps: IntArray,
) {
    val trailCount: Int get() = ids.size

    /** The Trail's steps in walking order, or null for a Trail this file does not hold. */
    fun steps(trail: Long): IntArray? {
        val at = ids.binarySearch(trail)
        if (at < 0) return null
        return steps.copyOfRange(firstStep[at], firstStep[at] + stepCount[at])
    }

    /** The route's back walk in its own walking order, or null where it is [steps] turned. */
    fun back(trail: Long): IntArray? {
        val at = ids.binarySearch(trail)
        if (at < 0 || backStepCount[at] == 0) return null
        return steps.copyOfRange(backFirstStep[at], backFirstStep[at] + backStepCount[at])
    }

    /** Every route on each of [edgeCount] edges, by its walk or its back walk, each once. */
    fun routesByEdge(edgeCount: Int): EdgeRoutes {
        val counts = IntArray(edgeCount + 1)
        val seenBy = IntArray(edgeCount) { -1 }

        fun eachEdge(
            route: Int,
            visit: (Int) -> Unit,
        ) {
            for ((first, count) in listOf(
                firstStep[route] to stepCount[route],
                backFirstStep[route] to backStepCount[route],
            )) {
                for (i in first until first + count) {
                    val edge = edge(steps[i])
                    if (seenBy[edge] != route) {
                        seenBy[edge] = route
                        visit(edge)
                    }
                }
            }
        }
        for (route in ids.indices) eachEdge(route) { counts[it + 1]++ }
        for (edge in 0 until edgeCount) counts[edge + 1] += counts[edge]
        val filled = counts.copyOf()
        val routes = LongArray(counts[edgeCount])
        seenBy.fill(-1)
        for (route in ids.indices) eachEdge(route) { routes[filled[it]++] = ids[route] }
        return EdgeRoutes(counts, routes)
    }

    companion object {
        const val FORMAT_VERSION = 2
        private val MAGIC = "KZTE".toByteArray(Charsets.US_ASCII)

        fun edge(step: Int): Int = step ushr 2

        fun gapBefore(step: Int): Boolean = step and 2 != 0

        /** Walked from the edge's last point to its first. */
        fun reversed(step: Int): Boolean = step and 1 != 0

        /** The steps from the far end, each gap still between the same two stretches. */
        fun turned(steps: IntArray): IntArray =
            IntArray(steps.size) { k ->
                val i = steps.lastIndex - k
                val gap = i < steps.lastIndex && gapBefore(steps[i + 1])
                (edge(steps[i]) shl 2) or (if (gap) 2 else 0) or (if (reversed(steps[i])) 0 else 1)
            }

        fun read(bytes: ByteArray): TrailWalks {
            val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            val magic = ByteArray(MAGIC.size).also(buffer::get)
            require(magic.contentEquals(MAGIC)) { "not a Trail walks file" }
            val version = buffer.short.toInt()
            require(version == FORMAT_VERSION) { "Trail walks format $version, this build reads $FORMAT_VERSION" }
            buffer.short
            val trails = buffer.int
            val stepTotal = buffer.int
            val ids = LongArray(trails).also { buffer.asLongBuffer().get(it) }
            buffer.position(buffer.position() + trails * 8)

            fun ints(count: Int) =
                IntArray(count).also {
                    buffer.asIntBuffer().get(it)
                    buffer.position(buffer.position() + count * 4)
                }
            val first = ints(trails)
            val count = ints(trails)
            val backFirst = ints(trails)
            val backCount = ints(trails)
            val steps = ints(stepTotal)
            require(!buffer.hasRemaining()) { "${buffer.remaining()} bytes past the end of the Trail walks" }
            return TrailWalks(ids, first, count, backFirst, backCount, steps)
        }
    }
}

/** The routes on edge e are `routes[start[e] until start[e + 1]]`, the inverse of `trails.edges` that no edge holds. */
class EdgeRoutes(
    private val start: IntArray,
    private val routes: LongArray,
) {
    operator fun get(edge: Int): LongArray = routes.copyOfRange(start[edge], start[edge + 1])
}

/** A point on an edge's line. */
data class EdgePoint(
    val latitude: Double,
    val longitude: Double,
    val heightMetres: Double,
)

/** The step's stretch of its edge's line in walking order, its two ends interpolated. */
fun TrailNetwork.stepPoints(step: Step): List<EdgePoint> {
    val first = edgeFirstPoint[step.edge]
    val along = along(step.edge)
    val total = along.last()
    val low = minOf(step.from, step.to) * total
    val high = maxOf(step.from, step.to) * total
    val inside = along.indices.filter { along[it] > low && along[it] < high }
    val between =
        (if (step.forward) inside else inside.reversed()).map { k ->
            EdgePoint(pointLat[first + k] * 1e-7, pointLon[first + k] * 1e-7, pointHeight[first + k] / 10.0)
        }
    return listOf(pointAt(step.edge, along, step.from * total)) + between +
        listOf(pointAt(step.edge, along, step.to * total))
}

/** The point [metres] along [edge], whose [along] is `along(edge)`. */
internal fun TrailNetwork.pointAt(
    edge: Int,
    along: DoubleArray,
    metres: Double,
): EdgePoint {
    val first = edgeFirstPoint[edge]
    val k = (1 until along.size).firstOrNull { along[it] >= metres } ?: (along.size - 1)
    val span = along[k] - along[k - 1]
    val t = if (span == 0.0) 0.0 else ((metres - along[k - 1]) / span).coerceIn(0.0, 1.0)

    fun lerp(
        a: Number,
        b: Number,
    ) = a.toDouble() + (b.toDouble() - a.toDouble()) * t
    return EdgePoint(
        lerp(pointLat[first + k - 1], pointLat[first + k]) * 1e-7,
        lerp(pointLon[first + k - 1], pointLon[first + k]) * 1e-7,
        lerp(pointHeight[first + k - 1], pointHeight[first + k]) / 10.0,
    )
}

/** The walk's points in order, every point of every edge, its first point dropped where it joins the edge before. */
fun TrailNetwork.walkLine(steps: IntArray): List<TrailPoint> {
    val line = mutableListOf<TrailPoint>()
    var metres = 0.0
    for (step in steps) {
        val edge = TrailWalks.edge(step)
        val first = edgeFirstPoint[edge]
        val count = edgePointCount[edge]
        val order = if (TrailWalks.reversed(step)) (count - 1 downTo 0) else (0 until count)
        val gap = TrailWalks.gapBefore(step) || line.isEmpty()
        for ((k, index) in order.withIndex()) {
            if (k == 0 && !gap) continue
            val latitude = pointLat[first + index] * 1e-7
            val longitude = pointLon[first + index] * 1e-7
            val previous = line.lastOrNull()
            if (previous != null && !(k == 0 && gap)) {
                metres += Router.metres(previous.latitude, previous.longitude, latitude, longitude)
            }
            line +=
                TrailPoint(
                    latitude,
                    longitude,
                    metres,
                    pointHeight[first + index] / 10.0,
                    k == 0 && gap && line.isNotEmpty(),
                )
        }
    }
    return line
}
