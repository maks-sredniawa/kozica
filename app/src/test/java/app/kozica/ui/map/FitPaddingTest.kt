package app.kozica.ui.map

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FitPaddingTest {
    private val margin = 96
    private val searchRow = 216
    private val searchAndModeRows = searchRow + 168

    private fun FitPadding.frame(mapHeight: Int) = mapHeight - top - bottom

    @Test
    fun `a tall map keeps the full margins below the rows and above the buttons`() {
        assertEquals(FitPadding(96, 480, 96, 480), fitPadding(2_000, searchAndModeRows, margin))
    }

    @Test
    fun `a short map shrinks the margins but stays clear of the rows`() {
        val padding = fitPadding(978, searchAndModeRows, margin)

        assertTrue(padding.top >= searchAndModeRows)
        assertTrue(padding.bottom < 5 * margin)
        assertEquals(392, padding.frame(978))
    }

    @Test
    fun `the margins shrink together, the bottom's still five times the top's`() {
        val padding = fitPadding(978, searchAndModeRows, margin)

        assertEquals(5, padding.bottom / (padding.top - searchAndModeRows))
    }

    @Test
    fun `with the Mode row hidden while Following the fit clears the search row alone`() {
        assertEquals(FitPadding(96, 312, 96, 480), fitPadding(2_000, searchRow, margin))

        val short = fitPadding(978, searchRow, margin)
        assertTrue(short.top in searchRow until searchAndModeRows)
        assertTrue(short.frame(978) >= 392)
    }

    @Test
    fun `a map shorter than its rows still leaves the least frame`() {
        val padding = fitPadding(500, searchAndModeRows, margin)

        assertEquals(200, padding.frame(500))
        assertEquals(0, padding.bottom)
    }

    @Test
    fun `the sides keep their margin`() {
        val padding = fitPadding(978, searchAndModeRows, margin)

        assertEquals(margin, padding.left)
        assertEquals(margin, padding.right)
    }
}
