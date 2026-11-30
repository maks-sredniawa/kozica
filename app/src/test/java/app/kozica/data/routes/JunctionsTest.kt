package app.kozica.data.routes

import app.kozica.data.BikeRouteFilter
import app.kozica.data.Mode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos

class JunctionsTest {
    private val red = 1L
    private val blue = 2L
    private val green = 3L
    private val unmarked = 4L
    private val mtb = 5L
    private val redTrail = 10L
    private val yellowTrail = 11L
    private val firstSection = 20L
    private val nextSection = 21L
    private val withSections = 30L

    private val bikeColours =
        mapOf(
            red to TrailColour.RED,
            blue to TrailColour.BLUE,
            green to TrailColour.GREEN,
            unmarked to TrailColour.OTHER,
            mtb to TrailColour.BLACK,
            firstSection to TrailColour.RED,
            nextSection to TrailColour.RED,
        )
    private val trailColours = mapOf(redTrail to TrailColour.RED, yellowTrail to TrailColour.YELLOW)

    private fun junctions(
        network: HandNetwork,
        vararg through: Int,
        mode: Mode = Mode.CYCLING,
    ): List<Junction> {
        val built = network.build()
        val points = through.map { network.point(it) }
        val planned = RoutePlanner(built).plan(points, mode, BikeRouteFilter.ALL)
        assertTrue("planned", planned.complete)
        return junctionsOf(
            planned,
            built,
            BikeRouteFilter.ALL,
            routesOfEdge = { network.routes[it] },
            colourOf = if (mode == Mode.CYCLING) bikeColours::get else trailColours::get,
            isMtb = { it == mtb },
            wholeOf = { if (it == firstSection || it == nextSection) withSections else it },
        )
    }

    /** N with S, W, E and X (north) 200 m out, a spoke to each that is given the routes it carries. */
    private fun cross(
        sets: Int = TrailNetwork.SET_TOURING,
        south: LongArray = longArrayOf(red),
        west: LongArray? = longArrayOf(red),
        east: LongArray? = longArrayOf(red),
        north: LongArray? = null,
        southStoredFromN: Boolean = false,
    ) = HandNetwork().apply {
        node(0.0, 0.0)
        node(0.0, -200.0)
        node(-200.0, 0.0)
        node(200.0, 0.0)
        node(0.0, 200.0)
        if (southStoredFromN) edge(n, s, sets, south) else edge(s, n, sets, south)
        west?.let { edge(n, w, sets, it) }
        east?.let { edge(n, e, sets, it) }
        north?.let { edge(n, x, sets, it) }
    }

    private val n = 0
    private val s = 1
    private val w = 2
    private val e = 3
    private val x = 4

    @Test
    fun `a T, the turn each way, at the node, not leaving the Bike route`() {
        val right = junctions(cross(), s, e).single()
        val left = junctions(cross(), s, w).single()

        assertEquals(Turn.RIGHT, right.turn)
        assertEquals(Turn.LEFT, left.turn)
        assertEquals(n, right.node)
        assertEquals(200.0, right.metres, 1.0)
        assertFalse(right.leaves)
        assertNull(right.onto)
    }

    @Test
    fun `a fork, a bend under 45 degrees each way`() {
        fun fork() =
            HandNetwork().apply {
                val n = node(0.0, 0.0)
                edge(node(0.0, -200.0), n)
                edge(n, node(-100.0, 173.2))
                edge(n, node(100.0, 173.2))
            }

        assertEquals(Turn.SLIGHT_LEFT, junctions(fork(), 1, 2).single().turn)
        assertEquals(Turn.SLIGHT_RIGHT, junctions(fork(), 1, 3).single().turn)
    }

    @Test
    fun `a crossroads, straight through on the same Bike route is no Junction, a turn is`() {
        val network = cross(north = longArrayOf(red))

        assertTrue(junctions(network, s, x).isEmpty())
        assertEquals(Turn.LEFT, junctions(network, s, w).single().turn)
    }

    @Test
    fun `a sharp turn back over 120 degrees`() {
        val network =
            HandNetwork().apply {
                val n = node(0.0, 0.0)
                edge(node(0.0, -200.0), n)
                edge(n, node(0.0, 200.0))
                edge(n, node(100.0, -173.2))
            }

        assertEquals(Turn.SHARP_RIGHT, junctions(network, 1, 3).single().turn)
    }

    @Test
    fun `straight on where the Bike route changes is a Junction, onto the one ridden furthest`() {
        val network =
            cross(east = longArrayOf(red), west = null, north = longArrayOf(green, blue)).apply {
                edge(x, node(0.0, 400.0), TrailNetwork.SET_TOURING, longArrayOf(blue))
            }

        val junction = junctions(network, s, 5).single()

        assertEquals(Turn.STRAIGHT, junction.turn)
        assertTrue(junction.leaves)
        assertEquals(Marking(TrailColour.BLUE), junction.onto)
    }

    @Test
    fun `straight on into the next Section of the same Bike route is no Junction`() {
        val network =
            cross(
                south = longArrayOf(firstSection),
                west = null,
                east = longArrayOf(blue),
                north = longArrayOf(nextSection),
            )

        assertTrue(junctions(network, s, x).isEmpty())
    }

