package app.kozica

import androidx.compose.ui.unit.dp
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
}
