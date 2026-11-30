package app.kozica.ui.map

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JunctionCardTest {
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
