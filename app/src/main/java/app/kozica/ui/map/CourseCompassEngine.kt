package app.kozica.ui.map

import android.hardware.SensorManager
import org.maplibre.android.location.CompassEngine
import org.maplibre.android.location.CompassListener

/** Hands MapLibre's location dot the Course in place of the magnetometer, so its arrow is the direction of travel (docs/phase-6d.md § 3). */
class CourseCompassEngine : CompassEngine {
    private val listeners = mutableListOf<CompassListener>()
    private var heading: Float? = null

    fun report(bearing: Float) {
        heading = bearing
        listeners.forEach { it.onCompassChanged(bearing) }
    }

    // MapLibre adds its listener when the render mode turns to COMPASS and asks for nothing until the next
    // heading, so the arrow would point north until the Course next changes.
    override fun addCompassListener(listener: CompassListener) {
        listeners += listener
        heading?.let(listener::onCompassChanged)
    }

    override fun removeCompassListener(listener: CompassListener) {
        listeners -= listener
    }

    override fun getLastHeading(): Float = heading ?: 0f

    override fun getLastAccuracySensorStatus(): Int = SensorManager.SENSOR_STATUS_ACCURACY_HIGH
}
