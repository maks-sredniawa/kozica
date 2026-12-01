package app.kozica.voice

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UtterancesTest {
    @Test
    fun `the last sentence to end gives the focus back, once`() {
        val speaking = Utterances()
        speaking.started("a")
        speaking.started("b")
        assertFalse(speaking.ended("a"))
        assertTrue(speaking.ended("b"))
        assertFalse(speaking.ended("b"))
        assertTrue(speaking.idle)
    }

    @Test
    fun `a sentence ended twice, by its callback and its timeout, is counted once`() {
        val speaking = Utterances()
        speaking.started("a")
        speaking.started("b")
        assertFalse(speaking.ended("a"))
        assertFalse(speaking.ended("a"))
        assertFalse(speaking.idle)
        assertTrue(speaking.ended("b"))
    }

    @Test
    fun `an unknown or missing id ends nothing`() {
        val speaking = Utterances()
        speaking.started("a")
        assertFalse(speaking.ended("z"))
        assertFalse(speaking.ended(null))
        assertFalse(speaking.idle)
    }

    @Test
    fun `an engine that stops or fails clears every sentence, and later callbacks change nothing`() {
        val speaking = Utterances()
        speaking.started("a")
        speaking.started("b")
        speaking.clear()
        assertTrue(speaking.idle)
        assertFalse(speaking.ended("a"))
        assertTrue(speaking.idle)
    }
}
