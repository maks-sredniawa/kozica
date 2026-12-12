package app.kozica.ui.map

import android.os.Build
import android.view.accessibility.AccessibilityManager
import android.view.accessibility.AccessibilityManager.FLAG_CONTENT_CONTROLS
import android.view.accessibility.AccessibilityManager.FLAG_CONTENT_TEXT
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import app.kozica.R
import app.kozica.data.Mode
import app.kozica.data.hikes.BikePace
import app.kozica.data.hikes.Pace
import app.kozica.data.hikes.ProfilePoint
import app.kozica.data.hikes.RidePace
import app.kozica.data.hikes.minutes
import app.kozica.data.routes.Approach
import app.kozica.data.routes.FollowingState
import app.kozica.data.routes.LegBack
import app.kozica.data.routes.PlannedRoute
import app.kozica.data.routes.RideGrade
import app.kozica.data.routes.RoutePoint
import app.kozica.data.routes.ridingMinutes
import app.kozica.theme.Spacing
import app.kozica.ui.bikes.BikeChip
import app.kozica.ui.bikes.BikeRow
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sign
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * docs/phase-5.md § 4: the totals and warnings always, the points, the profile and Reverse on a tap. [folded]
 * where the map is too short for the Junction card: one line until tapped open (docs/phase-7d.md § 3).
 */
