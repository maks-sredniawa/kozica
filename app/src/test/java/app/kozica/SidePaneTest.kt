package app.kozica

import androidx.compose.ui.unit.dp
import app.kozica.ui.map.bannersCap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SidePaneTest {
    @Test
    fun `a phone in landscape gets the side pane`() {
        assertTrue(usesSidePane(width = 800.dp, height = 360.dp))
        assertTrue(usesSidePane(width = 640.dp, height = 360.dp))
    }

    @Test
    fun `a phone in portrait keeps the stack`() {
        assertFalse(usesSidePane(width = 360.dp, height = 800.dp))
        assertFalse(usesSidePane(width = 411.dp, height = 914.dp))
    }

    @Test
    fun `a short but narrow split-screen window keeps the stack`() {
        assertFalse(usesSidePane(width = 400.dp, height = 300.dp))
        assertFalse(usesSidePane(width = 599.dp, height = 360.dp))
    }

    @Test
    fun `a wide window tall enough for the stack keeps it`() {
        assertFalse(usesSidePane(width = 840.dp, height = 480.dp))
    }

    @Test
    fun `the pane starts at 600 dp wide and below 480 dp tall`() {
        assertTrue(usesSidePane(width = 600.dp, height = 479.dp))
    }

    @Test
    fun `the banners take two thirds of the pane without an off-Route banner`() {
        assertEquals(400, bannersCap(pane = 600, room = 600, leavingBannerHeight = 0))
    }

    @Test
    fun `the off-Route banner is never cut where the pane holds it whole`() {
        assertEquals(550, bannersCap(pane = 600, room = 600, leavingBannerHeight = 550))
        assertEquals(400, bannersCap(pane = 600, room = 600, leavingBannerHeight = 300))
    }

    @Test
    fun `an off-Route banner the pane cannot hold keeps the cap, leaving the sheet its strip`() {
        assertEquals(400, bannersCap(pane = 600, room = 600, leavingBannerHeight = 650))
        assertEquals(400, bannersCap(pane = 600, room = 400, leavingBannerHeight = 500))
    }
}
