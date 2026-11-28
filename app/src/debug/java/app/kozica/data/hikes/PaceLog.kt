package app.kozica.data.hikes

import android.util.Log
import app.kozica.data.OutingSummary
import java.util.Locale

/**
 * One line per Hike each time the Pace is read again, and one with the Pace, under `KozicaPace`, for
 * phase 6b's R2 (docs/phase-6b.md, Readings). A Hike after the tenth that counts is "not read".
 */
fun logPace(
    hikes: List<Pair<String, PaceSample?>>,
    pace: Pace?,
    readFailed: Set<String>,
) {
    val lines =
        hikes.map { (id, sample) ->
            val why =
                when {
                    sample == null -> "not read"
                    sample.counts -> "counted"
                    !sample.mayCount -> "under 3 km or an hour"
                    sample.ruleSeconds == null && id in readFailed -> "height read failed"
                    sample.ruleSeconds == null -> "no grid heights"
                    else -> "ratio outside 0.5..2"
                }
            String.format(
                Locale.ROOT,
                "hike=%s metres=%.0f moving_s=%s rule_s=%s ratio=%s %s",
                id,
                sample?.metres ?: Double.NaN,
                sample?.movingSeconds ?: "-",
                sample?.ruleSeconds?.let { String.format(Locale.ROOT, "%.0f", it) } ?: "-",
                sample?.ratio?.let { String.format(Locale.ROOT, "%.3f", it) } ?: "-",
                why,
            )
        } +
            (
                pace?.let {
                    String.format(
                        Locale.ROOT,
                        "pace=%.3f hikes=%d floored=%b",
                        it.factor,
                        it.hikes,
                        it.floored,
                    )
                }
                    ?: "pace=- (fewer than $PACE_HIKES_NEEDED counting hikes)"
            )
    // JVM unit tests run the debug source set, where android.util.Log is a stub that throws.
    runCatching { lines.forEach { Log.i("KozicaPace", it) } }
}

/** As [logPace], for docs/phase-7c.md's R5: one line per Ride and one per Pace, under `KozicaRidePace`. */
fun logRidePace(
    rides: List<Pair<OutingSummary, RideSample?>>,
    paces: Map<RidePaceKey, RidePace>,
    readFailed: Set<String>,
) {
    val lines =
        rides.map { (ride, sample) ->
            val why =
                when {
                    sample == null -> "not read"
                    sample.counts -> "counted"
                    !sample.mayCount -> "under 5 km or 20 min"
                    ride.id in readFailed -> "read failed"
                    sample.timing?.ruleSeconds == null -> "no grid heights"
                    else -> "ratio outside 0.4..2.5"
                }
            String.format(
                Locale.ROOT,
                "ride=%s bike=%s metres=%.0f moving_s=%d rule_s=%s kind=%s ratio=%s %s",
                ride.id,
                ride.bikeId ?: "-",
                ride.metres,
                ride.movingSeconds,
                sample?.timing?.ruleSeconds?.let { String.format(Locale.ROOT, "%.0f", it) } ?: "-",
                sample?.timing?.kind ?: "-",
                sample?.ratio?.let { String.format(Locale.ROOT, "%.3f", it) } ?: "-",
                why,
            )
        } +
            paces.map { (key, pace) ->
                String.format(
                    Locale.ROOT,
                    "pace bike=%s kind=%s factor=%.3f rides=%d floored=%b",
                    key.bikeId ?: "-",
                    key.kind,
                    pace.factor,
                    pace.rides,
                    pace.floored,
                )
            }
    runCatching { lines.forEach { Log.i("KozicaRidePace", it) } }
}
