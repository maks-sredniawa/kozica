package app.kozica.ui.map

import app.kozica.data.MapOrientation
import app.kozica.data.routes.Router

/** docs/phase-6d.md § 1's three states. */
enum class CameraMode {
    FREE,
    CENTRED,
    COURSE_UP,
}

/** The touch that made the camera Free: when it last came, and where the user was at the first. */
data class Pan(
    val atMillis: Long,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

/** The camera's state on Home, [pan] set while a touch has made it Free (docs/phase-6d.md § 1). */
data class FollowCamera(
    val mode: CameraMode = CameraMode.FREE,
    val pan: Pan? = null,
) {
    fun turnedOn(to: CameraMode): FollowCamera = FollowCamera(to)

    /** A pan or a rotate at [nowMillis]; a second one keeps the first one's place. */
    fun panned(
        nowMillis: Long,
        latitude: Double?,
        longitude: Double?,
    ): FollowCamera =
        FollowCamera(
            CameraMode.FREE,
            pan?.copy(atMillis = nowMillis) ?: Pan(nowMillis, latitude, longitude),
        )

    /** Where the user is, as the place of a pan that came before any fix. */
    fun placed(
        latitude: Double,
        longitude: Double,
    ): FollowCamera {
        val unplaced = pan?.takeIf { it.latitude == null } ?: return this
        return copy(pan = unplaced.copy(latitude = latitude, longitude = longitude))
    }

    /**
     * Whether the camera comes back by itself: only while it keeps up ([keepingUp], Recording not paused or
     * Following) and nothing [held] it, [COME_BACK_MILLIS] after the last touch and once the user is
     * [COME_BACK_METRES] from where they were at the pan.
     */
    fun comesBack(
        nowMillis: Long,
        latitude: Double,
        longitude: Double,
        keepingUp: Boolean,
        held: Boolean,
    ): Boolean {
        if (mode != CameraMode.FREE || !keepingUp || held) return false
        val pan = pan ?: return false
        val fromLatitude = pan.latitude ?: return false
        val fromLongitude = pan.longitude ?: return false
        return nowMillis - pan.atMillis >= COME_BACK_MILLIS &&
            Router.metres(fromLatitude, fromLongitude, latitude, longitude) >= COME_BACK_METRES
    }
}

/** The position button's cycle; approximate location only never turns the map. */
fun CameraMode.next(
    chosen: MapOrientation,
    approximateOnly: Boolean,
): CameraMode =
    when {
        approximateOnly -> CameraMode.CENTRED
        this == CameraMode.FREE -> chosen.mode
        this == CameraMode.CENTRED -> CameraMode.COURSE_UP
        else -> CameraMode.CENTRED
    }

/** The state the camera turns on to by itself: the last one chosen, north up with approximate location only. */
fun MapOrientation.turnOnTo(approximateOnly: Boolean): CameraMode = if (approximateOnly) CameraMode.CENTRED else mode

val MapOrientation.mode: CameraMode
    get() = if (this == MapOrientation.COURSE_UP) CameraMode.COURSE_UP else CameraMode.CENTRED

val CameraMode.orientation: MapOrientation?
    get() =
        when (this) {
            CameraMode.FREE -> null
            CameraMode.CENTRED -> MapOrientation.NORTH_UP
            CameraMode.COURSE_UP -> MapOrientation.COURSE_UP
        }

const val COME_BACK_MILLIS = 15_000L
const val COME_BACK_METRES = 25.0
