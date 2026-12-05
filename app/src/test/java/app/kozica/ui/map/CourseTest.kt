package app.kozica.ui.map

import app.kozica.data.hikes.TrackPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CourseTest {
    private val start = CourseFix(49.25, 19.95, 0)

    private fun walk(
        north: Double,
        east: Double,
        seconds: Long,
    ) = CourseFix(
        start.latitude + north / METRES_PER_DEGREE,
        start.longitude + east / (METRES_PER_DEGREE * Math.cos(Math.toRadians(start.latitude))),
        seconds * 1000,
    )

    private fun CourseFix.recorded() = TrackPoint(atMillis - WALL_OFFSET, latitude, longitude, null)

    private fun List<CourseFix>.course() = courseOf(fold(emptyList<CourseFix>()) { fixes, fix -> fixes.withFix(fix) })

    @Test
    fun `there is no Course before the user has gone 20 m`() {
        assertNull(listOf(start, walk(10.0, 0.0, 10), walk(19.0, 0.0, 19)).course())
    }

    @Test
    fun `the Course is the bearing from the fix 20 m back to the newest`() {
        assertEquals(0.0, listOf(start, walk(21.0, 0.0, 20)).course()!!.bearing, 0.5)
        assertEquals(90.0, listOf(start, walk(0.0, 21.0, 20)).course()!!.bearing, 0.5)
        assertEquals(180.0, listOf(start, walk(-21.0, 0.0, 20)).course()!!.bearing, 0.5)
        assertEquals(270.0, listOf(start, walk(0.0, -21.0, 20)).course()!!.bearing, 0.5)
    }

    @Test
    fun `the Course follows a turn once the last 20 m are past the corner`() {
        val north = (0..30 step 5).map { walk(it.toDouble(), 0.0, it.toLong()) }
        val east = (5..25 step 5).map { walk(30.0, it.toDouble(), 30L + it) }
        assertEquals(0.0, north.course()!!.bearing, 0.5)
        assertEquals(90.0, (north + east).course()!!.bearing, 0.5)
    }

    @Test
    fun `standing still holds the last Course, and stops counting as moving after 60 s`() {
        val walked = (0..30 step 5).map { walk(it.toDouble(), 0.0, it.toLong()) }
        val stood = (31L..120L).map { walk(30.0 + (it % 3), (it % 2).toDouble(), it) }
        val atStop = (walked + stood.take(10)).course()!!
        val later = (walked + stood).course()!!
        assertEquals(0.0, atStop.bearing, 10.0)
        assertTrue(atStop.moving)
        assertEquals(0.0, later.bearing, 10.0)
        assertFalse(later.moving)
    }

    @Test
    fun `the fixes kept go back only to the newest one 20 m away`() {
        val fixes = (0..100 step 5).map { walk(it.toDouble(), 0.0, it.toLong()) }
        val kept = fixes.fold(emptyList<CourseFix>()) { kept, fix -> kept.withFix(fix) }
        assertEquals(listOf(walk(80.0, 0.0, 80)) + fixes.takeLast(4), kept)
    }

    @Test
    fun `an old last-known fix is not counted once a live one comes more than 60 s later`() {
        val lastKnown = CourseFix(start.latitude, start.longitude, 0)
        val live = listOf(walk(30.0, 0.0, 3_600), walk(31.0, 0.0, 3_601))
        assertNull((listOf(lastKnown) + live).course())
    }

    @Test
    fun `back in the foreground while Recording, the Track's last minute gives a moving Course at the first fix`() {
        val recorded = (0..30 step 5).map { walk(it.toDouble(), 0.0, it.toLong()).recorded() }
        val course = courseOf(listOf(walk(37.0, 0.0, 38)), listOf(recorded), WALL_OFFSET)!!
        assertEquals(0.0, course.bearing, 0.5)
        assertTrue(course.moving)
    }

    @Test
    fun `a Track that ended over 60 s before the fix gives no Course`() {
        val recorded = (0..30 step 5).map { walk(it.toDouble(), 0.0, it.toLong()).recorded() }
        assertNull(courseOf(listOf(walk(37.0, 0.0, 91)), listOf(recorded), WALL_OFFSET))
    }

    @Test
    fun `the Track adds nothing the map's own fixes already hold`() {
        val north = (0..30 step 5).map { walk(it.toDouble(), 0.0, it.toLong()) }
        val east = (5..25 step 5).map { walk(30.0, it.toDouble(), 30L + it) }
        val kept = (north + east).fold(emptyList<CourseFix>()) { kept, fix -> kept.withFix(fix) }
        val recorded = (north + east).map { it.recorded() }
        assertEquals(courseOf(kept), courseOf(kept, listOf(recorded), WALL_OFFSET))
    }

    @Test
    fun `a fix no newer than the last one is not counted`() {
        val north = (0..30 step 5).map { walk(it.toDouble(), 0.0, it.toLong()) }
        val east = (5..25 step 5).map { walk(30.0, it.toDouble(), 30L + it) }
        val kept = (north + east).fold(emptyList<CourseFix>()) { kept, fix -> kept.withFix(fix) }
        assertEquals(kept, kept.withFix(east.last()))
        assertEquals(kept, kept.withFix(walk(30.0, 0.0, 30)))
    }

    @Test
    fun `an hour standing still at one fix a second keeps the list bounded and the Course held`() {
        val walked = (0..30 step 5).map { walk(it.toDouble(), 0.0, it.toLong()) }
        val stood = (31L..3_631L).map { walk(30.0 + (it % 3), (it % 2).toDouble(), it) }
        val kept = (walked + stood).fold(emptyList<CourseFix>()) { kept, fix -> kept.withFix(fix) }
        assertTrue(kept.size <= 62)
        assertEquals(0.0, courseOf(kept)!!.bearing, 10.0)
    }

    @Test
    fun `walking on after standing still counts from where the user stood`() {
        val walked = (0..30 step 5).map { walk(it.toDouble(), 0.0, it.toLong()) }
        val stood = (31L..600L).map { walk(30.0, 0.0, it) }
        val east = (1..21).map { walk(30.0, it.toDouble(), 600L + it) }
        val course = (walked + stood + east).course()!!
        assertEquals(90.0, course.bearing, 0.5)
        assertTrue(course.moving)
    }

    @Test
    fun `the map turns only for a difference of 15 degrees or more`() {
        assertNull(turnFor(0.0, 14.9))
        assertEquals(15.0, turnFor(0.0, 15.0)!!, 1e-9)
        assertNull(turnFor(90.0, 76.0))
    }

    @Test
    fun `the map turns the shorter way across north`() {
        assertEquals(370.0, turnFor(350.0, 10.0)!!, 1e-9)
        assertEquals(-20.0, turnFor(10.0, 340.0)!!, 1e-9)
        assertEquals(-90.0, turnFor(0.0, 270.0)!!, 1e-9)
    }

    private companion object {
        const val METRES_PER_DEGREE = 111_195.0
        const val WALL_OFFSET = -1_764_000_000_000L
    }
}
