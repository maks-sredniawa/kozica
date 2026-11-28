package app.kozica.data.hikes

import app.kozica.data.BikeRouteKind
import app.kozica.data.BikeRouteKind.MTB
import app.kozica.data.BikeRouteKind.TOURING
import app.kozica.data.Mode
import app.kozica.data.OutingSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.time.Instant

/** docs/phase-7c.md § Tests: fails toward a time promised faster than any Ride showed. */
class RidePaceTest {
    private fun sample(
        ratio: Double,
        kind: BikeRouteKind = TOURING,
        metres: Double = 20_000.0,
        movingSeconds: Long = 3600,
    ) = RideSample(metres, movingSeconds, RideTiming(movingSeconds / ratio, kind))

    @Test
    fun `a Ride counts from 5 km and 20 minutes, with a ratio from 0_4 to 2_5`() {
        assertTrue(sample(1.0, metres = 5_000.0).counts)
        assertFalse(sample(1.0, metres = 4_990.0).counts)
        assertTrue(sample(1.0, movingSeconds = 1200).counts)
        assertFalse(sample(1.0, movingSeconds = 1199).counts)
        assertTrue(sample(0.4).counts)
        assertFalse(sample(0.39).counts)
        assertTrue(sample(2.5).counts)
        assertFalse(sample(2.51).counts)
        assertFalse(RideSample(20_000.0, 3600, RideTiming(null, TOURING)).counts)
        assertFalse(RideSample(20_000.0, 3600, null).counts)
    }

    @Test
    fun `no Pace until 3 Rides of the kind count`() {
        assertNull(ridePaceOf(listOf(sample(0.8), sample(0.8), sample(0.39)), TOURING))
        assertEquals(RidePace(0.8, rides = 3, floored = false), ridePaceOf(List(3) { sample(0.8) }, TOURING))
    }

    @Test
    fun `the median of the 10 newest that count`() {
        val samples = List(10) { sample(0.8 + it * 0.01) } + List(5) { sample(2.0) }
        val pace = ridePaceOf(samples, TOURING)!!
        assertEquals((0.84 + 0.85) / 2, pace.factor, 1e-9)
        assertEquals(10, pace.rides)
    }

    @Test
    fun `never below 0_5, and floored says so`() {
        val pace = ridePaceOf(listOf(sample(0.42), sample(0.45), sample(0.48), sample(0.6)), TOURING)!!
        assertEquals(RidePace(RIDE_PACE_FLOOR, rides = 4, floored = true), pace)
        assertFalse(ridePaceOf(List(3) { sample(0.5) }, TOURING)!!.floored)
    }

    @Test
    fun `a Bike's two kinds are kept apart`() {
        val samples = List(3) { sample(0.8, TOURING) } + List(3) { sample(1.5, MTB) }
        assertEquals(0.8, ridePaceOf(samples, TOURING)!!.factor, 1e-9)
        assertEquals(1.5, ridePaceOf(samples, MTB)!!.factor, 1e-9)
    }

    private val outings = MutableStateFlow<List<OutingSummary>>(emptyList())
    private val relief = MutableStateFlow(true)
    private val timings = mutableMapOf<String, RideTiming?>()
    private val failing = mutableSetOf<String>()
    private val read = mutableListOf<String>()

    private val paces =
        RidePaces(outings, relief) { id ->
            read += id
            if (id in failing) throw IOException(id)
            timings.getValue(id)
        }

    private fun ridden(
        id: String,
        ratio: Double,
        bikeId: String? = "gravel",
        kind: BikeRouteKind = TOURING,
        mode: Mode = Mode.CYCLING,
        metres: Double = 20_000.0,
    ) = OutingSummary(
        id,
        id,
        Instant.EPOCH,
        Instant.EPOCH,
        metres,
        3600,
        ascentMetres = null,
        ascentFromGps = false,
        mode = mode,
        bikeId = bikeId,
    ).also { timings[id] = RideTiming(3600 / ratio, kind) }

    @Test
    fun `each Bike and the Rides with no Bike keep a Pace of their own`() =
        runTest {
            outings.value =
                List(3) { ridden("g$it", 0.8) } +
                List(3) { ridden("t$it", 1.2, bikeId = "trek") } +
                List(3) { ridden("n$it", 1.0, bikeId = null) }

            val paces = paces.paces.first()
            assertEquals(0.8, paces.getValue(RidePaceKey("gravel", TOURING)).factor, 1e-9)
            assertEquals(1.2, paces.getValue(RidePaceKey("trek", TOURING)).factor, 1e-9)
            assertEquals(1.0, paces.getValue(RidePaceKey(null, TOURING)).factor, 1e-9)
            assertNull(paces[RidePaceKey("gravel", MTB)])
        }

    @Test
    fun `a Hike keeping a Bike teaches that Bike nothing, and a Hike never teaches it`() =
        runTest {
            outings.value =
                List(2) { ridden("r$it", 0.8) } +
                ridden("kept", 0.8, mode = Mode.HIKING) +
                ridden("walk", 0.8, bikeId = null, mode = Mode.HIKING)

            assertEquals(emptyMap<RidePaceKey, RidePace>(), paces.paces.first())
            assertFalse("kept" in read || "walk" in read)

            outings.value = outings.value.map { if (it.id == "kept") it.copy(mode = Mode.CYCLING) else it }

            assertEquals(
                0.8,
                paces.paces
                    .first()
                    .getValue(RidePaceKey("gravel", TOURING))
                    .factor,
                1e-9,
            )
        }

    @Test
    fun `a Ride too short to count is not read, and each Ride is read once`() =
        runTest {
            outings.value = List(3) { ridden("r$it", 0.8) } + ridden("short", 0.8, metres = 4_000.0)
            paces.paces.first()
            outings.value = outings.value.map { it.copy(name = "renamed") }
            paces.paces.first()

            assertEquals(listOf("r0", "r1", "r2"), read)
        }

    @Test
    fun `a Bike whose two kinds have 10 counting Rides reads no older Ride`() =
        runTest {
            outings.value =
                List(10) { ridden("t$it", 0.8) } + List(10) { ridden("m$it", 1.4, kind = MTB) } + ridden("old", 2.0)

            assertEquals(
                1.4,
                paces.paces
                    .first()
                    .getValue(RidePaceKey("gravel", MTB))
                    .factor,
                1e-9,
            )
            assertFalse("old" in read)
        }

    @Test
    fun `a failed read counts for nothing and is tried again`() =
        runTest {
            outings.value = List(3) { ridden("r$it", 0.8) }
            failing += "r2"
            assertEquals(emptyMap<RidePaceKey, RidePace>(), paces.paces.first())

            failing.clear()
            outings.value = outings.value.map { it.copy(name = "renamed") }
            assertEquals(
                0.8,
                paces.paces
                    .first()
                    .getValue(RidePaceKey("gravel", TOURING))
                    .factor,
                1e-9,
            )
        }

    @Test
    fun `the current Bike's pair, by the kind a Route is planned under`() {
        val paces =
            mapOf(
                RidePaceKey("gravel", TOURING) to RidePace(0.8, 3, false),
                RidePaceKey(null, MTB) to RidePace(1.3, 4, false),
            )
        val gravel = paces.forBike("gravel", "Gravel")
        assertEquals(0.8, gravel.of(TOURING)!!.factor, 1e-9)
        assertNull(gravel.of(MTB))
        assertNull(gravel.of(null))
        assertEquals("Gravel", gravel.bikeName)
        assertEquals(1.3, paces.forBike(null, null).of(MTB)!!.factor, 1e-9)
    }
}
