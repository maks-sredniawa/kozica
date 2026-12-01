package app.kozica.data.routes

import android.location.Location
import android.os.SystemClock
import app.kozica.data.Mode
import java.util.concurrent.atomic.AtomicLong

/**
 * docs/phase-6b.md § 3: what is left from [progress], which is null until the first fix that counts;
 * § 4: whether the user is leaving the Route, and the leg back to it once asked for; docs/phase-7d.md
 * § 3: the Route's Junctions, empty until read, and [seenFrom] the Progress they were first seen at; § 4: whether
 * the card's mute segment has silenced the voice; § 6: the Route's sharp bends, read with its Junctions. [session]
 * names the [FollowingSession] it is of and [revision] orders its changes, so a report that arrives late never undoes
 * a newer one.
 */
data class FollowingState(
    val progress: Progress? = null,
    val left: Left,
    val leaving: Leaving? = null,
    val back: LegBack? = null,
    val junctions: List<Junction> = emptyList(),
    val bends: List<Bend> = emptyList(),
    val muted: Boolean = false,
    val seenFrom: Double? = null,
    val ended: Boolean = false,
    val session: Long = 0,
    val revision: Long = 0,
) {
    /** docs/phase-7d.md § 2: the leg back's next Junction while one is followed, else the Route's; null past the last. */
    val nextJunction: NextJunction?
        get() {
            val found = back as? LegBack.Found
            return if (found != null) {
                nextJunctionOf(found.junctions, found.progress?.metres, found.seenFrom)
            } else {
                nextJunctionOf(junctions, progress?.metres, seenFrom)
            }
        }

    /**
     * What the card shows: the next Junction, or with [bendsShown] the next sharp bend where it is nearer
     * (docs/phase-7d.md § 6). A leg back's bends are not read.
     */
    fun cue(bendsShown: Boolean): Cue? {
        val junction = nextJunction
        if (!bendsShown || back is LegBack.Found) return junction
        val bend = nextBendOf(bends, progress?.metres, seenFrom) ?: return junction
        return if (junction == null || bend.metres < junction.metres) bend else junction
    }

    fun newerThan(other: FollowingState): Boolean = session == other.session && revision > other.revision
}

/**
 * The first of [junctions] ahead of [at], skipping those the voice never announces (docs/phase-7d.md § 4): within
 * [NOW_METRES] of [seenFrom], where Following, or the leg back, first saw them. Before then, [at] stands in for it.
 */
internal fun nextJunctionOf(
    junctions: List<Junction>,
    at: Double?,
    seenFrom: Double?,
): NextJunction? {
    val metres = at ?: 0.0
    val start = seenFrom ?: metres
    return junctions
        .firstOrNull { it.metres > metres && it.metres - start > NOW_METRES }
        ?.let { NextJunction(it, it.metres - metres) }
}

/** The first of [bends] ahead of [at], skipping those the voice never warns of: within its distance of [seenFrom]. */
internal fun nextBendOf(
    bends: List<Bend>,
    at: Double?,
    seenFrom: Double?,
): NextBend? {
    val metres = at ?: 0.0
    val start = seenFrom ?: metres
    return bends
        .firstOrNull { it.metres > metres && it.metres - start > BEND_WARNING_METRES }
        ?.let { NextBend(it, it.metres - metres) }
}

/** What the junction card shows, [metres] ahead along the line. */
sealed interface Cue {
    val metres: Double
}

data class NextJunction(
    val junction: Junction,
    override val metres: Double,
) : Cue

data class NextBend(
    val bend: Bend,
    override val metres: Double,
) : Cue

/** The leg back to the Route, planned by the router as it is and never part of the Route. */
sealed interface LegBack {
    data object Planning : LegBack

    /** [progress] is along the leg back, null until a fix that counts is matched to it, and [seenFrom] the first. */
    data class Found(
        val planned: PlannedRoute,
        val junctions: List<Junction> = emptyList(),
        val progress: Progress? = null,
        val seenFrom: Double? = null,
    ) : LegBack

    data object NoWay : LegBack
}

/** A sentence due, with the line's [metres] it fell due at, for the voice's log. */
data class Due(
    val announcement: Announcement,
    val metres: Double?,
)

/** What one fix did: the sentences it made due, and for the follow log its distance from the line and the window's reach. */
data class Fixed(
    val due: List<Due>,
    val before: Progress?,
    val metres: Double,
    val reach: Double,
)

/**
 * One Following of a complete [planned] Route, from Follow to Stop or its end, whoever feeds it fixes: the map, or
 * the recording while it records a Ride (docs/phase-7d.md § 5), so there is one Following, never two. [route] is
 * what is stored of it. Every call runs whole under the object's lock, since the two may overlap at a hand-over.
 */
