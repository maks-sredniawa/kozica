package app.kozica.data.hikes

import app.kozica.data.BikeRouteKind
import app.kozica.data.Mode
import app.kozica.data.OutingSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Every Bike's [RidePace] per kind, and the Rides with no Bike's, read again whenever the ended Outings or
 * the relief change; nothing of it is stored, so a delete, a trim, a Ride's Bike changed or a Ride made a
 * Hike changes it at once (docs/phase-7c.md § 5). Hikes never teach it, whatever Bike they keep.
 *
 * @param outings newest first, Hikes and Rides alike.
 * @param relief whether the relief is on the phone, which decides whether a Track's heights are the grid's.
 * @param timingOf matches a Ride's Track and times it by the riding rule; throws where the read failed.
 */
class RidePaces(
    outings: Flow<List<OutingSummary>>,
    relief: Flow<Boolean>,
    private val timingOf: suspend (id: String) -> RideTiming?,
) {
    // By id and length, since a trim changes the length, and for one state of the relief.
    private val timed = mutableMapOf<Pair<String, Double>, RideTiming?>()
    private var timedWithRelief: Boolean? = null
    private val readFailed = mutableSetOf<String>()

    val paces: Flow<Map<RidePaceKey, RidePace>> =
        combine(outings, relief.distinctUntilChanged()) { outings, relief ->
            if (relief != timedWithRelief) {
                timed.clear()
                timedWithRelief = relief
            }
            val rides = outings.filter { it.mode == Mode.CYCLING }
            val samples = samples(rides)
            val paces =
                rides
                    .map { it.bikeId }
                    .distinct()
                    .flatMap { bikeId ->
                        val own = rides.indices.filter { rides[it].bikeId == bikeId }.mapNotNull { samples[it] }
                        BikeRouteKind.entries.mapNotNull { kind ->
                            ridePaceOf(own, kind)?.let { RidePaceKey(bikeId, kind) to it }
                        }
                    }.toMap()
            logRidePace(rides.mapIndexed { i, ride -> ride to samples[i] }, paces, readFailed)
            paces
        }.distinctUntilChanged()

    /** One per Ride, null for one not read since its Bike's two kinds already have enough newer Rides. */
    private suspend fun samples(rides: List<OutingSummary>): List<RideSample?> {
        val counting = mutableMapOf<RidePaceKey, Int>()
        return rides.map { ride ->
            val full =
                BikeRouteKind.entries.all { kind ->
                    (counting[RidePaceKey(ride.bikeId, kind)] ?: 0) >=
                        RIDE_PACE_RIDES_READ
                }
            if (full) return@map null
            val sample = RideSample(ride.metres, ride.movingSeconds, timing = null)
            val read = if (sample.mayCount) sample.copy(timing = timing(ride)) else sample
            read.timing?.takeIf { read.counts }?.let { timing ->
                counting.merge(RidePaceKey(ride.bikeId, timing.kind), 1, Int::plus)
            }
            read
        }
    }

    private suspend fun timing(ride: OutingSummary): RideTiming? {
        val key = ride.id to ride.metres
        if (key in timed) return timed[key]
        return try {
            timingOf(ride.id).also {
                timed[key] = it
                readFailed -= ride.id
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            readFailed += ride.id
            null
        }
    }
}
