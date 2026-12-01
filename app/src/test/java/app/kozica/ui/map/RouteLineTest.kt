package app.kozica.ui.map

import app.kozica.data.Mode
import app.kozica.data.routes.Ahead
import app.kozica.data.routes.FollowingState
import app.kozica.data.routes.Left
import app.kozica.data.routes.LegBack
import app.kozica.data.routes.RoutePlanner
import app.kozica.data.routes.RoutePoint
import app.kozica.data.routes.TrailNetwork
import org.junit.Assert.assertEquals
import org.junit.Test

/** docs/phase-6d.md § 5: what the Route sheet's one line says in full screen. */
class RouteLineTest {
    private val network = TrailNetwork.read(javaClass.getResource("/trails-fixture.network")!!.readBytes())
    private val points = listOf(RoutePoint(49.5, 20.52), RoutePoint(49.5, 20.54), RoutePoint(49.51, 20.55))
    private val planned = RoutePlanner(network).plan(points, Mode.HIKING)
    private val route = RouteUiState(points = points, planned = planned)
    private val ahead = Ahead(metres = 1_000.0, ascent = 100.0, seconds = 900.0)

    private fun followingTo(nextPoint: Int) = FollowingState(left = Left(nextPoint, ahead, ahead))

    @Test
    fun `a planned Route shows its totals`() {
        assertEquals(RouteLineShows.TOTALS, routeLineShows(route))
    }

    @Test
    fun `Following shows the next point, and the end once the next point is the last`() {
        assertEquals(RouteLineShows.NEXT, routeLineShows(route.copy(following = followingTo(1))))
        assertEquals(RouteLineShows.TO_END, routeLineShows(route.copy(following = followingTo(2))))
    }

    @Test
    fun `the leg back, once asked for, outranks what is left in every state`() {
        for (back in listOf(LegBack.Planning, LegBack.NoWay, LegBack.Found(planned))) {
            for (nextPoint in 1..2) {
                val following = followingTo(nextPoint).copy(back = back)
                assertEquals(RouteLineShows.BACK, routeLineShows(route.copy(following = following)))
            }
        }
    }

    @Test
    fun `a Route being planned again outranks the leg back`() {
        val following = followingTo(1).copy(back = LegBack.NoWay)
        assertEquals(RouteLineShows.PLANNING, routeLineShows(route.copy(following = following, planning = true)))
    }

    @Test
    fun `Following outranks its note, which shows once following has ended`() {
        val note = FollowingNote.NOT_FOUND
        assertEquals(RouteLineShows.NEXT, routeLineShows(route.copy(following = followingTo(1), followingNote = note)))
        assertEquals(RouteLineShows.NOTE, routeLineShows(route.copy(followingNote = FollowingNote.ENDED)))
    }

    @Test
    fun `a Route still being planned shows progress, and one that cannot be planned says so`() {
        assertEquals(RouteLineShows.PLANNING, routeLineShows(route.copy(planning = true)))
        assertEquals(RouteLineShows.PLANNING, routeLineShows(route.copy(planned = null)))
        assertEquals(RouteLineShows.UNAVAILABLE, routeLineShows(route.copy(unavailable = true)))
    }

    @Test
    fun `a single point shows its name`() {
        assertEquals(RouteLineShows.FIRST_POINT, routeLineShows(RouteUiState(points = points.take(1))))
    }
}