    @Test
    fun `straight on from a Section onto a different Bike route is leaving`() {
        val network =
            cross(
                south = longArrayOf(firstSection),
                west = null,
                east = longArrayOf(nextSection),
                north = longArrayOf(green),
            )

        val junction = junctions(network, s, x).single()

        assertEquals(Turn.STRAIGHT, junction.turn)
        assertTrue(junction.leaves)
        assertEquals(Marking(TrailColour.GREEN), junction.onto)
    }

    @Test
    fun `ridden furthest sums a whole across its Sections`() {
        val network =
            cross(west = null, east = longArrayOf(green), north = longArrayOf(firstSection, blue)).apply {
                val y = node(0.0, 400.0)
                edge(x, y, TrailNetwork.SET_TOURING, longArrayOf(nextSection, blue))
                edge(y, node(0.0, 600.0), TrailNetwork.SET_TOURING, longArrayOf(nextSection))
            }

        val junction = junctions(network, s, 6).single()

        assertTrue(junction.leaves)
        assertEquals(Marking(TrailColour.RED), junction.onto)
    }

    @Test
    fun `a Bike route with no marking colour is another, and an MTB route says so`() {
        assertEquals(Marking(TrailColour.OTHER), junctions(cross(east = longArrayOf(unmarked)), s, e).single().onto)
        assertEquals(
            Marking(TrailColour.BLACK, mtb = true),
            junctions(cross(east = longArrayOf(mtb)), s, e).single().onto,
        )
    }

    @Test
    fun `a Trail sharing the edges is not a Bike route the ride stays on`() {
        val network =
            cross(
                sets = TrailNetwork.SET_TOURING or TrailNetwork.SET_TRAIL,
                south = longArrayOf(redTrail, red),
                east = longArrayOf(redTrail, blue),
            )

        val junction = junctions(network, s, e).single()

        assertTrue(junction.leaves)
        assertEquals(Marking(TrailColour.BLUE), junction.onto)
    }

    @Test
    fun `in Hiking the same over the Trails, onto the Trail's colour`() {
        val network =
            cross(
                sets = TrailNetwork.SET_TRAIL,
                south = longArrayOf(redTrail),
                west = longArrayOf(redTrail),
                east = longArrayOf(yellowTrail),
            )

        val junction = junctions(network, s, e, mode = Mode.HIKING).single()

        assertEquals(Turn.RIGHT, junction.turn)
        assertEquals(Marking(TrailColour.YELLOW), junction.onto)
    }

    @Test
    fun `a node where only the surface changes is no Junction, however it bends`() {
        val network =
            HandNetwork().apply {
                val m = node(0.0, 0.0)
                edge(node(0.0, -200.0), m)
                edge(m, node(200.0, 0.0))
            }

        assertTrue(junctions(network, 1, 2).isEmpty())
    }

    @Test
    fun `out and back over the same node, each pass is matched to its own metre`() {
        val network = cross(west = null, north = longArrayOf(red))

        val junction = junctions(network, s, x, e).single()

        assertEquals(Turn.LEFT, junction.turn)
        assertEquals(n, junction.node)
        assertEquals(600.0, junction.metres, 1.0)
    }

    @Test
    fun `a step ridden against its edge's direction ends at the edge's start`() {
        val junction = junctions(cross(southStoredFromN = true), s, e).single()

        assertEquals(n, junction.node)
        assertEquals(Turn.RIGHT, junction.turn)
    }

    @Test
    fun `past an edge shorter than 20 m the bearings reach into the next one`() {
        val network =
            HandNetwork().apply {
                val first = node(0.0, 0.0)
                val second = node(8.0, 0.0)
                edge(node(0.0, -200.0), first)
                edge(first, second)
                edge(second, node(8.0, 200.0))
                edge(first, node(-200.0, 0.0))
                edge(second, node(208.0, 0.0))
            }

        val (first, second) = junctions(network, 2, 3)

        assertEquals(Turn.SLIGHT_RIGHT, first.turn)
        assertEquals(Turn.SLIGHT_LEFT, second.turn)
        assertEquals(8.0, second.metres - first.metres, 0.5)
    }

    @Test
    fun `the thresholds, under 20 straight, to 45 slight, to 120 a turn, then sharp`() {
        assertEquals(Turn.STRAIGHT, turnOf(350.0, 9.0))
        assertEquals(Turn.SLIGHT_RIGHT, turnOf(0.0, 45.0))
        assertEquals(Turn.RIGHT, turnOf(0.0, 120.0))
        assertEquals(Turn.SHARP_LEFT, turnOf(10.0, 240.0))
    }

    @Test
    fun `the edge-to-routes index lists each route on an edge once, walk and back walk alike`() {
        val walks = walksOf(mapOf(7L to (intArrayOf(0, 1, 0) to intArrayOf(2)), 9L to (intArrayOf(1) to null)))

        val index = walks.routesByEdge(3)

        assertEquals(listOf(7L), index[0].toList())
        assertEquals(setOf(7L, 9L), index[1].toSet())
        assertEquals(listOf(7L), index[2].toList())
    }

