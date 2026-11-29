package app.kozica.ui.record

import app.kozica.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ByHandHintTest {
    @Test
    fun `nothing while recording`() {
        assertNull(byHandHint(paused = false, sensor = true, autoResume = false))
    }

    @Test
    fun `a phone without the sensor resumes by hand whatever the switch says`() {
        assertEquals(R.string.record_by_hand, byHandHint(paused = true, sensor = false, autoResume = true))
    }

    @Test
    fun `the switch off says to tap Resume`() {
        assertEquals(R.string.record_by_hand_switch_off, byHandHint(paused = true, sensor = true, autoResume = false))
    }

    @Test
    fun `nothing when the sensor will resume it`() {
        assertNull(byHandHint(paused = true, sensor = true, autoResume = true))
    }
}
