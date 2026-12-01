package app.kozica.record

import app.kozica.data.hikes.TrackPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackFilterTest {
    private fun at(
        seconds: Int,
        metresNorth: Double,
    ) = TrackPoint(seconds * 1_000L, 49.0 + metresNorth / 111_195.0, 20.0, null)

    private fun kept(fixes: List<TrackPoint>): List<TrackPoint> {
        var last: TrackPoint? = null
        return fixes.filter { fix -> keptInTrack(last, fix).also { if (it) last = fix } }
    }

    @Test
    fun `at 2 s fixes the Track keeps only those 5 s and 5 m after the last one kept`() {
        val riding = (0..20 step 2).map { at(it, it * 5.0) }

        assertEquals(listOf(0, 6, 12, 18), kept(riding).map { (it.timeMillis / 1_000).toInt() })
    }

    @Test
    fun `a fix 5 s on but under 5 m away is left out until one is far enough`() {
        val slow = (0..20 step 2).map { at(it, it * 0.6) }

        val times = kept(slow).map { (it.timeMillis / 1_000).toInt() }
        assertEquals(listOf(0, 10, 20), times)
    }

    @Test
    fun `a stretch's first fix is always kept`() {
        assertTrue(keptInTrack(null, at(0, 0.0)))
    }
}