@Composable
internal fun RouteSheet(
    route: RouteUiState,
    pace: Pace?,
    bikePace: BikePace,
    bikes: List<BikeRow>,
    onPickBike: (bikeId: String?) -> Unit,
    onOpenBikes: () -> Unit,
    onRemove: (Int) -> Unit,
    onMove: (from: Int, to: Int) -> Unit,
    onReverse: () -> Unit,
    onShowSaveDialog: (Boolean) -> Unit,
    onSave: (name: String) -> Unit,
    onFollow: () -> Unit,
    onStopFollowing: () -> Unit,
    onFindMe: () -> Unit,
    onDismissNote: () -> Unit,
    modifier: Modifier = Modifier,
    onExpanded: (Boolean) -> Unit = {},
    fullScreen: Boolean = false,
    onLeaveFullScreen: () -> Unit = {},
    folded: Boolean = false,
    onFollowingHeight: (Int) -> Unit = {},
) {
    val locale = LocalConfiguration.current.locales[0]
    var expanded by rememberSaveable { mutableStateOf(false) }
    val currentOnExpanded by rememberUpdatedState(onExpanded)
    val shownExpanded = expanded && !fullScreen
    DisposableEffect(shownExpanded) {
        currentOnExpanded(shownExpanded)
        onDispose { currentOnExpanded(false) }
    }
    BackHandler(enabled = shownExpanded && route.points.size >= 2) { expanded = false }
    LaunchedEffect(folded) { if (folded) expanded = false }
    if (fullScreen) {
        RouteLine(
            route,
            pace,
            bikePace,
            stringResource(R.string.map_full_screen_leave),
            onLeaveFullScreen,
            locale,
            modifier,
        )
        return
    }
    if (folded && !expanded) {
        RouteLine(
            route,
            pace,
            bikePace,
            stringResource(R.string.route_details_show),
            { expanded = true },
            locale,
            modifier.swipeToToggle { opens -> opens.also { if (it) expanded = true } },
        )
        return
    }
    // Set as the dialog opens, so a draft restored after the Route itself was lost is never shown.
    var draft by rememberSaveable { mutableStateOf("") }
    val saveLabel = stringResource(if (route.changed) R.string.route_save_changes else R.string.route_save)
    val planned = route.planned.takeUnless { route.planning }
    val figures = planned?.let { sheetFigures(it, route.stretches) }
    val open = expanded || route.points.size < 2
    Surface(
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0), bottomEnd = CornerSize(0)),
        tonalElevation = 1.dp,
        modifier =
            modifier
                .fillMaxWidth()
                .onSizeChanged {
                    if (route.following != null && !expanded) onFollowingHeight(it.height)
                }.swipeToToggle { opens ->
                    (route.points.size >= 2 && expanded != opens).also { if (it) expanded = opens }
                },
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.base)
                .padding(bottom = Spacing.base),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable(
                            enabled = route.points.size >= 2,
                            onClickLabel =
                                stringResource(
                                    if (expanded) R.string.route_details_hide else R.string.route_details_show,
                                ),
                            role = Role.Button,
                        ) { expanded = !expanded }
                        .padding(vertical = Spacing.base),
            ) {
                Box(
                    Modifier
                        .size(width = 32.dp, height = 4.dp)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant, CircleShape),
                )
            }
            route.name?.let { Text(it, style = MaterialTheme.typography.titleMedium) }
            if (route.changed) {
                Text(
                    stringResource(R.string.route_unsaved),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            when {
                route.unavailable -> Text(stringResource(R.string.map_planning_missing))
                route.points.size < 2 -> Unit
                planned == null -> PlanningIndicator(Modifier.fillMaxWidth())
                route.following != null -> Following(route, route.following, pace, bikePace, planned, locale)
                else -> {
                    Totals(planned, pace, bikePace.of(planned.kind), locale)
                    if (figures?.paceLine == true) PaceLine(pace, locale)
                    if (figures?.ridePaceLine == true) {
                        RidePaceLine(bikePace, bikePace.of(planned.kind), bikes, onPickBike, onOpenBikes, locale)
                    }
                }
            }
            route.followingNote?.let { note ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(note.text),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onDismissNote) { Text(stringResource(R.string.action_ok)) }
                }
            }
            if (route.following != null) {
                FlowRow(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onFindMe) { Text(stringResource(R.string.following_find_me)) }
                    TextButton(onClick = onStopFollowing) { Text(stringResource(R.string.following_stop)) }
                }
            } else if (route.points.size >= 2) {
                FlowRow(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    if (planned?.complete == true && !route.planning) {
                        TextButton(onClick = onFollow) { Text(stringResource(R.string.following_follow)) }
                    }
                    TextButton(onClick = onReverse) { Text(stringResource(R.string.route_reverse)) }
                    TextButton(onClick = {
                        draft = route.name ?: route.suggestedName
                            ?: listOf(route.points.first(), route.points.last()).joinToString(" – ") { it.name() }
                        onShowSaveDialog(true)
                    }) { Text(saveLabel) }
                }
            }
            if (figures != null) Warnings(figures.warnings, route, locale)
            if (open) {
                route.points.forEachIndexed { i, point ->
                    PointRow(
                        index = i,
                        point = point,
                        count = route.points.size,
                        time =
                            planned
                                ?.secondsToPoint
                                ?.get(i)
                                ?.takeIf { i > 0 }
                                ?.let { shownTime(it, planned.mode, pace, bikePace.of(planned.kind)) },
                        offTrailMetres = planned?.offTrailMetres(i),
                        cycling = planned?.mode == Mode.CYCLING,
                        locale = locale,
                        onRemove = { onRemove(i) },
                        onMove = { to -> onMove(i, to) },
                    )
                }
                if (planned != null && planned.metres > 0) {
                    Profile(planned.profile(), locale, Modifier.padding(top = Spacing.base))
                }
            }
        }
    }
    if (route.naming) {
        RouteNameDialog(
            title = saveLabel,
            name = draft,
            onNameChange = { draft = it },
            confirm = saveLabel,
            onConfirm = onSave,
            onDismiss = { onShowSaveDialog(false) },
        )
    }
}

