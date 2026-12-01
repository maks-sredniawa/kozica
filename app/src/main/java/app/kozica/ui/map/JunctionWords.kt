package app.kozica.ui.map

import android.content.res.Resources
import androidx.annotation.StringRes
import app.kozica.R
import app.kozica.data.Mode
import app.kozica.data.routes.Junction
import app.kozica.data.routes.TrailColour
import app.kozica.data.routes.Turn
import java.util.Locale

/**
 * What to do at [junction], shared by the card's sentence and the voice's (docs/phase-7d.md § 2), so the two never
 * drift apart; the voice passes its own [turn], such as "turn left now".
 */
internal fun Resources.junctionAction(
    junction: Junction,
    mode: Mode,
    locale: Locale,
    turn: String = getString(junction.turn.phrase),
): String {
    val onto = junction.onto
    val cycling = mode == Mode.CYCLING
    return when {
        !junction.leaves -> turn
        onto == null || junction.turn == Turn.STRAIGHT ->
            getString(if (cycling) R.string.junction_leaving_bike_route else R.string.junction_leaving_trail, turn)
        onto.colour == TrailColour.OTHER ->
            getString(
                when {
                    !cycling -> R.string.junction_onto_another_trail
                    onto.mtb -> R.string.junction_onto_another_mtb_route
                    else -> R.string.junction_onto_another_bike_route
                },
                turn,
            )
        else ->
            getString(
                when {
                    !cycling -> R.string.junction_onto_trail
                    onto.mtb -> R.string.junction_onto_mtb_route
                    else -> R.string.junction_onto_bike_route
                },
                turn,
                getString(onto.colour.word).lowercase(locale),
            )
    }
}

@get:StringRes
internal val Turn.phrase: Int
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
internal val TrailColour.word: Int
    get() =
        when (this) {
            TrailColour.RED -> R.string.trail_colour_red
            TrailColour.BLUE -> R.string.trail_colour_blue
            TrailColour.GREEN -> R.string.trail_colour_green
            TrailColour.YELLOW -> R.string.trail_colour_yellow
            TrailColour.BLACK -> R.string.trail_colour_black
            TrailColour.OTHER -> R.string.trail_colour_other
        }
