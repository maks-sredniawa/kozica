package app.kozica.data.routes

import app.kozica.data.BikeRouteFilter
import app.kozica.data.Mode

/**
 * What a Route may use and how its time counts: in Hiking phase 5's walk over the Trails, in Cycling
 * docs/phase-7b.md § 3's ride over the Bike routes [filter] allows, never against their rider direction.
 */
internal class Travel(
    private val network: TrailNetwork,
    val mode: Mode,
    filter: BikeRouteFilter,
) {
    private val cycling = mode == Mode.CYCLING
    private val kinds =
        when (filter) {
            BikeRouteFilter.ALL -> TrailNetwork.SET_TOURING or TrailNetwork.SET_MTB
            BikeRouteFilter.TOURING -> TrailNetwork.SET_TOURING
            BikeRouteFilter.MTB -> TrailNetwork.SET_MTB
        }

    fun allows(edge: Int): Boolean = if (cycling) network.isBikeRoute(edge, kinds) else network.isTrail(edge)

    fun forward(edge: Int): Boolean = if (cycling) network.canRide(edge, kinds, true) else network.canWalkForward(edge)

    fun backward(edge: Int): Boolean =
        if (cycling) network.canRide(edge, kinds, false) else network.canWalkBackward(edge)

    fun seconds(
        edge: Int,
        forward: Boolean,
    ): Double {
        val seconds =
            when {
                cycling && forward -> network.edgeRidingForward
                cycling -> network.edgeRidingBackward
                forward -> network.edgeSecondsForward
                else -> network.edgeSecondsBackward
            }
        return seconds[edge].toDouble()
    }

    /** Whether [edge] may be taken one way only, so a Route along it is checked only its own way (docs/phase-6c.md § 5). */
    fun oneWay(edge: Int): Boolean =
        if (cycling) !(forward(edge) && backward(edge)) else network.edgeOneway[edge].toInt() != 0

    fun part(
        edge: Int,
        from: Double,
        to: Double,
    ): EdgePart = network.part(edge, from, to, mode)

    /** From a point to where it joins the network, where nothing is known of the way. */
    val offNetworkMetresPerSecond: Double = offNetworkMetresPerSecondIn(mode)

    val fastestMetresPerSecond: Double = fastestMetresPerSecondIn(mode)
}

/** Travel's off-network speed, which a Ride's pieces off the Bike routes are timed at too (docs/phase-7c.md § 5). */
internal fun offNetworkMetresPerSecondIn(mode: Mode): Double =
    when (mode) {
        Mode.CYCLING -> RIDING_FLAT_KMH[TrailNetwork.ROUGH] / 3.6
        Mode.HIKING -> FLAT_METRES_PER_SECOND
    }

/** No edge and no join in [mode] is counted faster than this, so A*'s straight line at it never overestimates. */
internal fun fastestMetresPerSecondIn(mode: Mode): Double =
    when (mode) {
        Mode.CYCLING -> maxOf(RIDING_FLAT_KMH.max(), RIDING_DESCENT_CAP_KMH.max()) / 3.6
        Mode.HIKING -> FLAT_METRES_PER_SECOND
    }
