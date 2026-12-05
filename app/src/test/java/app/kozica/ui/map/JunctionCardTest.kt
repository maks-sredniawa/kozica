package app.kozica.ui.map

import app.kozica.data.routes.Ahead
import app.kozica.data.routes.Bend
import app.kozica.data.routes.FollowingState
import app.kozica.data.routes.Junction
import app.kozica.data.routes.Left
import app.kozica.data.routes.LegBack
import app.kozica.data.routes.NextBend
import app.kozica.data.routes.NextJunction
import app.kozica.data.routes.PlannedRoute
import app.kozica.data.routes.Progress
import app.kozica.data.routes.Turn
import app.kozica.data.routes.nextJunctionOf
import app.kozica.data.routes.roundedMetres
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JunctionCardTest {
    private val first = Junction(1, 20.0, Turn.SLIGHT_RIGHT, leaves = false, onto = null)
    private val second = Junction(2, 400.0, Turn.LEFT, leaves = false, onto = null)
    private val nowhere = Left(0, Ahead(0.0, 0.0, 0.0), Ahead(0.0, 0.0, 0.0))

    @Test
    fun `a Junction within 30 m of where Following starts is never shown, as the voice never says it`() {
        assertEquals(second, nextJunctionOf(listOf(first, second), at = null, seenFrom = null)?.junction)
        assertEquals(second, nextJunctionOf(listOf(first, second), at = 0.0, seenFrom = 0.0)?.junction)
        assertEquals(second, nextJunctionOf(listOf(first, second), at = 15.0, seenFrom = 0.0)?.junction)
    }

    @Test
    fun `one beyond 30 m at the start stays on the card until it is passed`() {
        val ahead = Junction(3, 100.0, Turn.RIGHT, leaves = false, onto = null)
        val junctions = listOf(first, ahead, second)
        assertEquals(ahead, nextJunctionOf(junctions, at = 0.0, seenFrom = 0.0)?.junction)
        assertEquals(2.0, nextJunctionOf(junctions, at = 98.0, seenFrom = 0.0)!!.metres, 0.0)
        assertEquals(second, nextJunctionOf(junctions, at = 101.0, seenFrom = 0.0)?.junction)
        assertNull(nextJunctionOf(junctions, at = 401.0, seenFrom = 0.0))
    }

    @Test
    fun `a Junction just after the start one, but beyond 30 m of the start, is shown`() {
        val close = Junction(3, 45.0, Turn.RIGHT, leaves = false, onto = null)
        assertEquals(close, nextJunctionOf(listOf(first, close), at = 21.0, seenFrom = 0.0)?.junction)
    }

    @Test
    fun `a sharp bend nearer than the next Junction takes the card, with its switch on`() {
        val bend = Bend(200.0, Turn.RIGHT)
        val following =
            FollowingState(
                progress = Progress(100.0, 0),
                left = nowhere,
                junctions = listOf(second),
                bends = listOf(bend),
                seenFrom = 0.0,
            )
        assertEquals(NextBend(bend, 100.0), following.cue(bendsShown = true))
        assertEquals(second, (following.cue(bendsShown = false) as NextJunction).junction)
        val past = following.copy(progress = Progress(250.0, 0))
        assertEquals(second, (past.cue(bendsShown = true) as NextJunction).junction)
    }

    @Test
    fun `past the last Junction a bend still shows, and one within 50 m of the start never does`() {
        val start = Bend(40.0, Turn.LEFT)
        val bend = Bend(600.0, Turn.SHARP_LEFT)
        val following =
            FollowingState(
                progress = Progress(10.0, 0),
                left = nowhere,
                junctions = listOf(second),
                bends = listOf(start, bend),
                seenFrom = 0.0,
            )
        assertEquals(second, (following.cue(bendsShown = true) as NextJunction).junction)
        assertEquals(bend, (following.copy(progress = Progress(450.0, 0)).cue(bendsShown = true) as NextBend).bend)
    }

    @Test
    fun `while a leg back is followed the card shows its Junction, never a nearer Route bend`() {
        val bend = Bend(200.0, Turn.RIGHT)
        val back = Junction(4, 300.0, Turn.SHARP_LEFT, leaves = false, onto = null)
        val leg = PlannedRoute(emptyList(), emptyList(), 0.0, 0.0, 0.0, emptyList(), emptyList())
        val following =
            FollowingState(
                progress = Progress(100.0, 0),
                left = nowhere,
                junctions = listOf(second),
                bends = listOf(bend),
                seenFrom = 0.0,
                back = LegBack.Found(leg, junctions = listOf(back), progress = Progress(100.0, 0), seenFrom = 0.0),
            )
        assertEquals(back, (following.cue(bendsShown = true) as NextJunction).junction)
        val pastLast = following.copy(back = LegBack.Found(leg, progress = Progress(100.0, 0), seenFrom = 0.0))
        assertNull(pastLast.cue(bendsShown = true))
    }

    @Test
    fun `the distance counts in 10 m steps and never reads 0 m`() {
        assertEquals(150, roundedMetres(152.0))
        assertEquals(140, roundedMetres(144.9))
        assertEquals(10, roundedMetres(4.0))
        assertEquals(10, roundedMetres(0.3))
    }

    @Test
    fun `tall while it takes at most 60 percent of the map and fits above the Record button`() {
        assertFalse(isCompact(tall = 600, mapHeight = 1000, room = 800, forced = false))
    }

    @Test
    fun `compact over 60 percent of the map`() {
        assertTrue(isCompact(tall = 601, mapHeight = 1000, room = 800, forced = false))
    }

    @Test
    fun `compact where the tall card would reach the Record button, under 60 percent or not`() {
        assertTrue(isCompact(tall = 500, mapHeight = 1000, room = 450, forced = false))
    }

    @Test
    fun `always compact at font scale 2, never before the map is measured`() {
        assertTrue(isCompact(tall = 0, mapHeight = 1000, room = 800, forced = true))
        assertFalse(isCompact(tall = 500, mapHeight = 0, room = 0, forced = false))
    }

    @Test
    fun `bounded by the room, but never under the whole compact card nor over the most`() {
        assertEquals(300, heightBound(room = 300, least = 100, most = 800))
        assertEquals(100, heightBound(room = 20, least = 100, most = 800))
        assertEquals(100, heightBound(room = -40, least = 100, most = 800))
        assertEquals(800, heightBound(room = 1200, least = 100, most = 800))
    }

    @Test
    fun `the room ends at the higher of the Record row and the full-screen button`() {
        assertEquals(1500 - 200 - 8, roomAbove(mapTop = 200, gap = 8, 1600, 1500))
        assertEquals(1500 - 200 - 8, roomAbove(mapTop = 200, gap = 8, 1500, 1600))
    }

    @Test
    fun `no bound until a control is placed, then only the placed ones count`() {
        assertEquals(Int.MAX_VALUE, roomAbove(mapTop = 200, gap = 8, 0, 0))
        assertEquals(1600 - 200 - 8, roomAbove(mapTop = 200, gap = 8, 1600, 0))
    }

    @Test
    fun `folds where the map beside the resting Following sheet is shorter than the card and its rows`() {
        assertTrue(foldsRouteSheet(screen = 1400, sheet = 700, above = 180, card = 230, below = 300, gap = 8))
        assertFalse(foldsRouteSheet(screen = 1400, sheet = 700, above = 130, card = 200, below = 300, gap = 8))
    }

    @Test
    fun `never folds without a card, nor before the Following sheet is measured`() {
        assertFalse(foldsRouteSheet(screen = 1400, sheet = 700, above = 1000, card = 0, below = 300, gap = 8))
        assertFalse(foldsRouteSheet(screen = 1400, sheet = 0, above = 1000, card = 230, below = 300, gap = 8))
    }

    @Test
    fun `the card leaves the map for the pane where the map column is shorter than the card and the controls`() {
        assertTrue(pinsCardInPane(map = 745, card = 280, below = 450, gap = 21))
        assertFalse(pinsCardInPane(map = 745, card = 280, below = 400, gap = 21))
    }

    @Test
    fun `the card stays on the map without a card, or before the map is measured`() {
        assertFalse(pinsCardInPane(map = 745, card = 0, below = 450, gap = 21))
        assertFalse(pinsCardInPane(map = 0, card = 280, below = 450, gap = 21))
    }
}
