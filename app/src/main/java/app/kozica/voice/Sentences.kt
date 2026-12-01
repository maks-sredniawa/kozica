package app.kozica.voice

import android.content.res.Resources
import androidx.annotation.StringRes
import app.kozica.R
import app.kozica.data.routes.Announcement
import app.kozica.data.routes.Junction
import app.kozica.data.routes.TrailColour
import app.kozica.data.routes.Turn
import java.util.Locale

/** [announcement] in words, as docs/phase-7d.md § 4's table says it; the voice is Cycling's, so Bike routes. */
fun Resources.sentenceOf(announcement: Announcement): String {
    val locale = configuration.locales[0] ?: Locale.ROOT
    return when (announcement) {
        is Announcement.Ahead ->
            getQuantityString(
                R.plurals.voice_in_metres,
                announcement.metres,
                announcement.metres,
                action(announcement.junction, getString(announcement.junction.turn.phrase), locale),
            )
        is Announcement.Now -> {
            val now =
                action(
                    announcement.junction,
                    getString(R.string.voice_now, getString(announcement.junction.turn.phrase)),
                    locale,
                )
            val said = announcement.then?.let { getString(R.string.voice_then, now, getString(it.thenPhrase)) } ?: now
            said.replaceFirstChar { it.titlecase(locale) }
        }
        Announcement.LeftRoute -> getString(R.string.voice_left_route)
        Announcement.BackOnRoute -> getString(R.string.voice_back_on_route)
        is Announcement.Reached -> getString(R.string.voice_reached, announcement.name)
        Announcement.Arrived -> getString(R.string.voice_arrived)
    }
}

private fun Resources.action(
    junction: Junction,
    turn: String,
    locale: Locale,
): String {
    val onto = junction.onto
    return when {
        !junction.leaves -> turn
        onto == null || junction.turn == Turn.STRAIGHT -> getString(R.string.junction_leaving_bike_route, turn)
        onto.colour == TrailColour.OTHER ->
            getString(
                if (onto.mtb) R.string.junction_onto_another_mtb_route else R.string.junction_onto_another_bike_route,
                turn,
            )
        else ->
            getString(
                if (onto.mtb) R.string.junction_onto_mtb_route else R.string.junction_onto_bike_route,
                turn,
                getString(onto.colour.word).lowercase(locale),
            )
    }
}

@get:StringRes
private val Turn.phrase: Int
    get() =
        when (this) {
            Turn.STRAIGHT -> R.string.junction_straight
            Turn.SLIGHT_LEFT -> R.string.junction_slight_left
            Turn.SLIGHT_RIGHT -> R.string.junction_slight_right
            Turn.LEFT -> R.string.junction_left
            Turn.RIGHT -> R.string.junction_right
            Turn.SHARP_LEFT -> R.string.junction_sharp_left
            Turn.SHARP_RIGHT -> R.string.junction_sharp_right
        }

@get:StringRes
private val Turn.thenPhrase: Int
    get() =
        when (this) {
            Turn.STRAIGHT -> R.string.voice_then_straight
            Turn.SLIGHT_LEFT -> R.string.voice_then_slight_left
            Turn.SLIGHT_RIGHT -> R.string.voice_then_slight_right
            Turn.LEFT -> R.string.voice_then_left
            Turn.RIGHT -> R.string.voice_then_right
            Turn.SHARP_LEFT -> R.string.voice_then_sharp_left
            Turn.SHARP_RIGHT -> R.string.voice_then_sharp_right
        }

@get:StringRes
private val TrailColour.word: Int
    get() =
        when (this) {
            TrailColour.RED -> R.string.trail_colour_red
            TrailColour.BLUE -> R.string.trail_colour_blue
            TrailColour.GREEN -> R.string.trail_colour_green
            TrailColour.YELLOW -> R.string.trail_colour_yellow
            TrailColour.BLACK -> R.string.trail_colour_black
            TrailColour.OTHER -> R.string.trail_colour_other
        }