@Composable
private fun Modifier.swipeToToggle(onSwipe: (opens: Boolean) -> Boolean): Modifier {
    val threshold = with(LocalDensity.current) { SWIPE_TO_TOGGLE_THRESHOLD.toPx() }
    val currentOnSwipe by rememberUpdatedState(onSwipe)
    val leftOver =
        remember(threshold) {
            val swipe = SwipeToggle(threshold)
            object : NestedScrollConnection {
                // Once a swipe has opened or closed the details, the rest of it must not scroll them too.
                var toggled = false

                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset = if (toggled && source == NestedScrollSource.UserInput) available else Offset.Zero

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (source != NestedScrollSource.UserInput) return Offset.Zero
                    swipe.drag(available.y)?.let { if (currentOnSwipe(it)) toggled = true }
                    return Offset.Zero
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    val swallowed = if (toggled) available else Velocity.Zero
                    toggled = false
                    swipe.reset()
                    return swallowed
                }
            }
        }
    val swipe = remember(threshold) { SwipeToggle(threshold) }
    val drag = remember(swipe) { DraggableState { delta -> swipe.drag(delta)?.let { currentOnSwipe(it) } } }
    return nestedScroll(leftOver).draggable(drag, Orientation.Vertical, onDragStarted = { swipe.reset() })
}

/** Up past [threshold] opens, down closes; a drag that turns back starts counting again. */
internal class SwipeToggle(
    private val threshold: Float,
) {
    private var travel = 0f

    fun drag(dy: Float): Boolean? {
        travel = if (sign(travel) == -sign(dy)) dy else travel + dy
        if (abs(travel) < threshold) return null
        val opens = travel < 0
        travel = 0f
        return opens
    }

    fun reset() {
        travel = 0f
    }
}

private val SWIPE_TO_TOGGLE_THRESHOLD = 24.dp

/** docs/phase-6d.md § 5: what the Route sheet's one line says in full screen. */
internal enum class RouteLineShows { BACK, NEXT, TO_END, NOTE, TOTALS, PLANNING, UNAVAILABLE, FIRST_POINT }

internal fun routeLineShows(route: RouteUiState): RouteLineShows {
    val following = route.following
    return when {
        route.unavailable -> RouteLineShows.UNAVAILABLE
        route.points.size < 2 -> RouteLineShows.FIRST_POINT
        route.planned == null || route.planning -> RouteLineShows.PLANNING
        following?.back != null -> RouteLineShows.BACK
        following != null ->
            if (following.left.nextPoint < route.points.lastIndex) RouteLineShows.NEXT else RouteLineShows.TO_END
        route.followingNote != null -> RouteLineShows.NOTE
        else -> RouteLineShows.TOTALS
    }
}

