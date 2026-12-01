package app.kozica.voice

import android.content.res.Resources
import androidx.annotation.StringRes
import app.kozica.R
import app.kozica.data.Mode
import app.kozica.data.routes.Announcement
import app.kozica.data.routes.Turn
import app.kozica.data.routes.isLeft
import app.kozica.ui.map.junctionAction
import app.kozica.ui.map.phrase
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
                junctionAction(announcement.junction, Mode.CYCLING, locale),
            )
        is Announcement.Now -> {
            val now =
                junctionAction(
                    announcement.junction,
                    Mode.CYCLING,
                    locale,
                    getString(R.string.voice_now, getString(announcement.junction.turn.phrase)),
                )
            val said = announcement.then?.let { getString(R.string.voice_then, now, getString(it.thenPhrase)) } ?: now
            said.replaceFirstChar { it.titlecase(locale) }
        }
        is Announcement.SharpBend ->
            getQuantityString(
                if (announcement.bend.turn.isLeft) R.plurals.voice_bend_left else R.plurals.voice_bend_right,
                announcement.metres,
                announcement.metres,
            )
        Announcement.LeftRoute -> getString(R.string.voice_left_route)
        Announcement.BackOnRoute -> getString(R.string.voice_back_on_route)
        is Announcement.Reached -> getString(R.string.voice_reached, announcement.name)
        Announcement.Arrived -> getString(R.string.voice_arrived)
    }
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
