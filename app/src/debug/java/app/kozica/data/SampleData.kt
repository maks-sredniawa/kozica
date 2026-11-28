package app.kozica.data

import app.kozica.data.hikes.Track
import app.kozica.data.hikes.TrackPoint
import app.kozica.data.routes.PlannedRoute
import app.kozica.data.routes.RoutePoint
import app.kozica.data.routes.RouteSample
import app.kozica.data.routes.Router
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.util.Locale
import java.util.UUID
import kotlin.math.ceil
import kotlin.math.roundToLong

/** The debug fixture: two saved Routes in the Tatry, the same every time (docs/phase-0.md § 2). */
object SampleData {
    suspend fun seed(repository: RouteRepository) {
        wipe(repository)
        repository.save(
            null,
            "Kuźnice – Morskie Oko",
            listOf(
                RoutePoint(49.2702510, 19.9808508, "Kuźnice"),
                RoutePoint(49.2190881, 20.0163920, "Zawrat"),
                RoutePoint(49.1987000, 20.0712000, "Morskie Oko"),
            ),
            Mode.HIKING,
            BikeRouteFilter.ALL,
        )
        repository.save(
            null,
            "Kasprowy Wierch",
            listOf(
                RoutePoint(49.2702510, 19.9808508, "Kuźnice"),
                RoutePoint(49.2318000, 19.9818000, "Kasprowy Wierch"),
            ),
            Mode.HIKING,
            BikeRouteFilter.ALL,
        )
    }

    suspend fun wipe(repository: RouteRepository) {
        for (route in repository.observeAll().first()) repository.delete(route.id)
    }

    /**
     * The `hikes` variant: two Hikes recorded through the same path a Stop takes. Kuźnice to
     * Kasprowy Wierch with a pause at Myślenickie Turnie, inside the Tatry, so its ascent is the
     * grid's; and a walk along the Vistula in Warsaw, outside every Region, so it is GPS's.
     */
    suspend fun seedHikes(repository: OutingRepository) {
        for (hike in repository.observeEnded().first()) repository.delete(hike.id)
        val morning = Instant.parse("2026-09-12T06:30:00Z")
        hike(
            repository,
            "Kuźnice – Kasprowy Wierch",
            morning,
            listOf(
                line(49.2700, 19.9810, 49.2510, 19.9700, 1_020.0, 1_360.0, 400),
                line(49.2510, 19.9700, 49.2320, 19.9820, null, null, 450),
            ),
            pauseMillis = 20 * 60_000L,
        )
        hike(
            repository,
            "Wisła",
            morning.plusSeconds(3 * 24 * 3_600),
            listOf(line(52.2550, 21.0350, 52.2290, 21.0500, 118.0, 152.0, 300)),
            pauseMillis = 0,
        )
        repository.fillClimbs()
    }

    /**
     * The `route-hike` variant, for docs/phase-6.md's R6: Kuźnice to Kasprowy Wierch planned over the
     * Trails, then its planned line recorded as a Hike, so the two ascents can be read side by side.
     */
    suspend fun seedRouteHike(
        repository: OutingRepository,
        plan: suspend (List<RoutePoint>) -> PlannedRoute?,
    ) {
        val points =
            listOf(RoutePoint(49.2702510, 19.9808508, "Kuźnice"), RoutePoint(49.2318000, 19.9818000, "Kasprowy Wierch"))
        val planned = plan(points) ?: error("no Trail network in this build")
        hike(
            repository,
            "R6 · ${Math.round(planned.ascent)} m planned",
            Instant.parse("2026-09-20T06:30:00Z"),
            listOf(Stretch(planned.line.map { Triple(it.latitude, it.longitude, null) })),
            pauseMillis = 0,
        )
        repository.fillClimbs()
    }

    /**
     * The `pace` variant, for docs/phase-6b.md § 2: Kuźnice to Kasprowy Wierch walked three times at
     * three speeds, every height the grid's, so the Pace is their middle one.
     */
    suspend fun seedPace(repository: OutingRepository) {
        for (hike in repository.observeEnded().first()) repository.delete(hike.id)
        listOf(12_000L, 15_000L, 18_000L).forEachIndexed { day, fixMillis ->
            hike(
                repository,
                "Pace ${fixMillis / 1000} s",
                Instant.parse("2026-09-12T06:30:00Z").plusSeconds(day * 24 * 3_600L),
                listOf(line(49.2700, 19.9810, 49.2320, 19.9820, null, null, 850)),
                pauseMillis = 0,
                fixMillis = fixMillis,
            )
        }
        repository.fillClimbs()
    }

