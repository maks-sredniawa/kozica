package app.kozica.data.routes

import app.kozica.data.Mode
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class BendsTest {
    /** A line drawn by heading and length, its height falling by [grade] per metre ridden. */
    private class Drawing(
        private val grade: Double,
    ) {
        private var heading = 0.0
        private var north = 0.0
        private var east = 0.0
        private var metres = 0.0
        val samples = mutableListOf(sample(Approach.TRAIL))

        fun straight(length: Double) = apply { go(length) }

        /** Turns [degrees] clockwise in [corners] equal corners spread over [over] metres. */
        fun turn(
            degrees: Double,
            over: Double = 0.0,
            corners: Int = 1,
        ) = apply {
            repeat(corners) {
                heading += degrees / corners
                if (it < corners - 1) go(over / (corners - 1))
            }
        }

        fun join(length: Double) = apply { go(length, Approach.OFF_TRAIL) }

        private fun go(
            length: Double,
            approach: Approach = Approach.TRAIL,
        ) {
            val steps = maxOf(1, (length / STEP_METRES).toInt())
            repeat(steps) {
                north += cos(heading * PI / 180) * length / steps
                east += sin(heading * PI / 180) * length / steps
                metres += length / steps
                samples += sample(approach)
            }
        }

        private fun sample(approach: Approach) =
            RouteSample(
                latitude = LATITUDE + north / METRES_PER_DEGREE,
                longitude = LONGITUDE + east / (METRES_PER_DEGREE * cos(LATITUDE * PI / 180)),
                metres = metres,
                heightMetres = 1000 - grade * metres,
                approach = approach,
            )

        fun planned(mode: Mode = Mode.CYCLING) =
            PlannedRoute(
                legs = emptyList(),
                line = samples,
                ascent = 0.0,
                descent = 0.0,
                seconds = 0.0,
                secondsToPoint = emptyList(),
                demanding = emptyList(),
                mode = mode,
            )
    }

    private fun bends(
        drawing: Drawing,
        junctions: List<Junction> = emptyList(),
    ) = bendsOf(drawing.planned(), junctions)

    private fun assertBends(
        expected: List<Pair<Double, Turn>>,
        actual: List<Bend>,
    ) {
        assertEquals(expected.map { it.second }, actual.map { it.turn })
        expected.zip(actual).forEach { (want, bend) -> assertEquals(want.first, bend.metres, 1.0) }
    }

    @Test
    fun `a left and a right bend on a descent, where each starts to turn`() {
        assertBends(listOf(200.0 to Turn.LEFT), bends(Drawing(0.1).straight(200.0).turn(-90.0).straight(200.0)))
        assertBends(listOf(200.0 to Turn.RIGHT), bends(Drawing(0.1).straight(200.0).turn(90.0).straight(200.0)))
    }

    @Test
    fun `a hairpin over 20 m is one sharp bend`() {
        val hairpin = Drawing(0.08).straight(200.0).turn(-180.0, over = 20.0, corners = 8).straight(200.0)
        assertBends(listOf(200.0 to Turn.SHARP_LEFT), bends(hairpin))
    }

    @Test
    fun `under 60 degrees is no bend`() {
        assertEquals(emptyList<Bend>(), bends(Drawing(0.1).straight(200.0).turn(55.0).straight(200.0)))
    }

    @Test
    fun `the same turn spread over more than 25 m is no bend, and within 25 m it is`() {
        val gentle = Drawing(0.1).straight(200.0).turn(90.0, over = 50.0, corners = 6).straight(200.0)
        assertEquals(emptyList<Bend>(), bends(gentle))
        val tight = Drawing(0.1).straight(200.0).turn(90.0, over = 20.0, corners = 5).straight(200.0)
        assertBends(listOf(200.0 to Turn.RIGHT), bends(tight))
    }

    @Test
    fun `on the flat, climbing, or descending under 6 percent there is no bend`() {
        for (grade in listOf(0.0, -0.1, 0.05)) {
            assertEquals(emptyList<Bend>(), bends(Drawing(grade).straight(200.0).turn(-90.0).straight(200.0)))
        }
        assertBends(listOf(200.0 to Turn.LEFT), bends(Drawing(0.061).straight(200.0).turn(-90.0).straight(200.0)))
    }

    @Test
    fun `a bend under 100 m from the start has no descent to measure`() {
        assertEquals(emptyList<Bend>(), bends(Drawing(0.1).straight(80.0).turn(-90.0).straight(200.0)))
    }

    @Test
    fun `a bend at a Junction is left to the Junction's call`() {
        val drawing = Drawing(0.1).straight(200.0).turn(-90.0).straight(200.0)
        val at = Junction(1, 210.0, Turn.LEFT, leaves = false, onto = null)
        assertEquals(emptyList<Bend>(), bends(drawing, listOf(at)))
        val away = Junction(1, 300.0, Turn.LEFT, leaves = false, onto = null)
        assertBends(listOf(200.0 to Turn.LEFT), bends(drawing, listOf(away)))
    }

    @Test
    fun `two bends close together are each a bend`() {
        val chicane =
            Drawing(0.1)
                .straight(200.0)
                .turn(-80.0)
                .straight(15.0)
                .turn(80.0)
                .straight(200.0)
        assertBends(listOf(200.0 to Turn.LEFT, 215.0 to Turn.RIGHT), bends(chicane))
        val twoLefts =
            Drawing(0.1)
                .straight(200.0)
                .turn(-90.0)
                .straight(40.0)
                .turn(-90.0)
                .straight(200.0)
        assertBends(listOf(200.0 to Turn.LEFT, 240.0 to Turn.LEFT), bends(twoLefts))
    }

    @Test
    fun `two corners within 25 m the same way are one bend`() {
        val drawing =
            Drawing(0.1)
                .straight(200.0)
                .turn(-70.0)
                .straight(15.0)
                .turn(-70.0)
                .straight(200.0)
        assertBends(listOf(200.0 to Turn.SHARP_LEFT), bends(drawing))
    }

    @Test
    fun `where a join meets the network is no bend`() {
        val drawing = Drawing(0.1).straight(200.0).turn(-90.0).join(50.0)
        assertEquals(emptyList<Bend>(), bends(drawing))
    }

    @Test
    fun `Hiking has no bends`() {
        val drawing = Drawing(0.1).straight(200.0).turn(-90.0).straight(200.0)
        assertEquals(emptyList<Bend>(), bendsOf(drawing.planned(Mode.HIKING), emptyList()))
    }

    private companion object {
        const val LATITUDE = 49.6
        const val LONGITUDE = 19.0
        const val METRES_PER_DEGREE = 111_320.0
        const val STEP_METRES = 10.0
    }
}