@Composable
private fun RouteLine(
    route: RouteUiState,
    pace: Pace?,
    bikePace: BikePace,
    tapLabel: String,
    onTap: () -> Unit,
    locale: Locale,
    modifier: Modifier = Modifier,
) {
    val planned = route.planned
    val text =
        when (routeLineShows(route)) {
            RouteLineShows.UNAVAILABLE -> stringResource(R.string.map_planning_missing)
            RouteLineShows.FIRST_POINT -> route.points.firstOrNull()?.name()
            RouteLineShows.PLANNING -> null
            RouteLineShows.BACK -> {
                val cycling = planned!!.mode == Mode.CYCLING
                when (val back = route.following!!.back!!) {
                    LegBack.Planning -> null
                    LegBack.NoWay -> stringResource(noWayBack(cycling))
                    is LegBack.Found ->
                        listOfNotNull(
                            legBackText(back, pace, bikePace, locale),
                            offRouteNetworkText(back, cycling, locale),
                        ).joinToString(" · ")
                }
            }
            RouteLineShows.NEXT -> {
                val left = route.following!!.left
                stringResource(
                    R.string.following_next,
                    route.points[left.nextPoint].name(),
                    length(left.toNext.metres, locale),
                    wholeMetres(left.toNext.ascent, locale),
                    shownTime(left.toNext.seconds, planned!!.mode, pace, bikePace.of(planned.kind)).text(locale),
                )
            }
            RouteLineShows.TO_END -> {
                val left = route.following!!.left
                stringResource(
                    R.string.following_to_end,
                    length(left.toEnd.metres, locale),
                    wholeMetres(left.toEnd.ascent, locale),
                    shownTime(left.toEnd.seconds, planned!!.mode, pace, bikePace.of(planned.kind)).text(locale),
                )
            }
            RouteLineShows.NOTE -> stringResource(route.followingNote!!.text)
            RouteLineShows.TOTALS -> {
                val time = shownTime(planned!!.seconds, planned.mode, pace, bikePace.of(planned.kind)).text(locale)
                listOf(
                    length(planned.metres, locale),
                    "↑ ${wholeMetres(planned.ascent, locale)}",
                    "↓ ${wholeMetres(planned.descent, locale)}",
                    time,
                ).joinToString(" · ")
            }
        }
    Surface(
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0), bottomEnd = CornerSize(0)),
        tonalElevation = 1.dp,
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(
                    onClickLabel = tapLabel,
                    role = Role.Button,
                    onClick = onTap,
                ),
    ) {
        Box(Modifier.padding(horizontal = Spacing.base, vertical = Spacing.snug)) {
            if (text == null) {
                PlanningIndicator(Modifier.fillMaxWidth())
            } else {
                Text(text, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@get:StringRes
private val FollowingNote.text: Int
    get() =
        when (this) {
            FollowingNote.ENDED -> R.string.following_ended
            FollowingNote.ROUTE_CHANGED -> R.string.following_route_changed
            FollowingNote.NOT_FOUND -> R.string.following_not_found
        }

/** Asks for a Route's name, for Save and for Rename; a blank name cannot be confirmed. */
@Composable
internal fun RouteNameDialog(
    title: String,
    name: String,
    onNameChange: (String) -> Unit,
    confirm: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.route_name)) },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name.trim()) }, enabled = name.isNotBlank()) { Text(confirm) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/** What the sheet shows beside a Route's distance, ascent, descent and time, which it always shows. */
internal data class SheetFigures(
    val paceLine: Boolean,
    val warnings: List<RouteWarning>,
    val ridePaceLine: Boolean = false,
)

internal sealed interface RouteWarning {
    /** No way between point [from] and the next, over the Trails or, in Cycling, the Bike routes. */
    data class NoWay(
        val from: Int,
        val cycling: Boolean,
    ) : RouteWarning

    data class Demanding(
        val stretch: NamedStretch,
    ) : RouteWarning

    data class Ride(
        val grade: RideGrade,
    ) : RouteWarning
}

/** docs/phase-7b.md § 3: a ride shows the Ride Pace's line, never the walking Pace's (docs/phase-7c.md § 6), and its warning is the MTB scale's. */
internal fun sheetFigures(
    planned: PlannedRoute,
    stretches: List<NamedStretch>,
): SheetFigures {
    val cycling = planned.mode == Mode.CYCLING
    val noWay =
        planned.legs.mapIndexedNotNull { i, leg -> if (leg == null) RouteWarning.NoWay(i, cycling) else null }
    val demanding =
        if (cycling) {
            listOfNotNull(planned.hardestRide?.let(RouteWarning::Ride))
        } else {
            stretches.map(RouteWarning::Demanding)
        }
    return SheetFigures(paceLine = !cycling, warnings = noWay + demanding, ridePaceLine = cycling)
}

/**
 * A time as shown: a walk's at the Pace and rounded up as a signpost's, a ride's at the [ridePace] of the
 * current Bike and the Route's kind, "≈", or "< 5 min" under 5 (docs/phase-7b.md § 3, docs/phase-7c.md § 6).
 */
internal data class ShownTime(
    val minutes: Int,
    val approximate: Boolean,
)

internal fun shownTime(
    seconds: Double,
    mode: Mode,
    pace: Pace?,
    ridePace: RidePace? = null,
): ShownTime =
    if (mode == Mode.CYCLING) {
        ShownTime(ridingMinutes(seconds * (ridePace?.factor ?: 1.0)), approximate = true)
    } else {
        ShownTime(pace.minutes(seconds), approximate = false)
    }

@Composable
internal fun ShownTime.text(locale: Locale): String {
    if (approximate && minutes == 0) return stringResource(R.string.route_time_under, walkingTime(5, locale))
    val time = walkingTime(minutes, locale)
    return if (approximate) stringResource(R.string.route_time_approximate, time) else time
}

@Composable
private fun Totals(
    planned: PlannedRoute,
    pace: Pace?,
    ridePace: RidePace?,
    locale: Locale,
) {
    val time = shownTime(planned.seconds, planned.mode, pace, ridePace)
    val signposts = planned.minutes
    FlowRow(
        horizontalArrangement = FiguresArrangement,
        verticalArrangement = Arrangement.spacedBy(Spacing.tight),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Total(stringResource(R.string.route_length), length(planned.metres, locale))
        Total(stringResource(R.string.route_ascent), wholeMetres(planned.ascent, locale))
        Total(stringResource(R.string.route_descent), wholeMetres(planned.descent, locale))
        if (planned.mode == Mode.CYCLING) {
            Total(stringResource(R.string.route_riding_time), time.text(locale))
        } else {
            Total(
                stringResource(R.string.route_walking_time),
                time.text(locale),
                beside =
                    stringResource(R.string.route_time_signposts, walkingTime(signposts, locale))
                        .takeIf { time.minutes != signposts },
            )
        }
    }
}

@Composable
private fun Total(
    label: String,
    value: String,
    beside: String? = null,
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium)
        beside?.let {
            Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** docs/phase-6b.md § 3: what is left to the next point and to the end, from the user's Progress, timed by [mode]'s rule. */
@Composable
private fun Following(
    route: RouteUiState,
    following: FollowingState,
    pace: Pace?,
    bikePace: BikePace,
    planned: PlannedRoute,
    locale: Locale,
) {
    val mode = planned.mode
    val ridePace = bikePace.of(planned.kind)
    val left = following.left
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.hair)) {
        if (left.nextPoint < route.points.lastIndex) {
            val name = route.points[left.nextPoint].name()
            val metres = length(left.toNext.metres, locale)
            val ascent = wholeMetres(left.toNext.ascent, locale)
            Text(
                stringResource(
                    R.string.following_next,
                    name,
                    metres,
                    ascent,
                    shownTime(left.toNext.seconds, mode, pace, ridePace).text(locale),
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        val metres = length(left.toEnd.metres, locale)
        val ascent = wholeMetres(left.toEnd.ascent, locale)
        Text(
            stringResource(
                R.string.following_to_end,
                metres,
                ascent,
                shownTime(left.toEnd.seconds, mode, pace, ridePace).text(locale),
            ),
            style = MaterialTheme.typography.titleMedium,
        )
        following.back?.let { LegBackLines(it, pace, bikePace, mode == Mode.CYCLING, locale) }
    }
}

/** docs/phase-6b.md § 4: the leg back, its length and time at the Pace, and how far its start is from the network. */
@Composable
private fun LegBackLines(
    back: LegBack,
    pace: Pace?,
    bikePace: BikePace,
    cycling: Boolean,
    locale: Locale,
) {
    when (back) {
        LegBack.Planning -> PlanningIndicator(Modifier.fillMaxWidth().padding(vertical = Spacing.tight))
        LegBack.NoWay ->
            Text(
                stringResource(noWayBack(cycling)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        is LegBack.Found -> {
            Text(
                legBackText(back, pace, bikePace, locale),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            offRouteNetworkText(back, cycling, locale)?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@StringRes
private fun noWayBack(cycling: Boolean): Int =
    if (cycling) R.string.following_back_no_way_bike_routes else R.string.following_back_no_way

@Composable
private fun legBackText(
    back: LegBack.Found,
    pace: Pace?,
    bikePace: BikePace,
    locale: Locale,
): String =
    stringResource(
        R.string.following_back_leg,
        distance(back.planned.metres, locale),
        shownTime(back.planned.seconds, back.planned.mode, pace, bikePace.of(back.planned.kind)).text(locale),
    )

@Composable
private fun offRouteNetworkText(
    back: LegBack.Found,
    cycling: Boolean,
    locale: Locale,
): String? =
    back.planned.offTrailMetres(0)?.takeIf { it > OFF_TRAIL_SHOWN_METRES }?.let {
        stringResource(
            if (cycling) R.string.following_back_off_bike_route else R.string.following_back_off_trail,
            distance(it, locale),
        )
    }

@Composable
internal fun PlanningIndicator(modifier: Modifier = Modifier) {
    val planning = stringResource(R.string.route_planning)
    LinearProgressIndicator(modifier.semantics { stateDescription = planning })
}

/** docs/phase-6b.md § 2: where the times come from, the user's own or the signposts'. */
@Composable
private fun PaceLine(
    pace: Pace?,
    locale: Locale,
) {
    val text =
        when {
            pace == null -> stringResource(R.string.pace_none)
            pace.floored -> pluralStringResource(R.plurals.pace_floored, pace.hikes, factor(pace, locale), pace.hikes)
            else -> pluralStringResource(R.plurals.pace_yours, pace.hikes, factor(pace, locale), pace.hikes)
        }
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = Spacing.hair),
    )
}

private fun factor(
    pace: Pace,
    locale: Locale,
): String = factor(pace.factor, locale)

private fun factor(
    factor: Double,
    locale: Locale,
): String = String.format(locale, "%.2f", factor)

/** docs/phase-7c.md § 6: where a ride's times come from, the current Bike's Rides or the riding rule, with the Bike chip once a Bike exists. */
@Composable
private fun RidePaceLine(
    bikePace: BikePace,
    ridePace: RidePace?,
    bikes: List<BikeRow>,
    onPickBike: (bikeId: String?) -> Unit,
    onOpenBikes: () -> Unit,
    locale: Locale,
) {
    val bike = bikePace.bikeName
    val text =
        when {
            ridePace == null -> stringResource(R.string.ride_pace_none)
            bike == null && ridePace.floored ->
                pluralStringResource(
                    R.plurals.ride_pace_floored,
                    ridePace.rides,
                    factor(ridePace.factor, locale),
                    ridePace.rides,
                )
            bike == null ->
                pluralStringResource(
                    R.plurals.ride_pace_yours,
                    ridePace.rides,
                    factor(ridePace.factor, locale),
                    ridePace.rides,
                )
            ridePace.floored ->
                pluralStringResource(
                    R.plurals.ride_pace_floored_bike,
                    ridePace.rides,
                    bike,
                    factor(ridePace.factor, locale),
                    ridePace.rides,
                )
            else ->
                pluralStringResource(
                    R.plurals.ride_pace_yours_bike,
                    ridePace.rides,
                    bike,
                    factor(ridePace.factor, locale),
                    ridePace.rides,
                )
        }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.tight),
        modifier = Modifier.fillMaxWidth().padding(top = Spacing.hair),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (bikes.isNotEmpty()) {
            BikeChip(
                bikes = bikes,
                bikeId = bikePace.bikeId,
                onPick = onPickBike,
                onOpenBikes = onOpenBikes,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

@Composable
private fun Warnings(
    warnings: List<RouteWarning>,
    route: RouteUiState,
    locale: Locale,
) {
    val lines =
        warnings.map { warning ->
            when (warning) {
                is RouteWarning.NoWay ->
                    stringResource(
                        if (warning.cycling) R.string.route_no_way_bike_routes else R.string.route_no_way,
                        route.points[warning.from].name(),
                        route.points[warning.from + 1].name(),
                    )
                is RouteWarning.Demanding -> {
                    val named = warning.stretch
                    val name =
                        listOfNotNull(named.from, named.to).distinct().joinToString(" – ").ifEmpty {
                            "${length(named.stretch.fromMetres, locale)} – ${length(named.stretch.toMetres, locale)}"
                        }
                    stringResource(R.string.route_demanding, name)
                }
                is RouteWarning.Ride -> {
                    val grade =
                        stringResource(
                            if (warning.grade.uphill) R.string.mtb_grade_uphill else R.string.mtb_grade,
                            warning.grade.scale,
                        )
                    stringResource(R.string.route_demanding_ride, grade)
                }
            }
        }
    for (line in lines) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = Spacing.tight)) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Text(line, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = Spacing.tight))
        }
    }
}

@Composable
private fun PointRow(
    index: Int,
    point: RoutePoint,
    count: Int,
    time: ShownTime?,
    offTrailMetres: Double?,
    cycling: Boolean,
    locale: Locale,
    onRemove: () -> Unit,
    onMove: (Int) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = Spacing.tight)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(28.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
        ) {
            Text(
                "${index + 1}",
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.labelLarge,
            )
        }
        Column(Modifier.weight(1f).padding(horizontal = Spacing.tight)) {
            val name = point.name()
            when (index) {
                0 -> PointRole(stringResource(R.string.route_start))
                count - 1 -> PointRole(stringResource(R.string.route_end))
            }
            Text(
                if (index == 0 || index == count - 1) name else stringResource(R.string.route_via, name),
                style = MaterialTheme.typography.bodyLarge,
            )
            if (time != null) Text(time.text(locale), style = MaterialTheme.typography.bodyMedium)
            if (offTrailMetres != null && offTrailMetres > OFF_TRAIL_SHOWN_METRES) {
                Text(
                    stringResource(
                        if (cycling) R.string.route_off_bike_route else R.string.route_off_trail,
                        distance(offTrailMetres, locale),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        IconButton(onClick = { onMove(index - 1) }, enabled = index > 0) {
            Icon(Icons.Filled.KeyboardArrowUp, contentDescription = stringResource(R.string.route_move_up))
        }
        IconButton(onClick = { onMove(index + 1) }, enabled = index < count - 1) {
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = stringResource(R.string.route_move_down))
        }
        IconButton(onClick = onRemove) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.route_remove))
        }
    }
}

@Composable
private fun PointRole(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** A point's place name, or its position where no place is near it. */
private fun RoutePoint.name(): String = label ?: String.format(Locale.ROOT, "%.4f, %.4f", latitude, longitude)

private fun PlannedRoute.profile(): List<ProfilePoint> =
    line.mapIndexed { i, sample ->
        ProfilePoint(
            sample.metres,
            sample.heightMetres,
            i > 0 && sample.approach == Approach.NO_WAY,
        )
    }

/** How far point [i] is from where the Route joins the Trails, by the leg leaving it or else the one reaching it. */
private fun PlannedRoute.offTrailMetres(i: Int): Double? =
    legs.getOrNull(i)?.start?.metresAway ?: legs.getOrNull(i - 1)?.end?.metresAway

private const val OFF_TRAIL_SHOWN_METRES = 50.0

/** Where the sheet was, while a Route Back closed can still be put back. */
@Composable
internal fun ClosedRouteBar(
    onUndo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0), bottomEnd = CornerSize(0)),
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = Spacing.base, end = Spacing.tight),
        ) {
            Text(
                stringResource(R.string.route_closed),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onUndo) { Text(stringResource(R.string.action_undo)) }
        }
    }
}

/** 5 seconds, or longer when the system's "Time to take action" setting asks for it. */
@Composable
internal fun undoTime(): Duration {
    val accessibility = LocalContext.current.getSystemService(AccessibilityManager::class.java)
    val millis =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            accessibility.getRecommendedTimeoutMillis(UNDO_MILLIS, FLAG_CONTENT_TEXT or FLAG_CONTENT_CONTROLS)
        } else {
            UNDO_MILLIS
        }
    return millis.milliseconds
}

private const val UNDO_MILLIS = 5_000
