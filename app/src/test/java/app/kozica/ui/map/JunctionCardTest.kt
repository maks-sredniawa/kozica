package app.kozica.ui.map

import app.kozica.data.routes.Junction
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
    fun `bounded by the room, but never under one compact row nor over the most`() {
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
}
