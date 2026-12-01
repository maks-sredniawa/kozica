package app.kozica.record

import app.kozica.data.hikes.TrackPoint
import app.kozica.data.routes.Router

/** docs/phase-7d.md § 5: 7c's verdict 1, a fix every 5 s and 5 m, kept for the Track when Following asks for more. */
internal const val TRACK_EVERY_MILLIS = 5_000L
internal const val TRACK_EVERY_METRES = 5.0

/** Whether [next] goes into the Track after [last], the last fix kept, or the stretch's first when null. */
internal fun keptInTrack(
    last: TrackPoint?,
    next: TrackPoint,
): Boolean =
    last == null ||
        next.timeMillis - last.timeMillis >= TRACK_EVERY_MILLIS &&
        Router.metres(last.latitude, last.longitude, next.latitude, next.longitude) >= TRACK_EVERY_METRES
