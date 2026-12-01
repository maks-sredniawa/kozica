package app.kozica.data.routes

import kotlin.math.roundToInt

/** One sentence of docs/phase-7d.md § 4's table, before it is put into words. */
sealed interface Announcement {
    /** "In 150 metres, turn left onto the red Bike route": [metres] already rounded to 10 m. */
    data class Ahead(
        val junction: Junction,
        val metres: Int,
    ) : Announcement

    /** "Turn left now", with "then right" where the next Junction is under [THEN_UNDER_METRES] after it. */
    data class Now(
        val junction: Junction,
        val then: Turn?,
    ) : Announcement

    /** "Sharp bend left in 50 metres" (docs/phase-7d.md § 6): [metres] already rounded to 10 m. */
    data class SharpBend(
        val bend: Bend,
        val metres: Int,
    ) : Announcement

    data object LeftRoute : Announcement

    data object BackOnRoute : Announcement

    data class Reached(
        val name: String,
    ) : Announcement

    data object Arrived : Announcement
}

data class ViaPoint(
    val metres: Double,
    val name: String,
)

/** The named via points of [planned], whose [points] carry the names; the start and the end are none. */
fun viaPointsOf(
    planned: PlannedRoute,
    points: List<RoutePoint>,
): List<ViaPoint> =
    (1 until points.lastIndex).mapNotNull { k ->
        val name = points[k].label?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
        val metres = planned.metresToPoint.getOrNull(k) ?: return@mapNotNull null
        ViaPoint(metres, name)
    }

/**
 * What the voice says while a Route is Followed (docs/phase-7d.md § 4): fed Progress along the Route, the
 * leaving rule's banner, Progress along a leg back and the end, it returns the sentences due, each once.
 */
class Announcements(
    junctions: List<Junction>,
    private val viaPoints: List<ViaPoint>,
    bends: List<Bend> = emptyList(),
) {
    private val route = Calls(junctions)
    private val warnings = BendWarnings(bends, junctions)
    private var back: Calls? = null
    private var backKey: Any? = null
    private var lastMetres: Double? = null
    private var nextVia = 0
    private var leftSaid = false
    private var arrived = false

    fun progress(metres: Double): List<Announcement> {
        if (arrived) return emptyList()
        val due = mutableListOf<Announcement>()
        val before = lastMetres
        if (leftSaid && (before == null || metres > before)) {
            due += Announcement.BackOnRoute
            leftSaid = false
        }
        if (before != null && metres > before) {
            back = null
            backKey = null
        }
        var reached: ViaPoint? = null
        while (nextVia < viaPoints.size && viaPoints[nextVia].metres <= metres) {
            reached = viaPoints[nextVia]
            nextVia++
        }
        // One already behind the first Progress (a Route resumed part-way) is not news.
        if (before != null) reached?.let { due += Announcement.Reached(it.name) }
        lastMetres = maxOf(before ?: metres, metres)
        due += warnings.at(metres)
        due += route.at(metres)
        return due
    }

    /** The leaving banner is [shown] or not; "You've left the Route" is said once until Progress moves again. */
    fun leaving(shown: Boolean): List<Announcement> {
        if (arrived || !shown || leftSaid) return emptyList()
        leftSaid = true
        return listOf(Announcement.LeftRoute)
    }

    /** Progress [metres] along the leg back [key], whose Junctions are [junctions]; a new [key] starts them over. */
    fun legBack(
        key: Any,
        junctions: List<Junction>,
        metres: Double,
    ): List<Announcement> {
        if (arrived) return emptyList()
        val calls =
            back?.takeIf { backKey === key } ?: Calls(junctions).also {
                back = it
                backKey = key
            }
        return calls.at(metres)
    }

    fun arrived(): List<Announcement> {
        if (arrived) return emptyList()
        arrived = true
        return listOf(Announcement.Arrived)
    }
}

/**
 * The 150 m and 30 m calls of one line's Junctions, one Junction at a time: the next one's calls are due only
 * once Progress has passed the one before it. A Junction first seen inside [AHEAD_METRES] loses its 150 m
 * call, and one first seen inside [NOW_METRES] both, being said only through the previous call's "then".
 */
private class Calls(
    private val junctions: List<Junction>,
) {
    private var next = 0
    private var seen = false
    private var aheadSaid = false
    private var nowSaid = false

    fun at(metres: Double): List<Announcement> {
        while (next < junctions.size && junctions[next].metres <= metres) {
            next++
            seen = false
            aheadSaid = false
            nowSaid = false
        }
        val junction = junctions.getOrNull(next) ?: return emptyList()
        val away = junction.metres - metres
        if (!seen) {
            seen = true
            aheadSaid = away <= AHEAD_METRES
            nowSaid = away <= NOW_METRES
        }
        return when {
            !nowSaid && away <= NOW_METRES -> {
                nowSaid = true
                aheadSaid = true
                val after = junctions.getOrNull(next + 1)?.takeIf { it.metres - junction.metres < THEN_UNDER_METRES }
                listOf(Announcement.Now(junction, after?.turn))
            }
            !aheadSaid && away <= AHEAD_METRES -> {
                aheadSaid = true
                listOf(Announcement.Ahead(junction, roundedMetres(away)))
            }
            else -> emptyList()
        }
    }
}

/**
 * The warning of each sharp bend, once, about [BEND_WARNING_METRES] before it; those within that at the first
 * Progress are not warned, as a Junction inside 150 m loses its first call. A bend past the next Junction waits
 * until that Junction is passed, so warnings and calls come in the line's order, a bend before its Junction's call.
 */
private class BendWarnings(
    private val bends: List<Bend>,
    private val junctions: List<Junction>,
) {
    private var next = 0
    private var started = false

    fun at(metres: Double): List<Announcement> {
        val skipTo = if (started) metres else metres + BEND_WARNING_METRES
        started = true
        while (next < bends.size && bends[next].metres <= skipTo) next++
        val bend = bends.getOrNull(next) ?: return emptyList()
        val junction = junctions.firstOrNull { it.metres > metres }
        if (junction != null && junction.metres < bend.metres) return emptyList()
        val away = bend.metres - metres
        if (away > BEND_WARNING_METRES) return emptyList()
        next++
        return listOf(Announcement.SharpBend(bend, roundedMetres(away)))
    }
}

/** docs/phase-7d.md § 4's distances, provisional until the replayed rides and a real one. */
internal const val AHEAD_METRES = 150.0
internal const val NOW_METRES = 30.0
internal const val THEN_UNDER_METRES = 60.0

/** The 10 m steps both the voice and the card count in (docs/phase-7d.md § 4), never 0 m before a Junction. */
internal fun roundedMetres(metres: Double): Int =
    (metres / ROUNDING_METRES).roundToInt().coerceAtLeast(1) * ROUNDING_METRES

private const val ROUNDING_METRES = 10
