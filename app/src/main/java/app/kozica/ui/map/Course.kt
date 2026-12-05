package app.kozica.ui.map

import app.kozica.data.hikes.Track
import app.kozica.data.routes.Router
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** A fix the Course counts, [atMillis] by the phone's monotonic clock. */
data class CourseFix(
    val latitude: Double,
    val longitude: Double,
    val atMillis: Long,
)

/** The user's Course in degrees clockwise from north, and whether their last [COURSE_METRES] took under [MOVING_MILLIS]. */
data class Course(
    val bearing: Double,
    val moving: Boolean,
)

/**
 * The fixes with [fix] added that [courseOf] needs, now and at the next fix: the newest one at least [COURSE_METRES]
 * from it and those of the last [MOVING_MILLIS], so standing still keeps the last Course (docs/phase-6d.md § 2) and
 * the list stays bounded. A gap longer than [MOVING_MILLIS] starts it over, so an old last-known fix never counts,
 * and a fix no newer than the last, such as the last-known one handed again when the reader restarts, is left out.
 */
fun List<CourseFix>.withFix(fix: CourseFix): List<CourseFix> {
    val previous = lastOrNull()
    if (previous != null && fix.atMillis <= previous.atMillis) return this
    if (previous != null && fix.atMillis - previous.atMillis > MOVING_MILLIS) return listOf(fix)
    val fixes = this + fix
    val anchor = anchorIndex(fixes)
    if (anchor < 0) return fixes.takeLast(MAX_COURSE_FIXES)
    val recent = fixes.indexOfFirst { fix.atMillis - it.atMillis <= MOVING_MILLIS }
    return if (recent <= anchor) {
        fixes.subList(anchor, fixes.size).toList()
    } else {
        listOf(fixes[anchor]) + fixes.subList(recent, fixes.size)
    }
}

/**
 * [courseOf] with [fixes] led by the points of [track]'s last stretch from the 60 s before the newest fix that come
 * before the first: the map's own fixes start over each time it comes back to the foreground, and the Track holds what
 * it did not see meanwhile.
 * [offsetMillis] takes a point's wall-clock time to the fixes' monotonic one.
 */
fun courseOf(
    fixes: List<CourseFix>,
    track: Track,
    offsetMillis: Long,
): Course? {
    val first = fixes.firstOrNull() ?: return null
    val since = fixes.last().atMillis - MOVING_MILLIS
    val recorded =
        track
            .lastOrNull()
            .orEmpty()
            .takeLastWhile { it.timeMillis + offsetMillis >= since }
            .map { CourseFix(it.latitude, it.longitude, it.timeMillis + offsetMillis) }
            .filter { it.atMillis < first.atMillis }
    if (recorded.isEmpty()) return courseOf(fixes)
    return courseOf((recorded + fixes).fold(emptyList<CourseFix>()) { kept, fix -> kept.withFix(fix) })
}

/** The bearing from the newest fix at least [COURSE_METRES] back to the newest, or null before the user has gone that far. */
fun courseOf(fixes: List<CourseFix>): Course? {
    val anchor = anchorIndex(fixes).takeIf { it >= 0 }?.let(fixes::get) ?: return null
    val newest = fixes.last()
    return Course(
        bearing = bearing(anchor.latitude, anchor.longitude, newest.latitude, newest.longitude),
        moving = newest.atMillis - anchor.atMillis < MOVING_MILLIS,
    )
}

/** The bearing course-up turns the map to from [mapBearing], along the shorter arc, or null when [course] is within [TURN_DEGREES]. */
fun turnFor(
    mapBearing: Double,
    course: Double,
): Double? {
    val delta = ((course - mapBearing) % 360 + 540) % 360 - 180
    return if (abs(delta) >= TURN_DEGREES) mapBearing + delta else null
}

private fun anchorIndex(fixes: List<CourseFix>): Int {
    val newest = fixes.lastOrNull() ?: return -1
    return (fixes.size - 2 downTo 0).firstOrNull { i ->
        Router.metres(fixes[i].latitude, fixes[i].longitude, newest.latitude, newest.longitude) >= COURSE_METRES
    } ?: -1
}

private fun bearing(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double,
): Double {
    val p1 = lat1 * PI / 180
    val p2 = lat2 * PI / 180
    val dl = (lon2 - lon1) * PI / 180
    val y = sin(dl) * cos(p2)
    val x = cos(p1) * sin(p2) - sin(p1) * cos(p2) * cos(dl)
    return (atan2(y, x) * 180 / PI + 360) % 360
}

/** docs/phase-6d.md § 2–3; the real hike's reading may move them, nothing else should. */
const val COURSE_METRES = 20.0
const val TURN_DEGREES = 15.0
const val MOVING_MILLIS = 60_000L

// A cap for a user who never gets 20 m from where they started, at one fix a second.
private const val MAX_COURSE_FIXES = 600
