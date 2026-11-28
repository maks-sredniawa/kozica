package app.kozica.data.hikes

import app.kozica.data.BikeRouteFilter
import app.kozica.data.BikeRouteKind
import app.kozica.data.Mode
import app.kozica.data.routes.Router
import app.kozica.data.routes.TrailNetwork
import app.kozica.data.routes.Travel
import app.kozica.data.routes.ridingStretch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * docs/phase-7c.md § 5's matching, over the fixture's way 111, on both kinds of Bike route due east along
 * latitude 49.5; way 113, Touring alone along 49.7 from 20.70 to 20.72; and way 116, MTB alone along 49.7
 * from 20.76 to 20.78.
 */
class RideMatchTest {
    private val network = TrailNetwork.read(javaClass.getResource("/trails-fixture.network")!!.readBytes())
    private val router = Router(network)
    private val way111 = edgeOf(111L)
    private val offNetwork = Travel(network, Mode.CYCLING, BikeRouteFilter.ALL).offNetworkMetresPerSecond

    private fun edgeOf(way: Long) = (0 until network.edgeCount).single { network.edgeWay[it] == way }

    private fun eastward(
        latitude: Double,
        from: Double,
        to: Double,
    ) = listOf(TrackPoint(0, latitude, from, null), TrackPoint(60_000, latitude, to, null))

    private fun flat(track: Track) = track.flatten().map { Height(1000.0, HeightSource.GRID) }

    private fun grid(vararg metres: Double) = metres.map { Height(it, HeightSource.GRID) }

    private fun pieceNorthOf111(metres: Double): RidePiece {
        val latitude = 49.5 + metres / 111_320.0
        val track = listOf(listOf(TrackPoint(0, latitude, 20.529, null), TrackPoint(5_000, latitude, 20.531, null)))
        return router.matchRide(track).single().single()
    }

    @Test
    fun `a piece within 30 m of a Bike route edge matches it`() {
        val piece = pieceNorthOf111(20.0)
        assertEquals(way111, piece.edge)
        assertEquals(Router.metres(49.5, 20.529, 49.5, 20.531), piece.metres, 1.0)
    }

    @Test
    fun `a piece beyond 30 m of every Bike route edge matches none`() {
        assertNull(pieceNorthOf111(40.0).edge)
    }

    @Test
    fun `each stretch keeps its own pieces`() {
        val stretch = listOf(TrackPoint(0, 49.5, 20.525, null), TrackPoint(5_000, 49.5, 20.527, null))
        assertEquals(listOf(1, 1), router.matchRide(listOf(stretch, stretch)).map { it.size })
    }

    @Test
    fun `a piece 20 m from an MTB-only edge takes its bytes and its kind`() {
        val latitude = 49.7 + 20.0 / 111_320.0
        val piece = router.matchRide(listOf(eastward(latitude, 20.765, 20.775))).single().single()
        val way116 = edgeOf(116L)
        assertEquals(
            RideEdge(way116, surface = 2, mtb = 5, mtbUp = 0, kinds = TrailNetwork.SET_MTB),
            piece.on,
        )
    }

    @Test
    fun `a piece 40 m from every edge is off the routes and timed as the planner's join is`() {
        val latitude = 49.5 + 40.0 / 111_320.0
        val track = listOf(eastward(latitude, 20.529, 20.531))
        val pieces = router.matchRide(track)
        val timing = track.rideTiming(pieces, flat(track))
        assertEquals(pieces.single().single().metres / offNetwork, timing.ruleSeconds!!, 1e-6)
    }

    @Test
    fun `with no network every piece is off the routes`() {
        val track = listOf(eastward(49.5, 20.525, 20.535))
        val pieces = track.offTheBikeRoutes()
        assertNull(pieces.single().single().on)
        assertEquals(
            pieces.single().single().metres / offNetwork,
            track.rideTiming(pieces, flat(track)).ruleSeconds!!,
            1e-6,
        )
    }

    @Test
    fun `a matched piece is timed by the riding rule, as the build times its whole edge`() {
        val track = listOf(listOf(TrackPoint(0, 49.5, 20.52, null), TrackPoint(300_000, 49.5, 20.54, null)))
        val timing = track.rideTiming(router.matchRide(track), flat(track))
        assertEquals(network.edgeRidingForward[way111].toDouble(), timing.ruleSeconds!!, 1.0)
    }

