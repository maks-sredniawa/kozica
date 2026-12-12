package app.kozica.ui.map

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SwipeToggleTest {
    @Test
    fun `a drag up past the threshold opens, and down closes`() {
        val swipe = SwipeToggle(threshold = 30f)
        assertNull(swipe.drag(-20f))
        assertEquals(true, swipe.drag(-15f))
        assertNull(swipe.drag(10f))
        assertEquals(false, swipe.drag(25f))
    }

    @Test
    fun `a drag that turns back counts from the turn`() {
        val swipe = SwipeToggle(threshold = 30f)
        assertNull(swipe.drag(-25f))
        assertNull(swipe.drag(20f))
        assertNull(swipe.drag(-25f))
        assertEquals(true, swipe.drag(-10f))
    }

    @Test
    fun `reset forgets a drag short of the threshold`() {
        val swipe = SwipeToggle(threshold = 30f)
        assertNull(swipe.drag(-25f))
        swipe.reset()
        assertNull(swipe.drag(-25f))
    }
}
