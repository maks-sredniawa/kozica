package app.kozica.data.hikes

import app.kozica.data.OutingSummary

/** The release half of phase 6b's and 7c's Pace logs: nothing. */
@Suppress("UNUSED_PARAMETER")
fun logPace(
    hikes: List<Pair<String, PaceSample?>>,
    pace: Pace?,
    readFailed: Set<String>,
) = Unit

@Suppress("UNUSED_PARAMETER")
fun logRidePace(
    rides: List<Pair<OutingSummary, RideSample?>>,
    paces: Map<RidePaceKey, RidePace>,
    readFailed: Set<String>,
) = Unit
