package app.kozica.data.hikes

import app.kozica.data.BikeRouteKind

/** docs/phase-7c.md § 5. */
internal const val RIDE_PACE_FLOOR = 0.5
internal const val RIDE_PACE_RIDES_NEEDED = 3
internal const val RIDE_PACE_RIDES_READ = 10
internal const val RIDE_COUNTING_MIN_METRES = 5000.0
internal const val RIDE_COUNTING_MIN_MOVING_SECONDS = 1200L
private val RIDE_COUNTING_RATIOS = 0.4..2.5

/** A Bike's riding time for one kind against the riding rule, from [rides] counting Rides; [floored] where their median was faster than [RIDE_PACE_FLOOR]. */
data class RidePace(
    val factor: Double,
    val rides: Int,
    val floored: Boolean,
)

/** One Ride as the Ride Pace reads it; [timing] null where it was not read. */
data class RideSample(
    val metres: Double,
    val movingSeconds: Long,
    val timing: RideTiming?,
) {
    val ratio: Double? get() = timing?.ruleSeconds?.takeIf { it > 0 }?.let { movingSeconds / it }

    val counts: Boolean get() = mayCount && ratio?.let { it in RIDE_COUNTING_RATIOS } == true

    /** Whether reading the Track could still make this Ride count. */
    val mayCount: Boolean
        get() = metres >= RIDE_COUNTING_MIN_METRES && movingSeconds >= RIDE_COUNTING_MIN_MOVING_SECONDS
}

/** [samples] newest first: the median ratio of the [RIDE_PACE_RIDES_READ] newest of [kind] that count, once [RIDE_PACE_RIDES_NEEDED] do, never under [RIDE_PACE_FLOOR]. */
fun ridePaceOf(
    samples: List<RideSample>,
    kind: BikeRouteKind,
): RidePace? {
    val ratios =
        samples
            .filter { it.counts && it.timing?.kind == kind }
            .take(RIDE_PACE_RIDES_READ)
            .mapNotNull { it.ratio }
            .sorted()
    if (ratios.size < RIDE_PACE_RIDES_NEEDED) return null
    val median = medianOf(ratios)
    return RidePace(median.coerceAtLeast(RIDE_PACE_FLOOR), ratios.size, floored = median < RIDE_PACE_FLOOR)
}

/** Whose Pace: a Bike's by its id, or the Rides with no Bike's when [bikeId] is null. */
data class RidePaceKey(
    val bikeId: String?,
    val kind: BikeRouteKind,
)

/** The current Bike's two Paces, [bikeId] and [bikeName] null for no Bike. */
data class BikePace(
    val bikeId: String? = null,
    val bikeName: String? = null,
    val touring: RidePace? = null,
    val mtb: RidePace? = null,
) {
    /** For a Route planned under [kind]; none for a walk. */
    fun of(kind: BikeRouteKind?): RidePace? =
        when (kind) {
            BikeRouteKind.TOURING -> touring
            BikeRouteKind.MTB -> mtb
            null -> null
        }
}

fun Map<RidePaceKey, RidePace>.forBike(
    bikeId: String?,
    bikeName: String?,
) = BikePace(
    bikeId,
    bikeName,
    this[RidePaceKey(bikeId, BikeRouteKind.TOURING)],
    this[RidePaceKey(bikeId, BikeRouteKind.MTB)],
)