    @Test
    fun `a piece on both kinds counts for neither side, so a Touring line sharing an MTB road stays Touring`() {
        val track =
            listOf(
                eastward(49.5, 20.521, 20.539),
                eastward(49.7, 20.705, 20.71),
            )
        assertEquals(BikeRouteKind.TOURING, track.rideTiming(router.matchRide(track), flat(track)).kind)
    }

    @Test
    fun `a Ride most of whose one-kind length is on MTB routes teaches MTB`() {
        val track =
            listOf(
                eastward(49.7, 20.705, 20.708),
                eastward(49.7, 20.765, 20.775),
            )
        assertEquals(BikeRouteKind.MTB, track.rideTiming(router.matchRide(track), flat(track)).kind)
    }

    @Test
    fun `a Ride off every Bike route teaches Touring`() {
        val track = listOf(eastward(49.5 + 40.0 / 111_320.0, 20.529, 20.531))
        assertEquals(BikeRouteKind.TOURING, track.rideTiming(router.matchRide(track), flat(track)).kind)
    }

    @Test
    fun `no rule time unless every point has the grid's height`() {
        val track = listOf(eastward(49.5, 20.525, 20.535))
        val pieces = router.matchRide(track)
        assertNull(
            track
                .rideTiming(
                    pieces,
                    listOf(Height(1000.0, HeightSource.GRID), Height(1000.0, HeightSource.GPS)),
                ).ruleSeconds,
        )
        assertNull(track.rideTiming(pieces, listOf(Height(1000.0, HeightSource.GRID), null)).ruleSeconds)
    }

    @Test
    fun `a climb within a stretch is counted by the dead band and each stretch is timed alone`() {
        val up = listOf(Height(1000.0, HeightSource.GRID), Height(1020.0, HeightSource.GRID))
        val flatAgain = listOf(Height(1020.0, HeightSource.GRID), Height(1020.0, HeightSource.GRID))
        val one = eastward(49.5, 20.525, 20.535)
        val climbed = listOf(one).rideTiming(router.matchRide(listOf(one)), up).ruleSeconds!!
        val level = listOf(one).rideTiming(router.matchRide(listOf(one)), flatAgain).ruleSeconds!!
        assertEquals(20 * 3.22, climbed - level, 1.0)
        val twice = listOf(one, one)
        assertEquals(2 * level, twice.rideTiming(router.matchRide(twice), flatAgain + flatAgain).ruleSeconds!!, 1e-6)
    }

    @Test
    fun `a climb spanning two pieces is shared between them by length, as one piece takes it whole`() {
        val whole = listOf(eastward(49.5, 20.525, 20.535))
        val split =
            listOf(
                listOf(
                    TrackPoint(0, 49.5, 20.525, null),
                    TrackPoint(30_000, 49.5, 20.528, null),
                    TrackPoint(60_000, 49.5, 20.535, null),
                ),
            )
        val pieces = router.matchRide(split)
        assertEquals(listOf(way111, way111), pieces.single().map { it.edge })
        assertEquals(
            whole.rideTiming(router.matchRide(whole), grid(1000.0, 1020.0)).ruleSeconds!!,
            split.rideTiming(pieces, grid(1000.0, 1003.0, 1020.0)).ruleSeconds!!,
            1e-3,
        )
    }

    @Test
    fun `an off-route piece inside a run takes flat time and the matched piece its share of the change by length`() {
        val track =
            listOf(
                listOf(
                    TrackPoint(0, 49.5, 20.525, null),
                    TrackPoint(30_000, 49.5, 20.535, null),
                    TrackPoint(60_000, 49.51, 20.535, null),
                ),
            )
        val (matched, off) = router.matchRide(track).single()
        val on = matched.on!!
        assertNull(off.on)
        val change = 4.0 * matched.metres / (matched.metres + off.metres)
        assertEquals(
            ridingStretch(matched.metres, change, on.surface, on.mtb, on.mtbUp) + off.metres / offNetwork,
            track.rideTiming(listOf(listOf(matched, off)), grid(1000.0, 1002.0, 1004.0)).ruleSeconds!!,
            1e-6,
        )
    }
}
