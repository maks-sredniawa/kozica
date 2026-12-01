package app.kozica.data.routes

import app.kozica.data.routes.Announcement.Ahead
import app.kozica.data.routes.Announcement.Arrived
import app.kozica.data.routes.Announcement.BackOnRoute
import app.kozica.data.routes.Announcement.LeftRoute
import app.kozica.data.routes.Announcement.Now
import app.kozica.data.routes.Announcement.Reached
import app.kozica.data.routes.Announcement.SharpBend
import org.junit.Assert.assertEquals
import org.junit.Test

class AnnouncementsTest {
    private val left = Junction(1, 500.0, Turn.LEFT, leaves = true, onto = Marking(TrailColour.RED))
    private val right = Junction(2, 1000.0, Turn.RIGHT, leaves = false, onto = null)

    /** Every sentence due along [metres], each paired with the metre it came at. */
    private fun Announcements.along(vararg metres: Double): List<Pair<Double, Announcement>> =
        metres.flatMap { at -> progress(at).map { at to it } }

    @Test
    fun `a Junction is called at about 150 m and again at about 30 m, each once`() {
        val said =
            Announcements(
                listOf(left),
                emptyList(),
            ).along(0.0, 300.0, 360.0, 400.0, 420.0, 470.0, 480.0, 495.0, 510.0)
        assertEquals(listOf(360.0 to Ahead(left, 140), 470.0 to Now(left, null)), said)
    }

    @Test
    fun `the spoken distance is rounded to 10 m`() {
        val said = Announcements(listOf(left), emptyList()).along(0.0, 352.0)
        assertEquals(listOf(Ahead(left, 150)), said.map { it.second })
    }

    @Test
    fun `Following that starts within 150 m skips the first call`() {
        val said = Announcements(listOf(left), emptyList()).along(400.0, 450.0, 480.0)
        assertEquals(listOf(480.0 to Now(left, null)), said)
    }

    @Test
    fun `Following that starts within 30 m says nothing of that Junction`() {
        val said = Announcements(listOf(left, right), emptyList()).along(480.0, 490.0, 499.0, 600.0, 860.0, 980.0)
        assertEquals(listOf(860.0 to Ahead(right, 140), 980.0 to Now(right, null)), said)
    }

    @Test
    fun `the card skips exactly the Junction the voice leaves unsaid at the start`() {
        val start = Junction(5, 20.0, Turn.SLIGHT_RIGHT, leaves = false, onto = null)
        val said = Announcements(listOf(start, left), emptyList()).along(0.0, 10.0, 18.0, 25.0)
        assertEquals(emptyList<Pair<Double, Announcement>>(), said)
        assertEquals(left, nextJunctionOf(listOf(start, left), at = 0.0, seenFrom = 0.0)?.junction)
    }

    @Test
    fun `a jump from beyond 150 m to inside 30 m says only the 30 m call`() {
        val said = Announcements(listOf(left), emptyList()).along(0.0, 200.0, 480.0)
        assertEquals(listOf(480.0 to Now(left, null)), said)
    }

    @Test
    fun `a next Junction under 60 m after this one is said as then at the 30 m call`() {
        val next = Junction(3, 550.0, Turn.SLIGHT_RIGHT, leaves = false, onto = null)
        val said = Announcements(listOf(left, next), emptyList()).along(0.0, 360.0, 480.0, 510.0, 525.0, 540.0)
        assertEquals(
            listOf(360.0 to Ahead(left, 140), 480.0 to Now(left, Turn.SLIGHT_RIGHT), 525.0 to Now(next, null)),
            said,
        )
    }

    @Test
    fun `a next Junction 60 m or more after this one is not said as then`() {
        val next = Junction(3, 560.0, Turn.RIGHT, leaves = false, onto = null)
        val said = Announcements(listOf(left, next), emptyList()).along(0.0, 480.0)
        assertEquals(listOf(Now(left, null)), said.map { it.second })
    }

    @Test
    fun `a next Junction inside 30 m when this one is passed is said only through then`() {
        val next = Junction(3, 520.0, Turn.RIGHT, leaves = false, onto = null)
        val said = Announcements(listOf(left, next), emptyList()).along(0.0, 480.0, 501.0, 510.0, 519.0, 600.0)
        assertEquals(listOf(Now(left, Turn.RIGHT)), said.map { it.second })
    }

    @Test
    fun `of two Junctions 100 m apart, the second's calls come only after the first is passed`() {
        val second = Junction(3, 600.0, Turn.RIGHT, leaves = false, onto = null)
        val said =
            Announcements(listOf(left, second), emptyList())
                .along(0.0, 300.0, 360.0, 455.0, 475.0, 490.0, 505.0, 530.0, 575.0, 590.0)
        assertEquals(
            listOf(360.0 to Ahead(left, 140), 475.0 to Now(left, null), 575.0 to Now(second, null)),
            said,
        )
    }

    @Test
    fun `leaving is said once until back on the Route`() {
        val announcements = Announcements(listOf(left), emptyList())
        announcements.progress(100.0)
        assertEquals(emptyList<Announcement>(), announcements.leaving(false))
        assertEquals(listOf(LeftRoute), announcements.leaving(true))
        assertEquals(emptyList<Announcement>(), announcements.leaving(true))
        assertEquals(emptyList<Announcement>(), announcements.leaving(false))
        assertEquals(emptyList<Announcement>(), announcements.leaving(true))
        assertEquals(emptyList<Announcement>(), announcements.progress(100.0))
        assertEquals(listOf(BackOnRoute), announcements.progress(120.0))
        assertEquals(emptyList<Announcement>(), announcements.progress(130.0))
        assertEquals(listOf(LeftRoute), announcements.leaving(true))
    }