    /**
     * The `ride-pace` variant, for docs/phase-7c.md's R5: [points] planned as a Touring ride, its line
     * recorded as three Rides on Gravel at 0.78, 0.80 and 0.83 of the riding rule's time for their own
     * Track, a fix every [RIDE_FIX_METRES] or less at one speed throughout, so Gravel's Touring Pace is their median, 0.80. Szosa is added
     * with no Rides, and Gravel made the current Bike. Every Outing before it is deleted.
     *
     * @param ruleSeconds the rule's time for a Track as the Ride Pace reads it; null without the grid's heights.
     */
    suspend fun seedRidePace(
        outings: OutingRepository,
        bikes: BikeRepository,
        points: List<RoutePoint>,
        plan: suspend (List<RoutePoint>) -> PlannedRoute?,
        ruleSeconds: suspend (Track) -> Double?,
    ) {
        val planned = plan(points)?.takeIf { it.complete } ?: error("no Touring way between the points")
        val line = resampled(planned.line, RIDE_FIX_METRES)
        val total = line.zipWithNext { (a, b), (c, d) -> Router.metres(a, b, c, d) }.sum()
        val rule =
            ruleSeconds(listOf(line.map { (lat, lon) -> TrackPoint(0, lat, lon, null) }))
                ?: error(
                    "no grid height along the line: the relief is not on the phone, or the line leaves the Regions",
                )
        for (outing in outings.observeEnded().first()) outings.delete(outing.id)
        for (name in listOf("Gravel", "Szosa")) bikes.add(name)
        val gravel =
            bikes
                .observeAll()
                .first()
                .first { it.bike.name == "Gravel" }
                .bike.id
        bikes.setCurrent(gravel)
        listOf(0.78, 0.80, 0.83).forEachIndexed { day, ratio ->
            val id = UUID.randomUUID().toString()
            val start = Instant.parse("2026-09-12T07:00:00Z").plusSeconds(day * 24 * 3_600L)
            outings.start(id, start, Mode.CYCLING, gravel)
            var along = 0.0
            line.forEachIndexed { i, (lat, lon) ->
                if (i > 0) along += Router.metres(line[i - 1].first, line[i - 1].second, lat, lon)
                val at = start.toEpochMilli() + (rule * ratio * 1000 * along / total).roundToLong()
                outings.addPoint(id, 0, TrackPoint(at, lat, lon, null))
            }
            outings.finish(id, start) { _, _ -> "Ride ${"%.2f".format(Locale.ROOT, ratio)}" }
        }
        outings.fillClimbs()
    }

    /** Points every [step] metres or less along [line], its ends included. */
    private fun resampled(
        line: List<RouteSample>,
        step: Double,
    ): List<Pair<Double, Double>> =
        buildList {
            add(line.first().latitude to line.first().longitude)
            for ((a, b) in line.zipWithNext()) {
                val metres = Router.metres(a.latitude, a.longitude, b.latitude, b.longitude)
                val pieces = ceil(metres / step).toInt()
                for (k in 1..pieces) {
                    val t = k.toDouble() / pieces
                    add(a.latitude + (b.latitude - a.latitude) * t to a.longitude + (b.longitude - a.longitude) * t)
                }
            }
        }

    private class Stretch(
        val points: List<Triple<Double, Double, Double?>>,
    )

    /** [count] fixes 15 s apart from one end to the other, the height straight between the two or none. */
    private fun line(
        fromLat: Double,
        fromLon: Double,
        toLat: Double,
        toLon: Double,
        fromHeight: Double?,
        toHeight: Double?,
        count: Int,
    ) = Stretch(
        List(count) { i ->
            val t = i / (count - 1.0)
            val height = if (fromHeight != null && toHeight != null) fromHeight + (toHeight - fromHeight) * t else null
            Triple(fromLat + (toLat - fromLat) * t, fromLon + (toLon - fromLon) * t, height)
        },
    )

    private suspend fun hike(
        repository: OutingRepository,
        name: String,
        start: Instant,
        stretches: List<Stretch>,
        pauseMillis: Long,
        fixMillis: Long = FIX_MILLIS,
    ) {
        val id = UUID.randomUUID().toString()
        repository.start(id, start)
        var time = start.toEpochMilli()
        stretches.forEachIndexed { stretch, line ->
            if (stretch > 0) time += pauseMillis
            for ((latitude, longitude, height) in line.points) {
                time += fixMillis
                repository.addPoint(id, stretch, TrackPoint(time, latitude, longitude, height))
            }
        }
        repository.finish(id, Instant.ofEpochMilli(time)) { _, _ -> name }
    }

    private const val FIX_MILLIS = 15_000L
    private const val RIDE_FIX_METRES = 30.0
}
