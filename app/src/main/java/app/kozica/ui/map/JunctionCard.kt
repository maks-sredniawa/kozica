package app.kozica.ui.map

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
 * even that is too tall.
 */
@Composable
internal fun JunctionCard(
    next: NextJunction,
    mode: Mode,
    mapHeight: Int,
    room: Int,
    modifier: Modifier = Modifier,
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
            if (live) liveRegion = LiveRegionMode.Polite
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
                        TallCard(junction.turn, distance, STAND_IN, probe, mode, Modifier.clearAndSetSemantics {})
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
                    CompactCard(junction, mode, distance, word, described)
                } else {
                    TallCard(junction.turn, distance, junction.onto, word, mode, described)
                }
            }.map { it.measure(bounded) }
        layout(shown.maxOfOrNull { it.width } ?: 0, shown.maxOfOrNull { it.height } ?: 0) {
            shown.forEach { it.place(0, 0) }
        }
    }
}

private enum class Form { PROBE, TALL, COMPACT }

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
) {
    CardSurface(modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
                Modifier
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompactCard(
    junction: Junction,
    mode: Mode,
    distance: String,
    word: String?,
    modifier: Modifier,
) {
    CardSurface(modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.snug),
            modifier =
                Modifier.verticalScroll(rememberScrollState()).padding(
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
}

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
