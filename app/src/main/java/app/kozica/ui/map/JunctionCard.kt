package app.kozica.ui.map

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kozica.R
import app.kozica.data.Mode
import app.kozica.data.routes.Junction
import app.kozica.data.routes.Marking
import app.kozica.data.routes.TrailColour
import app.kozica.data.routes.Turn
import app.kozica.theme.Spacing
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

/**
 * docs/phase-7d.md § 2: the next Junction's arrow, distance and, where the Route leaves onto another Bike route
 * or Trail, its plate or stripe and colour word. Compact by [isCompact]; bounded by [heightBound] to [room] pixels,
 * the space above the Record button's row and the full-screen button, the compact card scrolling within it where
 * even that is too tall. [voice] is the mute segment, in Cycling only; [spoken] whether the voice says the
 * sentence, when the card is no live region (§ 2).
 */
@Composable
internal fun JunctionCard(
    next: NextJunction,
    mode: Mode,
    mapHeight: Int,
    room: Int,
    modifier: Modifier = Modifier,
    voice: CardVoice? = null,
    spoken: Boolean = false,
) {
    val locale = LocalConfiguration.current.locales[0]
    val junction = next.junction
    val distance = distance((next.metres / CARD_ROUNDING_METRES).roundToInt() * CARD_ROUNDING_METRES, locale)
    val sentence = junctionSentence(junction, mode, distance, locale)
    val word = junction.onto?.let { markingWord(it, mode) }

    // A live region announces every change to its node, so it is one only for a moment after the Junction
    // changes, saying what it said then; the countdown is never announced, and TalkBack's own read stays current.
    var settled by remember { mutableStateOf<Junction?>(null) }
    val live = junction != settled
    val announced = remember(junction) { sentence }
    LaunchedEffect(junction) {
        delay(LIVE_MILLIS)
        settled = junction
    }
    val described =
        Modifier.clearAndSetSemantics {
            contentDescription = if (live) announced else sentence
            if (live && !spoken) liveRegion = LiveRegionMode.Polite
        }
    val forced = LocalDensity.current.fontScale >= COMPACT_FONT_SCALE
    val everyWord = EVERY_MARKING.map { markingWord(it, mode) }.distinct()

    SubcomposeLayout(modifier) { constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val tall =
            if (forced || mapHeight <= 0) {
                0
            } else {
                // Measured with the word that wraps tallest, so the form does not change with the next Junction.
                subcompose(Form.PROBE) {
                    for (probe in everyWord) {
                        TallCard(
                            junction.turn,
                            distance,
                            STAND_IN,
                            probe,
                            mode,
                            Modifier.clearAndSetSemantics {},
                            Modifier,
                            voice,
                        )
                    }
                }.maxOfOrNull { it.measure(loose.copy(maxHeight = Constraints.Infinity)).height } ?: 0
            }
        val compact = isCompact(tall, mapHeight, room, forced)
        val bounded =
            if (mapHeight > 0) {
                loose.copy(maxHeight = heightBound(room, COMPACT_ROW.roundToPx(), loose.maxHeight))
            } else {
                loose
            }
        val shown =
            subcompose(if (compact) Form.COMPACT else Form.TALL) {
                if (compact) {
                    CompactCard(junction, mode, distance, word, described, voice)
                } else {
                    TallCard(junction.turn, distance, junction.onto, word, mode, Modifier, described, voice)
                }
            }.map { it.measure(bounded) }
        layout(shown.maxOfOrNull { it.width } ?: 0, shown.maxOfOrNull { it.height } ?: 0) {
            shown.forEach { it.place(0, 0) }
        }
    }
}

private enum class Form { PROBE, TALL, COMPACT }

/** The mute segment's state and its toggle (docs/phase-7d.md § 2). */
internal data class CardVoice(
    val muted: Boolean,
    val onMuted: (Boolean) -> Unit,
)

/**
 * docs/phase-7d.md § 2's rule: compact from [COMPACT_FONT_SCALE], or where the [tall] card would take over
 * [COMPACT_SHARE] of [mapHeight] or more than the [room] above the bottom controls. Before the map is first
 * measured its height is 0, and the card would start compact for one frame.
 */
internal fun isCompact(
    tall: Int,
    mapHeight: Int,
    room: Int,
    forced: Boolean,
): Boolean = forced || mapHeight > 0 && (tall > mapHeight * COMPACT_SHARE || tall > room)

/** Never under [least], one compact row, so where [room] is less the card scrolls rather than vanishes. */
internal fun heightBound(
    room: Int,
    least: Int,
    most: Int,
): Int = room.coerceAtLeast(least).coerceAtMost(most)

/**
 * The pixels between [mapTop] and the highest of [controlTops] that has been placed, less [gap]; no bound while
 * none has, as each starts at 0.
 */
internal fun roomAbove(
    mapTop: Int,
    gap: Int,
    vararg controlTops: Int,
): Int {
    val placed = controlTops.filter { it > mapTop }
    return placed.minOrNull()?.let { it - mapTop - gap } ?: Int.MAX_VALUE
}

