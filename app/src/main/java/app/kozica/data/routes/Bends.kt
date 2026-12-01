package app.kozica.data.routes

import app.kozica.data.Mode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos

/** A sharp bend of docs/phase-7d.md § 6, [metres] along the line where it starts to turn. */
data class Bend(
    val metres: Double,
    val turn: Turn,
)

/**
 * Every sharp bend of [planned], in order, in Cycling only: where the line's bearing turns [BEND_DEGREES] or more
 * within [BEND_WITHIN_METRES], on a descent of [BEND_DESCENT] or more over the [BEND_DESCENT_OVER_METRES] before it,
 * and not within [BEARING_REACH_METRES] of one of [junctions], whose own call covers it.
 */
fun bendsOf(
    planned: PlannedRoute,
    junctions: List<Junction>,
): List<Bend> {
    if (planned.mode != Mode.CYCLING) return emptyList()
    val line = planned.line
    val corners = cornersOf(line)
    val bends = mutableListOf<Bend>()
    var from = 0
    var k = 0
    while (k < corners.size) {
        val start = shortestTurnTo(corners, from, k)
        if (start < 0) {
            k++
            continue
        }
        val end = turningOn(corners, start, k)
        val degrees = (start..end).sumOf { corners[it].degrees }
        val stretch = corners[start].metres..corners[end].metres
        if (descends(line, stretch.start) && junctions.none { it.metres nearTo stretch }) {
            bends += Bend(stretch.start, bendTurn(degrees))
        }
        from = end + 1
        k = end + 1
    }
    return bends
}

/** Where the line changes bearing, by [degrees] clockwise; only between two stretches ridden on the network. */
private class Corner(
    val metres: Double,
    val degrees: Double,
)

private fun cornersOf(line: List<RouteSample>): List<Corner> =
    (1 until line.lastIndex).mapNotNull { k ->
        if (line[k].approach != Approach.TRAIL || line[k + 1].approach != Approach.TRAIL) return@mapNotNull null
        val change = bearingOf(line[k], line[k + 1]) - bearingOf(line[k - 1], line[k])
        Corner(line[k].metres, (change % 360 + 540) % 360 - 180)
    }

/** The latest corner from [from] on at which a stretch ending at corner [end] turns a bend's worth; -1 if none does. */
private fun shortestTurnTo(
    corners: List<Corner>,
    from: Int,
    end: Int,
): Int {
    var sum = 0.0
    for (i in end downTo from) {
        if (corners[end].metres - corners[i].metres > BEND_WITHIN_METRES) return -1
        sum += corners[i].degrees
        if (abs(sum) >= BEND_DEGREES) return i
    }
    return -1
}

/**
 * The last corner of the bend from [start] to [end]: it goes on while each next corner is within
 * [BEND_WITHIN_METRES] of the last and the stretch reaching it still turns a bend's worth the same way, so a long
 * hairpin is one bend and two corners a straight apart are two.
 */
private fun turningOn(
    corners: List<Corner>,
    start: Int,
    end: Int,
): Int {
    val right = (start..end).sumOf { corners[it].degrees } > 0
    var last = end
    while (last + 1 < corners.size) {
        val next = corners[last + 1]
        if (next.metres - corners[last].metres > BEND_WITHIN_METRES) break
        val window = (start..last + 1).filter { next.metres - corners[it].metres <= BEND_WITHIN_METRES }
        val sum = window.sumOf { corners[it].degrees }
        if (abs(sum) < BEND_DEGREES || (sum > 0) != right) break
        last++
    }
    val sign = if (right) 1 else -1
    while (last > end && corners[last].degrees * sign < 1.0) last--
    return last
}

/** A bend under [BEND_DESCENT_OVER_METRES] from the line's start has no descent to measure, and is none. */
private fun descends(
    line: List<RouteSample>,
    metres: Double,
): Boolean {
    val before = metres - BEND_DESCENT_OVER_METRES
    if (before < 0) return false
    return heightAt(line, before) - heightAt(line, metres) >= BEND_DESCENT * BEND_DESCENT_OVER_METRES
}

private fun heightAt(
    line: List<RouteSample>,
    metres: Double,
): Double {
    val k = line.indexOfFirst { it.metres >= metres }
    if (k <= 0) return (if (k == 0) line.first() else line.last()).heightMetres
    val a = line[k - 1]
    val b = line[k]
    val span = b.metres - a.metres
    val t = if (span == 0.0) 0.0 else (metres - a.metres) / span
    return a.heightMetres + (b.heightMetres - a.heightMetres) * t
}

private infix fun Double.nearTo(stretch: ClosedFloatingPointRange<Double>): Boolean =
    this >= stretch.start - BEARING_REACH_METRES && this <= stretch.endInclusive + BEARING_REACH_METRES

private fun bendTurn(degrees: Double): Turn {
    val right = degrees > 0
    return if (abs(degrees) > TURN_UP_TO_DEGREES) {
        if (right) Turn.SHARP_RIGHT else Turn.SHARP_LEFT
    } else {
        if (right) Turn.RIGHT else Turn.LEFT
    }
}

private fun bearingOf(
    from: RouteSample,
    to: RouteSample,
): Double {
    val east = (to.longitude - from.longitude) * cos(from.latitude * PI / 180)
    val north = to.latitude - from.latitude
    return atan2(east, north) * 180 / PI
}

val Turn.isLeft: Boolean get() = this == Turn.SLIGHT_LEFT || this == Turn.LEFT || this == Turn.SHARP_LEFT

/** docs/phase-7d.md § 6's thresholds, provisional until real descents (R7) set them. */
internal const val BEND_DEGREES = 60.0
internal const val BEND_WITHIN_METRES = 25.0
internal const val BEND_DESCENT = 0.06
internal const val BEND_DESCENT_OVER_METRES = 100.0

/** "About 50 m before" (§ 6): the warning's distance. */
internal const val BEND_WARNING_METRES = 50.0
