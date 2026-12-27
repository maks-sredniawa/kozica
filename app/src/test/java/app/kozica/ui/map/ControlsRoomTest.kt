package app.kozica.ui.map

import org.junit.Assert.assertEquals
import org.junit.Test

class ControlsRoomTest {
    private fun room(map: Int) = controlsRoom(map, rows = 120, credit = 40, button = 48, gap = 8)

    @Test
    fun `the buttons stack while two of them fit, then share a row, then give way`() {
        assertEquals(ControlsRoom.STACKED, room(288))
        assertEquals(ControlsRoom.ONE_ROW, room(287))
        assertEquals(ControlsRoom.ONE_ROW, room(232))
        assertEquals(ControlsRoom.NONE, room(231))
    }

    @Test
    fun `an unmeasured map keeps them stacked`() {
        assertEquals(ControlsRoom.STACKED, room(0))
    }
}