private val EVERY_MARKING = TrailColour.entries.flatMap { listOf(Marking(it), Marking(it, mtb = true)) }

/** Every plate and stripe is as tall as this one. */
private val STAND_IN = Marking(TrailColour.OTHER)

@Composable
private fun TallCard(
    turn: Turn,
    distance: String,
    onto: Marking?,
    word: String?,
    mode: Mode,
    modifier: Modifier,
    described: Modifier,
    voice: CardVoice?,
) {
    CardSurface(modifier) {
        Column(Modifier.width(IntrinsicSize.Max)) {
            TallSign(turn, distance, onto, word, mode, described)
            if (voice != null) {
                HorizontalDivider()
                MuteSegment(voice, Modifier.fillMaxWidth().heightIn(min = MUTE_LEAST))
            }
        }
    }
}

@Composable
private fun TallSign(
    turn: Turn,
    distance: String,
    onto: Marking?,
    word: String?,
    mode: Mode,
    described: Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            described
                .fillMaxWidth()
                .widthIn(
                    min = TALL_LEAST_WIDTH,
                ).padding(horizontal = Spacing.base, vertical = Spacing.snug),
    ) {
        TurnArrow(turn, TALL_ARROW)
        DistanceText(distance)
        if (onto != null && word != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.hair),
                modifier = Modifier.padding(top = Spacing.hair),
            ) {
                MarkingSymbol(onto, mode)
                Text(word, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompactCard(
    junction: Junction,
    mode: Mode,
    distance: String,
    word: String?,
    described: Modifier,
    voice: CardVoice?,
) {
    CardSurface(Modifier) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            // Weighted so the end cap keeps its width however wide the sign would grow.
            CompactSign(junction, mode, distance, word, Modifier.weight(1f, fill = false).then(described))
            if (voice != null) {
                VerticalDivider()
                MuteSegment(voice, Modifier.width(MUTE_CAP).fillMaxHeight(), labelled = false)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompactSign(
    junction: Junction,
    mode: Mode,
    distance: String,
    word: String?,
    described: Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.snug),
        modifier =
            described.verticalScroll(rememberScrollState()).padding(
                start = Spacing.snug,
                end = Spacing.base,
                top = Spacing.tight,
                bottom = Spacing.tight,
            ),
    ) {
        TurnArrow(junction.turn, COMPACT_ARROW)
        Column {
            DistanceText(distance)
            val onto = junction.onto
            if (onto != null && word != null) {
                // A long word or a large font wraps below the plate, never clipped.
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.tight),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    MarkingSymbol(onto, mode)
                    Text(word, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

/**
 * docs/phase-7d.md § 2: a toggle of its own beside the sentence, never merged into it, shown by its icon and
 * label rather than by colour; the compact card's end cap shows the icon alone.
 */
@Composable
private fun MuteSegment(
    voice: CardVoice,
    modifier: Modifier,
    labelled: Boolean = true,
) {
    val description =
        stringResource(if (voice.muted) R.string.junction_unmute_voice else R.string.junction_mute_voice)
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.tight, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier
                .toggleable(value = voice.muted, onValueChange = voice.onMuted)
                .semantics { contentDescription = description }
                .padding(horizontal = Spacing.snug),
    ) {
        SpeakerIcon(voice.muted)
        if (labelled) {
            Text(
                stringResource(if (voice.muted) R.string.junction_unmute else R.string.junction_mute),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
    }
}

/** Material's volume_up and volume_off, on their 24-unit square. */
@Composable
private fun SpeakerIcon(muted: Boolean) {
    val colour = MaterialTheme.colorScheme.onSurfaceVariant
    val path = remember(muted) { PathParser().parsePathString(if (muted) SPEAKER_OFF else SPEAKER).toPath() }
    Canvas(Modifier.size(SPEAKER_SIZE)) {
        val unit = size.width / SPEAKER_UNITS
        withTransform({ scale(unit, unit, Offset.Zero) }) { drawPath(path, colour) }
    }
}

private const val SPEAKER =
    "M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06" +
        "c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z"
private const val SPEAKER_OFF =
    "M16.5 12c0-1.77-1.02-3.29-2.5-4.03v2.21l2.45 2.45c.03-.2.05-.41.05-.63zm2.5 0c0 .94-.2 1.82-.54 2.64" +
        "l1.51 1.51C20.63 14.91 21 13.5 21 12c0-4.28-2.99-7.86-7-8.77v2.06c2.89.86 5 3.54 5 6.71zM4.27 3L3 4.27" +
        " 7.73 9H3v6h4l5 5v-6.73l4.25 4.25c-.67.52-1.42.93-2.25 1.18v2.06c1.38-.31 2.63-.95 3.69-1.81L19.73 21" +
        " 21 19.73l-9-9L4.27 3zM12 4L9.91 6.09 12 8.18V4z"
private const val SPEAKER_UNITS = 24f
private val SPEAKER_SIZE = 24.dp

@Composable
private fun CardSurface(
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 3.dp,
        modifier = modifier,
        content = content,
    )
}

@Composable
private fun DistanceText(distance: String) {
    Text(distance, style = MaterialTheme.typography.headlineMedium, maxLines = 1, softWrap = false)
}

@Composable
private fun MarkingSymbol(
    onto: Marking,
    mode: Mode,
) {
    if (mode == Mode.CYCLING) BikeRoutePlate(onto.colour, onto.mtb) else TrailMark(onto.colour, symbol = null)
}

/** The turn as the mock-up draws it, on a 48-unit square, a right turn being the left one mirrored. */
@Composable
private fun TurnArrow(
    turn: Turn,
    size: Dp,
) {
    val colour = MaterialTheme.colorScheme.primary
    val paths = remember(turn) { ARROWS.getValue(turn.leftHanded).map { PathParser().parsePathString(it).toPath() } }
    val mirrored = turn in RIGHT_TURNS
    Canvas(Modifier.size(size)) {
        val unit = this.size.width / ARROW_UNITS
        withTransform({
            if (mirrored) translate(left = this@Canvas.size.width)
            scale(if (mirrored) -unit else unit, unit, Offset.Zero)
        }) {
            val stroke = Stroke(width = ARROW_STROKE, cap = StrokeCap.Round, join = StrokeJoin.Round)
            for (path in paths) drawPath(path, colour, style = stroke)
        }
    }
}

private val RIGHT_TURNS = setOf(Turn.SLIGHT_RIGHT, Turn.RIGHT, Turn.SHARP_RIGHT)

private val Turn.leftHanded: Turn
    get() =
        when (this) {
            Turn.SLIGHT_RIGHT -> Turn.SLIGHT_LEFT
            Turn.RIGHT -> Turn.LEFT
            Turn.SHARP_RIGHT -> Turn.SHARP_LEFT
            else -> this
        }

/** `captures/phase-7d/option-3b.html`'s arrows, stroke and head, for the straight and the three left turns. */
private val ARROWS =
    mapOf(
        Turn.STRAIGHT to listOf("M30 42V9", "M20 18L30 8l10 10"),
        Turn.SLIGHT_LEFT to listOf("M29 42V28L15 13", "M14 26V12h14"),
        Turn.LEFT to listOf("M31 42V23a5 5 0 0 0-5-5H11", "M19 9l-9 9 9 9"),
        Turn.SHARP_LEFT to listOf("M36 43V22q0-9-6.5-2.5L16 33", "M15 23v11h11"),
    )

@Composable
private fun junctionSentence(
    junction: Junction,
    mode: Mode,
    distance: String,
    locale: Locale,
): String {
    val turn = stringResource(junction.turn.phrase)
    val onto = junction.onto
    val cycling = mode == Mode.CYCLING
    val action =
        when {
            !junction.leaves -> turn
            onto == null || junction.turn == Turn.STRAIGHT ->
                stringResource(
                    if (cycling) R.string.junction_leaving_bike_route else R.string.junction_leaving_trail,
                    turn,
                )
            onto.colour == TrailColour.OTHER ->
                stringResource(
                    when {
                        !cycling -> R.string.junction_onto_another_trail
                        onto.mtb -> R.string.junction_onto_another_mtb_route
                        else -> R.string.junction_onto_another_bike_route
                    },
                    turn,
                )
            else ->
                stringResource(
                    when {
                        !cycling -> R.string.junction_onto_trail
                        onto.mtb -> R.string.junction_onto_mtb_route
                        else -> R.string.junction_onto_bike_route
                    },
                    turn,
                    trailColourWords().getValue(onto.colour).lowercase(locale),
                )
        }
    return stringResource(R.string.junction_in, distance, action)
}

@Composable
private fun markingWord(
    onto: Marking,
    mode: Mode,
): String =
    when {
        onto.colour != TrailColour.OTHER -> trailColourWords().getValue(onto.colour)
        mode != Mode.CYCLING -> stringResource(R.string.junction_another_trail)
        onto.mtb -> stringResource(R.string.junction_another_mtb_route)
        else -> stringResource(R.string.junction_another_bike_route)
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

/** docs/phase-7d.md § 2's rule and its exception. */
private const val COMPACT_SHARE = 0.6f
private const val COMPACT_FONT_SCALE = 2f

/** The voice's rounding (docs/phase-7d.md § 4), so the card and the voice say the same distance. */
private const val CARD_ROUNDING_METRES = 10.0
private const val LIVE_MILLIS = 3_000L
private const val ARROW_UNITS = 48f
private const val ARROW_STROKE = 5.5f
private val TALL_ARROW = 64.dp
private val COMPACT_ARROW = 48.dp
private val COMPACT_ROW = COMPACT_ARROW + Spacing.tight * 2
private val TALL_LEAST_WIDTH = 112.dp

/** docs/phase-7d.md § 2: the segment at least 48 dp tall, the compact card's cap 56 dp wide. */
private val MUTE_LEAST = 48.dp
private val MUTE_CAP = 56.dp