    /** `TrailWalks` bytes for routes of edges walked forward, sorted by id as the build writes them. */
    private fun walksOf(routes: Map<Long, Pair<IntArray, IntArray?>>): TrailWalks {
        val ids = routes.keys.sorted()
        val steps = mutableListOf<Int>()
        val first = IntArray(ids.size)
        val count = IntArray(ids.size)
        val backFirst = IntArray(ids.size)
        val backCount = IntArray(ids.size)
        for ((i, id) in ids.withIndex()) {
            val (there, back) = routes.getValue(id)
            first[i] = steps.size
            count[i] = there.size
            steps += there.map { it shl 2 }
            backFirst[i] = steps.size
            backCount[i] = back?.size ?: 0
            steps += (back ?: IntArray(0)).map { it shl 2 }
        }
        val buffer = ByteBuffer.allocate(16 + ids.size * (8 + 16) + steps.size * 4).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put("KZTE".toByteArray(Charsets.US_ASCII)).putShort(TrailWalks.FORMAT_VERSION.toShort()).putShort(0)
        buffer.putInt(ids.size).putInt(steps.size)
        ids.forEach { buffer.putLong(it) }
        for (array in listOf(
            first,
            count,
            backFirst,
            backCount,
            steps.toIntArray(),
        )) {
            array.forEach { buffer.putInt(it) }
        }
        return TrailWalks.read(buffer.array())
    }
}

/** A network laid out by hand in metres east and north of (49, 20), each edge a straight line. */
class HandNetwork {
    private val east = mutableListOf<Double>()
    private val north = mutableListOf<Double>()
    private val from = mutableListOf<Int>()
    private val to = mutableListOf<Int>()
    private val sets = mutableListOf<Int>()
    private val edgeRoutes = mutableListOf<LongArray>()

    val routes: List<LongArray> get() = edgeRoutes

    fun node(
        east: Double,
        north: Double,
    ): Int {
        this.east += east
        this.north += north
        return this.east.lastIndex
    }

    fun edge(
        from: Int,
        to: Int,
        sets: Int = TrailNetwork.SET_TOURING,
        routes: LongArray = longArrayOf(1L),
    ): Int {
        this.from += from
        this.to += to
        this.sets += sets
        edgeRoutes += routes
        return this.from.lastIndex
    }

    fun point(node: Int) = RoutePoint(latitudeOf(node), longitudeOf(node))

    private fun latitudeOf(node: Int) = 49.0 + north[node] / METRES_PER_DEGREE

    private fun longitudeOf(node: Int) = 20.0 + east[node] / (METRES_PER_DEGREE * cos(49.0 * PI / 180))

    fun build(): TrailNetwork {
        val nodes = east.size
        val edges = from.size
        val points = 2 * edges
        val length =
            FloatArray(edges) {
                Router
                    .metres(
                        latitudeOf(from[it]),
                        longitudeOf(from[it]),
                        latitudeOf(to[it]),
                        longitudeOf(to[it]),
                    ).toFloat()
            }
        val buffer =
            ByteBuffer
                .allocate(20 + edges * (8 + 16 + 28 + 9) + nodes * (8 + 2) + points * (8 + 2))
                .order(ByteOrder.LITTLE_ENDIAN)
        buffer.put("KZTN".toByteArray(Charsets.US_ASCII)).putShort(TrailNetwork.FORMAT_VERSION.toShort()).putShort(0)
        buffer.putInt(nodes).putInt(edges).putInt(points)
        repeat(edges) { buffer.putLong(it.toLong()) }
        repeat(nodes) { buffer.putInt(Math.round(latitudeOf(it) * 1e7).toInt()) }
        repeat(nodes) { buffer.putInt(Math.round(longitudeOf(it) * 1e7).toInt()) }
        from.forEach { buffer.putInt(it) }
        to.forEach { buffer.putInt(it) }
        repeat(edges) { buffer.putInt(2 * it) }
        repeat(edges) { buffer.putInt(2) }
        length.forEach { buffer.putFloat(it) }
        repeat(2) { length.forEach { buffer.putFloat(it / 1.2f) } }
        repeat(2) { repeat(edges) { buffer.putFloat(0f) } }
        repeat(2) { length.forEach { buffer.putFloat(it / 5f) } }
        val ends = (0 until edges).flatMap { listOf(from[it], to[it]) }
        ends.forEach { buffer.putInt(Math.round(latitudeOf(it) * 1e7).toInt()) }
        ends.forEach { buffer.putInt(Math.round(longitudeOf(it) * 1e7).toInt()) }
        repeat(nodes) { buffer.putShort(0) }
        repeat(points) { buffer.putShort(0) }
        repeat(2) { repeat(edges) { buffer.put(0) } }
        sets.forEach { buffer.put(it.toByte()) }
        repeat(6) { repeat(edges) { buffer.put(0) } }
        return TrailNetwork.read(buffer.array())
    }

    private companion object {
        const val METRES_PER_DEGREE = 6_371_008.8 * PI / 180
    }
}