    @Test
    fun `a leg back's Junctions are called as the Route's, then back on the Route`() {
        val announcements = Announcements(listOf(left), emptyList())
        announcements.progress(100.0)
        announcements.leaving(true)
        val leg = Any()
        val turn = Junction(9, 300.0, Turn.SHARP_LEFT, leaves = false, onto = null)
        val said =
            listOf(0.0, 100.0, 160.0, 280.0).flatMap { announcements.legBack(leg, listOf(turn), it) } +
                announcements.progress(150.0)
        assertEquals(listOf(Ahead(turn, 140), Now(turn, null), BackOnRoute), said)
    }

    @Test
    fun `a leg back planned again starts its Junctions over`() {
        val announcements = Announcements(emptyList(), emptyList())
        val turn = Junction(9, 300.0, Turn.LEFT, leaves = false, onto = null)
        val first = Any()
        announcements.legBack(first, listOf(turn), 0.0)
        assertEquals(listOf(Now(turn, null)), announcements.legBack(first, listOf(turn), 280.0))
        val again = Any()
        announcements.legBack(again, listOf(turn), 0.0)
        assertEquals(listOf(Now(turn, null)), announcements.legBack(again, listOf(turn), 280.0))
    }

    @Test
    fun `a named via point is reached once, and one behind the first Progress is not`() {
        val vias = listOf(ViaPoint(50.0, "Kubalonka"), ViaPoint(700.0, "Przełęcz Salmopolska"))
        val said = Announcements(emptyList(), vias).along(80.0, 650.0, 702.0, 720.0)
        assertEquals(listOf(702.0 to Reached("Przełęcz Salmopolska")), said)
    }

    @Test
    fun `a via point with no name is skipped`() {
        val planned =
            PlannedRoute(
                legs = emptyList(),
                line = emptyList(),
                ascent = 0.0,
                descent = 0.0,
                seconds = 0.0,
                secondsToPoint = emptyList(),
                demanding = emptyList(),
                metresToPoint = listOf(0.0, 300.0, 600.0, 900.0),
            )
        val points =
            listOf(
                RoutePoint(0.0, 0.0),
                RoutePoint(0.0, 0.0, label = " "),
                RoutePoint(0.0, 0.0, label = "Szczyrk"),
                RoutePoint(0.0, 0.0, label = "End"),
            )
        assertEquals(listOf(ViaPoint(600.0, "Szczyrk")), viaPointsOf(planned, points))
    }

    @Test
    fun `a sharp bend is warned once, about 50 m before`() {
        val bend = Bend(300.0, Turn.LEFT)
        val said =
            Announcements(emptyList(), emptyList(), listOf(bend)).along(0.0, 200.0, 240.0, 252.0, 260.0, 290.0, 310.0)
        assertEquals(listOf(252.0 to SharpBend(bend, 50)), said)
    }

    @Test
    fun `Following that starts within 50 m of a bend does not warn of it`() {
        val near = Bend(300.0, Turn.RIGHT)
        val later = Bend(600.0, Turn.SHARP_LEFT)
        val said = Announcements(emptyList(), emptyList(), listOf(near, later)).along(270.0, 290.0, 560.0)
        assertEquals(listOf(560.0 to SharpBend(later, 40)), said)
    }

    @Test
    fun `a bend before a Junction is warned before that Junction's call on the same fix`() {
        val bend = Bend(400.0, Turn.RIGHT)
        val said = Announcements(listOf(left), emptyList(), listOf(bend)).along(0.0, 352.0)
        assertEquals(listOf(352.0 to SharpBend(bend, 50), 352.0 to Ahead(left, 150)), said)
    }

    @Test
    fun `a bend past the next Junction waits until that Junction is passed`() {
        val bend = Bend(520.0, Turn.LEFT)
        val said = Announcements(listOf(left), emptyList(), listOf(bend)).along(0.0, 360.0, 475.0, 501.0, 510.0)
        assertEquals(
            listOf(360.0 to Ahead(left, 140), 475.0 to Now(left, null), 501.0 to SharpBend(bend, 20)),
            said,
        )
    }

    @Test
    fun `with the switch off no bend is said, and Junction calls are unchanged`() {
        val bend = Bend(400.0, Turn.RIGHT)
        val announcements = Announcements(listOf(left), emptyList(), listOf(bend))
        announcements.progress(0.0)
        val due = announcements.progress(352.0).map { Due(it, 352.0) }
        assertEquals(listOf(Ahead(left, 150)), due.withBendWarnings(false).map { it.announcement })
        assertEquals(2, due.withBendWarnings(true).size)
    }

    @Test
    fun `arrival is last, and nothing is due after it`() {
        val announcements = Announcements(listOf(left), listOf(ViaPoint(800.0, "Kubalonka")))
        announcements.progress(0.0)
        assertEquals(listOf(Arrived), announcements.arrived())
        assertEquals(emptyList<Announcement>(), announcements.progress(900.0))
        assertEquals(emptyList<Announcement>(), announcements.leaving(true))
        assertEquals(emptyList<Announcement>(), announcements.arrived())
    }
}
