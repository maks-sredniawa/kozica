package app.kozica.ui.map

import app.kozica.data.MapOrientation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FollowCameraTest {
    private val latitude = 49.25
    private val longitude = 19.95

    // About 30 m north of where the user was at the pan.
    private val walkedOn = latitude + 30 / 111_195.0
    private val panned = FollowCamera(CameraMode.CENTRED).panned(1_000, latitude, longitude)

    @Test
    fun `a pan makes the camera Free and keeps where the user was`() {
        assertEquals(FollowCamera(CameraMode.FREE, Pan(1_000, latitude, longitude)), panned)
    }

    @Test
    fun `a second pan keeps the first one's place and the newest time`() {
        assertEquals(Pan(5_000, latitude, longitude), panned.panned(5_000, walkedOn, longitude).pan)
    }

    @Test
    fun `it comes back 15 s after the last touch once the user has moved 25 m`() {
        assertTrue(panned.comesBack(16_000, walkedOn, longitude, keepingUp = true, held = false))
    }

    @Test
    fun `it waits for the 15 s even after 25 m`() {
        assertFalse(panned.comesBack(15_999, walkedOn, longitude, keepingUp = true, held = false))
    }

    @Test
    fun `it waits for the 25 m even after 15 s`() {
        assertFalse(panned.comesBack(60_000, latitude + 20 / 111_195.0, longitude, keepingUp = true, held = false))
    }

    @Test
    fun `with neither Recording nor Following it never comes back by itself`() {
        assertFalse(panned.comesBack(60_000, walkedOn, longitude, keepingUp = false, held = false))
    }

    @Test
    fun `a selection, a sheet or an edited Route holds it`() {
        assertFalse(panned.comesBack(60_000, walkedOn, longitude, keepingUp = true, held = true))
    }

    @Test
    fun `a pan before any fix takes its place from the next fix`() {
        val noFix = FollowCamera(CameraMode.CENTRED).panned(1_000, null, null)
        assertFalse(noFix.comesBack(60_000, walkedOn, longitude, keepingUp = true, held = false))
        val placed = noFix.placed(latitude, longitude)
        assertTrue(placed.comesBack(60_000, walkedOn, longitude, keepingUp = true, held = false))
        assertEquals(placed, placed.placed(walkedOn, longitude))
    }

    @Test
    fun `the position button cycles from Free to the last choice, then between Centred and course-up`() {
        assertEquals(CameraMode.CENTRED, CameraMode.FREE.next(MapOrientation.NORTH_UP, approximateOnly = false))
        assertEquals(CameraMode.COURSE_UP, CameraMode.FREE.next(MapOrientation.COURSE_UP, approximateOnly = false))
        assertEquals(CameraMode.COURSE_UP, CameraMode.CENTRED.next(MapOrientation.NORTH_UP, approximateOnly = false))
        assertEquals(CameraMode.CENTRED, CameraMode.COURSE_UP.next(MapOrientation.COURSE_UP, approximateOnly = false))
    }

    @Test
    fun `approximate location only is always Centred`() {
        for (mode in CameraMode.entries) {
            assertEquals(CameraMode.CENTRED, mode.next(MapOrientation.COURSE_UP, approximateOnly = true))
        }
        assertEquals(CameraMode.CENTRED, MapOrientation.COURSE_UP.turnOnTo(approximateOnly = true))
        assertEquals(CameraMode.COURSE_UP, MapOrientation.COURSE_UP.turnOnTo(approximateOnly = false))
    }
}
