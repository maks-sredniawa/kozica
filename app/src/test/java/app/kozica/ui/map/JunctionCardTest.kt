package app.kozica.ui.map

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
}