class FollowingSession(
    val planned: PlannedRoute,
    val route: FollowedRoute,
    progress: Progress?,
) {
    private val line = FollowedLine(planned)
    private var backLine: Pair<PlannedRoute, FollowedLine>? = null
    private var announcements: Announcements? = null
    private val id = sessions.incrementAndGet()
    private var revisions = 0L

    @Volatile
    var state: FollowingState
        private set

    init {
        val kept = progress?.let { it.copy(metres = it.metres.coerceIn(0.0, line.metres)) }
        state = FollowingState(progress = kept, left = line.left(kept ?: Progress(0.0, 0)), session = id)
    }

    /**
     * The Route's [junctions] and [bends], read once it is followed. In Cycling the voice's calls are settled at the
     * same Progress as the card's seenFrom, so the voice and the card skip the same Junctions and bends.
     */
    @Synchronized
    fun junctionsRead(
        junctions: List<Junction>,
        bends: List<Bend> = emptyList(),
    ): List<Due> {
        val at = state.progress?.metres
        val due =
            if (planned.mode == Mode.CYCLING) {
                val calls =
                    Announcements(junctions, viaPointsOf(planned, route.points), bends).also { announcements = it }
                at?.let { calls.progress(it).at(it) }.orEmpty()
            } else {
                emptyList()
            }
        change { it.copy(junctions = junctions, bends = bends, seenFrom = at) }
        return due
    }

    /** Each fix; one that does not count moves nothing (docs/phase-6b.md § 3). */
    @Synchronized
    fun fix(fix: FollowFix): Fixed {
        val before = state.progress
        val metres = line.distance(fix)
        val reach = line.reach(before, fix)
        if (state.ended) return Fixed(emptyList(), before, metres, reach)
        val due = mutableListOf<Due>()
        val leaving = state.leaving.after(fix, metres)
        if (leaving != state.leaving) change { it.copy(leaving = leaving, back = it.back.takeIf { leaving != null }) }
        announcements?.let { due += it.leaving(leaving?.shown == true).at(before?.metres) }
        due += followBack(fix)
        line.follow(before, fix)?.let { due += moveTo(it, fix) }
        return Fixed(due, before, metres, reach)
    }

    /** "Find me on the Route", from [fix]: null when it finds nothing ahead. */
    @Synchronized
    fun findMe(fix: FollowFix?): List<Due>? {
        if (state.ended) return null
        val found = fix?.let { line.findMe(state.progress, it) } ?: return null
        return moveTo(found, fix)
    }

    /** "Back to the Route" from [fix]: where § 4's rule rejoins the line; the leg back is planning until [legBackPlanned]. */
    @Synchronized
    fun legBackFrom(fix: FollowFix): RoutePoint {
        val rejoin = line.rejoin(state.progress, fix)
        change { it.copy(back = LegBack.Planning) }
        return rejoin
    }

    /** The leg back planned, or none found; dropped unless one is still being planned. */
    @Synchronized
    fun legBackPlanned(back: LegBack): Boolean {
        if (state.back != LegBack.Planning) return false
        change { it.copy(back = back) }
        return true
    }

    @Synchronized
    fun mute(muted: Boolean) = change { it.copy(muted = muted) }

    /** Progress along a found leg back, which only its Junctions read. */
    private fun followBack(fix: FollowFix): List<Due> {
        val found = state.back as? LegBack.Found ?: return emptyList()
        val back =
            backLine?.takeIf { it.first === found.planned }?.second
                ?: FollowedLine(found.planned).also { backLine = found.planned to it }
        val progress = back.follow(found.progress, fix)
        if (progress == found.progress) return emptyList()
        val due =
            progress?.let { announcements?.legBack(found.planned, found.junctions, it.metres)?.at(it.metres) }.orEmpty()
        change { it.copy(back = found.copy(progress = progress, seenFrom = found.seenFrom ?: progress?.metres)) }
        return due
    }

    private fun moveTo(
        progress: Progress,
        fix: FollowFix,
    ): List<Due> {
        if (fix.counts && line.ended(progress, fix)) {
            val due = announcements?.arrived()?.at(progress.metres).orEmpty()
            change { it.copy(ended = true) }
            return due
        }
        if (progress == state.progress) return emptyList()
        val due = announcements?.progress(progress.metres)?.at(progress.metres).orEmpty()
        change {
            it.copy(
                progress = progress,
                left = line.left(progress),
                seenFrom =
                    it.seenFrom ?: progress.metres.takeIf { _ -> it.junctions.isNotEmpty() || it.bends.isNotEmpty() },
            )
        }
        return due
    }

    private fun change(how: (FollowingState) -> FollowingState) {
        state = how(state).copy(revision = ++revisions)
    }

    private companion object {
        val sessions = AtomicLong()
    }
}

private fun List<Announcement>.at(metres: Double?): List<Due> = map { Due(it, metres) }

/** Freshness by the arrival's clock, the window by the fix's own `time` (docs/phase-6b.md, Readings). */
fun Location.toFollowFix() =
    FollowFix(
        latitude = latitude,
        longitude = longitude,
        accuracyMetres = if (hasAccuracy()) accuracy.toDouble() else Double.MAX_VALUE,
        ageMillis = (SystemClock.elapsedRealtimeNanos() - elapsedRealtimeNanos) / 1_000_000,
        atMillis = time,
    )

/** [this] without its sharp-bend warnings unless Settings' switch is [on] (docs/phase-7d.md § 6). */
fun List<Due>.withBendWarnings(on: Boolean): List<Due> =
    if (on) this else filterNot { it.announcement is Announcement.SharpBend }
