package app.kozica.ui.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PointF
import android.graphics.RectF
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import android.text.format.Formatter
import android.view.View
import android.view.accessibility.AccessibilityManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kozica.R
import app.kozica.data.MapCamera
import app.kozica.data.MapLayer
import app.kozica.data.MapOrientation
import app.kozica.data.Mode
import app.kozica.data.routes.LegBack
import app.kozica.data.routes.Place
import app.kozica.data.routes.PlaceKind
import app.kozica.data.routes.toFollowFix
import app.kozica.theme.LocalDarkTheme
import app.kozica.theme.Spacing
import app.kozica.ui.appViewModelExtras
import app.kozica.ui.common.WarningBanner
import app.kozica.ui.common.icon
import app.kozica.ui.common.osmDateLine
import app.kozica.ui.common.shareGpx
import app.kozica.ui.common.startActivitySafely
import app.kozica.ui.outings.OutingSheet
import app.kozica.ui.outings.PhotoViewer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.withTimeoutOrNull
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdate
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.gestures.MoveGestureDetector
import org.maplibre.android.gestures.RotateGestureDetector
import org.maplibre.android.location.LocationComponent
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.LocationComponentOptions
import org.maplibre.android.location.modes.RenderMode
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.Layer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Point
import java.time.Instant
import kotlin.math.abs
import kotlin.math.min
import kotlin.time.Duration.Companion.seconds

/**
 * Home: the map, drawn by MapLibre from the Regions on the phone (docs/phase-2.md § 2). [sidePane] moves
 * everything but the map's own controls into a pane beside it (docs/phase-6d.md § 6).
 */
@Composable
fun MapScreen(
    onRecord: (Mode) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSafety: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenBikes: () -> Unit = {},
    fullScreen: Boolean = false,
    onFullScreen: (Boolean) -> Unit = {},
    sidePane: Boolean = false,
    recordingBar: @Composable () -> Unit = {},
    viewModel: MapViewModel = viewModel(factory = MapViewModel.Factory, extras = appViewModelExtras()),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val gpx by viewModel.gpx.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    val colors = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
    LaunchedEffect(dark) { viewModel.darkTheme(dark) }
    LaunchedEffect(gpx.file) {
        gpx.file?.let { file ->
            context.shareGpx(file)
            viewModel.gpxShared()
        }
    }
    // Saved state rather than the ViewModel's, so the camera also survives process death.
    var shown by rememberSaveable(stateSaver = CameraSaver) { mutableStateOf<MapCamera?>(null) }
    val mapView = rememberMapView(onStop = viewModel::storeCamera)
    val confirmation = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { }
    val map by produceState<MapLibreMap?>(null, mapView) {
        mapView.getMapAsync { map ->
            map.uiSettings.isAttributionEnabled = false
            map.uiSettings.isLogoEnabled = false
            map.uiSettings.isCompassEnabled = false
            value = map
        }
    }

    // "Denied" and "not asked" read the same until a denial comes back (docs/phase-2.md § 4).
    var denied by rememberSaveable { mutableStateOf(false) }
    var preciseRefused by rememberSaveable { mutableStateOf(false) }
    var askingForPrecise by remember { mutableStateOf(false) }
    var camera by rememberSaveable(stateSaver = FollowCameraSaver) { mutableStateOf(FollowCamera()) }
    // Read only by the camera's effect, so the effect takes each ask once whatever reruns it.
    var snapsAsked by remember { mutableIntStateOf(0) }
    var snapsTaken by remember { mutableIntStateOf(0) }
    var snapJumps by remember { mutableStateOf(false) }
    var snapForced by remember { mutableStateOf(false) }
    var aimedBearing by remember { mutableStateOf<Double?>(null) }

    fun turnOn(
        to: CameraMode,
        forced: Boolean = false,
        jump: Boolean = false,
    ) {
        camera = camera.turnedOn(to)
        aimedBearing = null
        snapForced = forced
        snapJumps = jump
        snapsAsked++
    }
    var followWanted by rememberSaveable { mutableStateOf(false) }
    var needsPrecise by rememberSaveable { mutableStateOf(false) }
    var positionOutside by remember { mutableStateOf(false) }
    var routeSheetExpanded by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        viewModel.locationRead(context.readLocation())
        onPauseOrDispose {}
    }
    // The quick-settings tile flips the switch without pausing the activity.
    LifecycleStartEffect(Unit) {
        val receiver =
            object : BroadcastReceiver() {
                override fun onReceive(
                    context: Context,
                    intent: Intent,
                ) = viewModel.locationRead(context.readLocation())
            }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(LocationManager.MODE_CHANGED_ACTION),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onStopOrDispose { context.unregisterReceiver(receiver) }
    }
    val ask =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            val read = context.readLocation()
            viewModel.locationRead(read)
            if (read.grant == LocationGrant.NONE) denied = true
            if (askingForPrecise && read.grant == LocationGrant.APPROXIMATE) preciseRefused = true
            if (followWanted && read.grant != LocationGrant.PRECISE) {
                followWanted = false
                needsPrecise = true
            }
            askingForPrecise = false
        }
    val showPosition: () -> Unit = {
        val read = state.location
        when {
            read == null -> Unit
            read.grant == LocationGrant.NONE ->
                if (!denied || activity.mayAskAgain()) {
                    turnOn(state.orientation.turnOnTo(approximateOnly = false), forced = true)
                    ask.launch(LOCATION_PERMISSIONS)
                } else {
                    context.startActivitySafely(context.appSettings())
                }
            !read.on -> context.startActivitySafely(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            else -> {
                val approximate = read.grant == LocationGrant.APPROXIMATE
                val next = camera.mode.next(state.orientation, approximate)
                if (camera.mode != CameraMode.FREE && !approximate) next.orientation?.let(viewModel::setOrientation)
                turnOn(next, forced = true)
            }
        }
    }
    // docs/phase-6b.md § 3's table: the Record asks, and following starts once precise location is granted.
    val follow: () -> Unit = {
        val read = state.location
        when {
            read == null -> Unit
            read.grant == LocationGrant.PRECISE -> viewModel.follow()
            read.grant == LocationGrant.NONE && (!denied || activity.mayAskAgain()) -> {
                followWanted = true
                ask.launch(LOCATION_PERMISSIONS)
            }
            read.grant == LocationGrant.APPROXIMATE && !preciseRefused -> {
                followWanted = true
                askingForPrecise = true
                ask.launch(LOCATION_PERMISSIONS)
            }
            else -> needsPrecise = true
        }
    }
    val approximateOnly = state.location?.grant == LocationGrant.APPROXIMATE
    val age = rememberPositionAge(state.fix, approximateOnly)
    var dotActivated by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf<Style?>(null) }
    var regions by remember { mutableStateOf<CameraBounds?>(null) }
    // A fit before the first camera is placed would be undone by placing it.
    var placed by remember { mutableStateOf(false) }
    // The zoom that shows every Region depends on the view's size, so it is taken again on a resize.
    var mapSize by remember { mutableStateOf(0 to 0) }
    DisposableEffect(mapView) {
        val listener =
            View.OnLayoutChangeListener { view, _, _, _, _, _, _, _, _ -> mapSize = view.width to view.height }
        mapView.addOnLayoutChangeListener(listener)
        onDispose { mapView.removeOnLayoutChangeListener(listener) }
    }
    LaunchedEffect(map, regions) {
        val map = map ?: return@LaunchedEffect
        map.setLatLngBoundsForCameraTarget(regions?.latLngBounds() ?: return@LaunchedEffect)
    }
    // Setting the bounds jumps the camera, ending a Route's fit, so only the minimum zoom follows the sheet's resizes.
    LaunchedEffect(map, regions, mapSize) {
        val map = map ?: return@LaunchedEffect
        map.zoomOutNoFurtherThan(regions ?: return@LaunchedEffect)
    }
    var searchText by rememberSaveable { mutableStateOf("") }
    // The compass goes below the whole overlay, under the Safety and Settings buttons and the banners.
    var overlayHeight by remember { mutableIntStateOf(0) }
    var mapHeight by remember { mutableIntStateOf(0) }
    var rowsHeight by remember { mutableIntStateOf(0) }
    var searchRowHeight by remember { mutableIntStateOf(0) }
    var mapTop by remember { mutableIntStateOf(0) }
    var recordRowTop by remember { mutableIntStateOf(0) }
    var fullScreenTop by remember { mutableIntStateOf(0) }
    var controlsHeight by remember { mutableIntStateOf(0) }
    var creditHeight by remember { mutableIntStateOf(0) }
    var cardWhole by remember { mutableIntStateOf(0) }
    var followingSheet by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val compassRim = with(density) { CompassDrawable.RIM.roundToPx() }
    val gap = with(density) { Spacing.tight.roundToPx() }
    val aboveControls = roomAbove(mapTop, gap, recordRowTop, fullScreenTop)
    var mapBearing by remember { mutableDoubleStateOf(0.0) }
    val focus = LocalFocusManager.current
    val trailTouchPx = with(density) { TRAIL_TOUCH_RADIUS.toPx() }
    var viewingPhoto by rememberSaveable { mutableStateOf<String?>(null) }
    // Saved rather than read from the ViewModel: the picker in front is when a low-memory kill comes.
    var pickingFor by rememberSaveable { mutableStateOf<String?>(null) }
    val pickPhotos =
        rememberLauncherForActivityResult(
            ActivityResultContracts.PickMultipleVisualMedia(MAX_PHOTOS_PICKED),
        ) { picked ->
            val outingId = pickingFor ?: return@rememberLauncherForActivityResult
            pickingFor = null
            viewModel.addPhotos(outingId, picked)
        }

    LaunchedEffect(map) {
        val map = map ?: return@LaunchedEffect
        map.addOnMapLongClickListener {
            viewModel.addPoint(it.latitude, it.longitude)
            true
        }
        map.addOnMapClickListener {
            viewModel.dismissOffer()
            focus.clearFocus()
            val photo =
                map
                    .queryRenderedFeatures(map.projection.toScreenLocation(it), HIKE_PHOTOS_LAYER)
                    .firstNotNullOfOrNull { feature -> feature.getStringProperty("id") }
            photo?.let { id -> viewingPhoto = id }
            if (photo != null) return@addOnMapClickListener true
            map.placeAt(it, loaded)?.let { place ->
                viewModel.offer(place)
                return@addOnMapClickListener true
            }
            val cycling = state.mode == Mode.CYCLING
            val tapped =
                if (cycling) {
                    map.routesAt(it, loaded, trailTouchPx, BIKE_ROUTES_LAYER, BIKE_ROUTE_ID)
                } else {
                    map.routesAt(it, loaded, trailTouchPx, TRAILS_LAYER, TRAIL_ID)
                }
            if (cycling) viewModel.tapBikeRoutes(tapped) else viewModel.tapTrails(tapped)
            tapped.isNotEmpty()
        }
        val start = shown ?: viewModel.state.mapNotNull { it.camera }.first()
        map.moveCamera(start.toCameraUpdate())
        placed = true
        map.addOnCameraMoveStartedListener { positionOutside = false }
        map.addOnCameraMoveListener { mapBearing = map.cameraPosition.bearing }
        val pan = {
            val fix = state.fix
            camera = camera.panned(SystemClock.elapsedRealtime(), fix?.latitude, fix?.longitude)
        }
        map.addOnMoveListener(PanListener(map, pan))
        map.addOnRotateListener(
            object : MapLibreMap.OnRotateListener {
                override fun onRotateBegin(detector: RotateGestureDetector) = pan()

                override fun onRotate(detector: RotateGestureDetector) = Unit

                override fun onRotateEnd(detector: RotateGestureDetector) = Unit
            },
        )
        map.addOnCameraIdleListener {
            map.cameraPosition.toMapCamera()?.let { camera ->
                shown = camera
                viewModel.cameraIdle(camera)
            }
        }
    }

    val courseCompass = remember { CourseCompassEngine() }
    LaunchedEffect(map, state.style) {
        val map = map ?: return@LaunchedEffect
        val style = state.style ?: return@LaunchedEffect
        loaded = null
        map.setStyle(Style.Builder().fromJson(style)) { ready ->
            loaded = ready
            regions = cameraBoundsOf(style)
            if (!map.locationComponent.isLocationComponentActivated) {
                map.locationComponent.activateLocationComponent(
                    LocationComponentActivationOptions
                        .Builder(context, ready)
                        .useDefaultLocationEngine(false)
                        .locationComponentOptions(dotOptions(context, colors, stale = false))
                        .build(),
                )
                map.locationComponent.compassEngine = courseCompass
                // A fix fed before the component's first frame is dropped, and approximate only
                // sends the next one ten minutes later.
                mapView.addOnDidFinishRenderingFrameListener(
                    object : MapView.OnDidFinishRenderingFrameListener {
                        override fun onDidFinishRenderingFrame(
                            fully: Boolean,
                            frameEncodingTime: Double,
                            frameRenderingTime: Double,
                        ) {
                            if (!fully) return
                            mapView.removeOnDidFinishRenderingFrameListener(this)
                            dotActivated = true
                        }
                    },
                )
            }
        }
    }

    val stale = age is PositionAge.Stale
    val hasFix = state.fix != null
    // docs/phase-6d.md § 3: the arrow is the Course, never the magnetometer.
    val arrow = state.course?.takeIf { it.moving && !approximateOnly }
    val arrowShown = arrow != null
    LaunchedEffect(arrow?.bearing) {
        arrow?.let { courseCompass.report(it.bearing.toFloat()) }
    }
    LaunchedEffect(map, dotActivated, hasFix, stale, colors, arrowShown) {
        val component = map?.locationComponent?.takeIf { dotActivated } ?: return@LaunchedEffect
        component.show(hasFix)
        if (!hasFix) return@LaunchedEffect
        component.applyStyle(dotOptions(context, colors, stale))
        component.renderMode = if (arrowShown) RenderMode.COMPASS else RenderMode.NORMAL
    }

    LaunchedEffect(map, dotActivated, state.fix) {
        val component = map?.locationComponent?.takeIf { dotActivated } ?: return@LaunchedEffect
        state.fix?.let(component::forceLocationUpdate)
    }

    val drawnTrack = state.drawnTrack
    LaunchedEffect(loaded, drawnTrack) {
        val style = loaded ?: return@LaunchedEffect
        (style.getSource(HIKE_TRACK_SOURCE) as? GeoJsonSource)?.setGeoJson(trackGeoJson(drawnTrack))
    }

    val photos = state.outing?.photos.orEmpty()
    LaunchedEffect(loaded, photos) {
        val style = loaded ?: return@LaunchedEffect
        (style.getSource(HIKE_PHOTOS_SOURCE) as? GeoJsonSource)?.setGeoJson(photoPinsGeoJson(photos))
    }

    val fade = remember(state.style) { state.style?.let(::fadeOf) }
    // A selection sets the Route aside: drawn again, as it was, once it is closed.
    val routeAside = state.selection
    LaunchedEffect(loaded, state.route, state.faded, routeAside, state.mode, state.hiddenLayers) {
        val style = loaded ?: return@LaunchedEffect
        (
            style.getSource(
                ROUTE_SOURCE,
            ) as? GeoJsonSource
        )?.setGeoJson(
            if (routeAside) routeGeoJson(emptyList(), null) else routeGeoJson(state.route.points, state.route.planned),
        )
        if (fade == null) return@LaunchedEffect
        for (id in fade.layers + fade.parts.keys) {
            val drawn = fade.isShown(id, state.mode, state.hiddenLayers)
            style.getLayer(id)?.setProperties(
                PropertyFactory.visibility(if (drawn) Property.VISIBLE else Property.NONE),
            )
        }
        for (id in fade.layers) {
            val opacity = fade.opacityOf(id, state.mode, state.faded)
            when (val layer = style.getLayer(id)) {
                is LineLayer -> layer.setProperties(PropertyFactory.lineOpacity(opacity))
                is SymbolLayer ->
                    layer.setProperties(
                        PropertyFactory.iconOpacity(opacity),
                        PropertyFactory.textOpacity(opacity),
                    )
            }
        }
    }

    LaunchedEffect(loaded, fade, state.mode) {
        val style = loaded ?: return@LaunchedEffect
        for (run in fade?.drawOrder(state.mode).orEmpty()) {
            val layers = run.mapNotNull(style::getLayer).takeIf { it.size == run.size } ?: continue
            val ids = style.layers.map { it.id }
            val bottom = run.minOf(ids::indexOf)
            if (run.indices.all { ids[bottom + it] == run[it] }) continue
            layers.forEach(style::removeLayer)
            layers.forEachIndexed { offset, layer -> style.addLayerAt(layer, bottom + offset) }
        }
    }

    val back = (state.route.following?.back as? LegBack.Found)?.planned?.takeUnless { routeAside }
    LaunchedEffect(loaded, back) {
        val style = loaded ?: return@LaunchedEffect
        (style.getSource(ROUTE_BACK_SOURCE) as? GeoJsonSource)?.setGeoJson(routeGeoJson(emptyList(), back))
    }

    val bikeRouteKind = state.bikeRouteFilter.kind.takeIf { state.mode == Mode.CYCLING }
    val styleFilters = remember(loaded) { mutableMapOf<String, Expression?>() }
    LaunchedEffect(loaded, bikeRouteKind) {
        val style = loaded ?: return@LaunchedEffect
        for (layer in style.layers) {
            if (layer.id.startsWith(BIKE_ROUTE_LAYERS)) {
                val own = styleFilters.holdFirst(layer.id) { filterOf(layer) }
                setFilterOf(layer, bikeRouteFilter(own, bikeRouteKind))
            }
        }
    }

    val offered = state.search.offered
    LaunchedEffect(loaded, state.hiddenLayers, offered) {
        val style = loaded ?: return@LaunchedEffect
        val filter = placesFilter(state.hiddenLayers, offered)
        for (layer in style.layers) {
            if (layer.id.startsWith("$POIS_LAYER-")) setFilterOf(layer, filter)
        }
    }

    val highlightedTrails = state.trail.highlighted
    val highlightedBikeRoutes = state.bikeRoute.highlighted
    LaunchedEffect(loaded, highlightedTrails, highlightedBikeRoutes) {
        val style = loaded ?: return@LaunchedEffect
        (style.getSource(TRAIL_WALK_SOURCE) as? GeoJsonSource)?.setGeoJson(
            if (highlightedBikeRoutes.isNotEmpty()) {
                bikeRouteWalkGeoJson(highlightedBikeRoutes)
            } else {
                trailWalkGeoJson(highlightedTrails)
            },
        )
        val trails = selectedFilter(TRAIL_ID, highlightedTrails.map { it.id })
        val bikeRoutes = selectedFilter(BIKE_ROUTE_ID, highlightedBikeRoutes.map { it.id })
        for (layer in style.layers) {
            when {
                layer.id.startsWith(SELECTED_TRAIL_LAYERS) && layer is LineLayer -> layer.setFilter(trails)
                layer.id.startsWith(SELECTED_BIKE_ROUTE_LAYERS) && layer is LineLayer -> layer.setFilter(bikeRoutes)
                layer.id.startsWith(SELECTED_BIKE_ROUTE_LAYERS) && layer is SymbolLayer ->
                    layer.setFilter(Expression.all(Expression.has("dir"), bikeRoutes))
            }
        }
    }

    val planned = state.route.planned
    val fitMargin = with(LocalDensity.current) { Spacing.block.roundToPx() }

    fun boundsFit(bounds: LatLngBounds) =
        fitPadding(mapHeight, rowsHeight, fitMargin).let {
            CameraUpdateFactory.newLatLngBounds(bounds, it.left, it.top, it.right, it.bottom)
        }
    // Each return to the map brings a new MapLibreMap, and these two would otherwise move the camera
    // away from where the user left it; so each Route is fitted to, and each place centred on, once.
    var fitted by rememberSaveable { mutableStateOf<Int?>(null) }
    val keyboard = WindowInsets.ime
    // After the Regions' bounds are set, since setting them ends a fit already under way.
    LaunchedEffect(map, planned, state.route.opening, regions, placed) {
        if (planned == null) fitted = null
        val map = map ?: return@LaunchedEffect
        if (regions == null || !placed) return@LaunchedEffect
        val line = planned?.line?.takeIf { it.size >= 2 } ?: return@LaunchedEffect
        val route = 31 * planned.hashCode() + state.route.opening
        if (route == fitted) return@LaunchedEffect
        awaitLayoutSettled(height = { mapHeight }, keyboard = { keyboard.getBottom(density) })
        fitted = route
        val bounds =
            LatLngBounds
                .Builder()
                .includes(line.map { LatLng(it.latitude, it.longitude) })
                .build()
        map.animateCamera(boundsFit(bounds))
    }

    // Not saved: a ViewModel rebuilt after process death counts its fits from 0 again.
    val selectionFits = state.trail.fits + state.bikeRoute.fits
    var fittedSelection by remember { mutableIntStateOf(selectionFits) }
    LaunchedEffect(map, selectionFits, regions, placed) {
        val map = map ?: return@LaunchedEffect
        if (regions == null || !placed || selectionFits == fittedSelection) return@LaunchedEffect
        awaitLayoutSettled(height = { mapHeight }, keyboard = { keyboard.getBottom(density) })
        val boxes =
            (state.trail.highlighted.map { it.facts } + state.bikeRoute.highlighted.map { it.facts })
                .ifEmpty { return@LaunchedEffect }
        fittedSelection = selectionFits
        val bounds =
            LatLngBounds.from(
                boxes.maxOf { it.north },
                boxes.maxOf { it.east },
                boxes.minOf { it.south },
                boxes.minOf { it.west },
            )
        map.animateCamera(boundsFit(bounds))
    }

    val outing = state.outing
    var fittedOuting by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(map, outing?.id, outing?.opening, outing?.track, regions, placed) {
        if (outing == null) fittedOuting = null
        val map = map ?: return@LaunchedEffect
        if (regions == null || !placed) return@LaunchedEffect
        val points = outing?.track?.flatten()?.takeIf { it.size >= 2 } ?: return@LaunchedEffect
        val opened = "${outing.id}#${outing.opening}"
        if (opened == fittedOuting) return@LaunchedEffect
        fittedOuting = opened
        val bounds =
            LatLngBounds
                .Builder()
                .includes(points.map { LatLng(it.latitude, it.longitude) })
                .build()
        // A jump, not an animation: the sheet opening beside it resizes the map and ended the animation.
        map.moveCamera(boundsFit(bounds))
    }
    val undoTime = undoTime()
    // First, so every selection and the Hike, composed after it, take Back before the Route does.
    BackHandler(enabled = state.route.points.isNotEmpty() && state.route.following == null) {
        viewModel.closeRoute(undoTime)
    }
    BackHandler(enabled = outing != null) {
        if (outing?.keep !=
            null
        ) {
            viewModel.cancelTrim()
        } else {
            viewModel.closeOuting()
        }
    }
    // After the Hike's, which a chooser opens over: the handler composed last wins.
    BackHandler(enabled = state.bikeRoute.shown != null || state.bikeRoute.choices.isNotEmpty()) {
        if (state.bikeRoute.choices.isNotEmpty()) viewModel.dismissBikeRouteChoices() else viewModel.closeSelection()
    }
    BackHandler(enabled = state.trail.shown != null || state.trail.choices.isNotEmpty()) {
        if (state.trail.choices.isNotEmpty()) viewModel.dismissTrailChoices() else viewModel.closeSelection()
    }

    var centred by rememberSaveable { mutableStateOf<Long?>(null) }
    LaunchedEffect(map, offered) {
        if (offered == null || !state.search.centreOffered) {
            centred = null
            return@LaunchedEffect
        }
        val map = map ?: return@LaunchedEffect
        if (offered.id == centred) return@LaunchedEffect
        centred = offered.id
        val zoom = maxOf(map.cameraPosition.zoom, OFFERED_ZOOM)
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(offered.latitude, offered.longitude), zoom))
    }
    BackHandler(enabled = offered != null, onBack = viewModel::dismissOffer)
    var layersOpen by rememberSaveable { mutableStateOf(false) }
    val otherSheet =
        listOf(
            (state.trail.choices + listOfNotNull(state.trail.shown)).map { it.id },
            state.trail.opening,
            (state.bikeRoute.choices + listOfNotNull(state.bikeRoute.shown)).map { it.id },
            state.bikeRoute.opening,
            listOfNotNull(outing?.id, outing?.opening),
            state.route.points,
            state.route.opening,
        ).hashCode()
    val otherSheetFilled =
        state.selection ||
            state.trail.choices.isNotEmpty() ||
            state.bikeRoute.choices.isNotEmpty() ||
            outing != null ||
            state.route.points.isNotEmpty()
    // Saved, so what another tab asked the map to show also closes the layers that were open over it.
    var behindLayers by rememberSaveable { mutableIntStateOf(otherSheet) }
    LaunchedEffect(otherSheet) {
        if (otherSheet != behindLayers && otherSheetFilled) layersOpen = false
        behindLayers = otherSheet
    }
    val layersShown = layersOpen && !fullScreen && state.route.following == null
    val modeRowShown = !fullScreen && searchText.isBlank() && state.route.following == null
    // The map's height is still the one the layers sheet left it until a layout after the sheet has gone.
    var layersClosing by remember { mutableStateOf(false) }
    val layersFocus = remember { FocusRequester() }
    val sheetFocus = remember { FocusRequester() }
    val inputMode = LocalInputModeManager.current
    val accessibility = context.getSystemService(AccessibilityManager::class.java)

    fun closeLayers() {
        // A button takes no focus in touch mode, which is where TalkBack is used.
        if (accessibility?.isTouchExplorationEnabled == true) inputMode.requestInputMode(InputMode.Keyboard)
        if (modeRowShown) layersFocus.requestFocus()
        layersOpen = false
        layersClosing = true
    }
    BackHandler(enabled = layersShown) { closeLayers() }
    // Last, so Back leaves full screen before it closes anything on the map.
    BackHandler(enabled = fullScreen) { onFullScreen(false) }
    LaunchedEffect(fullScreen) {
        if (fullScreen) focus.clearFocus()
    }

    LaunchedEffect(state.fix, regions) {
        val fix = state.fix ?: return@LaunchedEffect
        if (regions?.contains(fix.latitude, fix.longitude) != false) positionOutside = false
    }
    LaunchedEffect(followWanted, state.location) {
        if (!followWanted || state.location?.grant != LocationGrant.PRECISE) return@LaunchedEffect
        followWanted = false
        viewModel.follow()
    }
    val following = state.route.following != null
    val recordingId = state.recording?.outingId
    // docs/phase-6d.md § 1: Follow, a Route resumed on reopening, Record, and every return to the foreground.
    LaunchedEffect(following) {
        if (following) turnOn(state.orientation.turnOnTo(approximateOnly))
    }
    LaunchedEffect(recordingId) {
        if (recordingId != null) turnOn(state.orientation.turnOnTo(approximateOnly))
    }
    LifecycleStartEffect(Unit) {
        if (state.recording != null || state.route.following != null) {
            turnOn(state.orientation.turnOnTo(approximateOnly), jump = true)
        }
        onStopOrDispose {}
    }
    LaunchedEffect(following, state.fix) {
        if (following) state.fix?.let { viewModel.followFix(it.toFollowFix()) }
    }
    // docs/phase-7d.md § 1: on the window, so it goes with the screen; the power button still turns it off.
    val view = LocalView.current
    val screenKeptOn = state.keepScreenOn && state.mode == Mode.CYCLING && (following || state.recording != null)
    DisposableEffect(view, screenKeptOn) {
        view.keepScreenOn = screenKeptOn
        onDispose { view.keepScreenOn = false }
    }
    val keepingUp = state.recording?.paused == false || following
    val held =
        routeSheetExpanded ||
            (state.route.points.isNotEmpty() && !following) ||
            state.selection ||
            state.trail.choices.isNotEmpty() ||
            state.bikeRoute.choices.isNotEmpty() ||
            outing != null ||
            offered != null
    val padded = keepingUp && camera.mode != CameraMode.FREE
    // Centred puts the user in the part of the map the search row and the banners leave open; course-up at its lower third.
    val topPadding =
        when {
            !padded -> 0
            camera.mode == CameraMode.COURSE_UP -> mapHeight / 3
            else -> min(overlayHeight, mapHeight / 2)
        }
    LaunchedEffect(map, state.fix, camera.mode, snapsAsked, keepingUp, held, topPadding) {
        val map = map ?: return@LaunchedEffect
        val fix = state.fix ?: return@LaunchedEffect
        val asked = snapsAsked != snapsTaken
        val snapping = asked && (snapForced || !held)
        snapsTaken = snapsAsked
        if (camera.mode == CameraMode.FREE || !(snapping || (keepingUp && !held))) return@LaunchedEffect
        val jump = snapping && snapJumps
        // The camera cannot leave the Regions, so it would stop short on a shaded spot with the dot off-screen.
        val outside = regions?.contains(fix.latitude, fix.longitude) == false
        if (snapping) positionOutside = outside
        if (outside) return@LaunchedEffect
        val from = aimedBearing ?: map.cameraPosition.bearing
        val turn =
            state.course?.takeIf { camera.mode == CameraMode.COURSE_UP }?.let { turnFor(from, it.bearing) }
        val aimed = if (camera.mode == CameraMode.CENTRED) 0.0 else turn ?: from
        aimedBearing = aimed
        val position =
            CameraPosition
                .Builder(map.cameraPosition)
                .target(LatLng(fix.latitude, fix.longitude))
                .bearing(aimed)
                .padding(0.0, topPadding.toDouble(), 0.0, 0.0)
                .build()
        val update = CameraUpdateFactory.newCameraPosition(position)
        when {
            jump -> map.moveCamera(update)
            turn != null -> map.easeCamera(update, TURN_MILLIS)
            else -> map.animateCamera(update)
        }
    }
    LaunchedEffect(state.fix) {
        val fix = state.fix ?: return@LaunchedEffect
        camera = camera.placed(fix.latitude, fix.longitude)
        if (camera.comesBack(SystemClock.elapsedRealtime(), fix.latitude, fix.longitude, keepingUp, held)) {
            turnOn(state.orientation.turnOnTo(approximateOnly))
        }
    }
    LaunchedEffect(map, padded) {
        if (!padded) map?.clearPadding()
    }
    // A pinch zooms about the user while the camera keeps up, so it lets the dot stay where it is.
    LaunchedEffect(map, padded, held, topPadding, mapSize) {
        val map = map ?: return@LaunchedEffect
        val (width, height) = mapSize
        map.uiSettings.focalPoint =
            if (padded && !held) PointF(width / 2f, topPadding + (height - topPadding) / 2f) else null
    }
    if (needsPrecise) {
        AlertDialog(
            onDismissRequest = { needsPrecise = false },
            text = { Text(stringResource(R.string.following_needs_precise)) },
            confirmButton = {
                TextButton(onClick = {
                    needsPrecise = false
                    context.startActivitySafely(context.appSettings())
                }) { Text(stringResource(R.string.following_location_settings)) }
            },
            dismissButton = {
                TextButton(onClick = { needsPrecise = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }

    val viewing = viewingPhoto?.let { id -> photos.indexOfFirst { it.id == id } }?.takeIf { it >= 0 }
    if (viewing != null && outing != null) {
        PhotoViewer(
            photos = photos,
            initialIndex = viewing,
            outingName = outing.name,
            onShown = { viewingPhoto = it },
            onSetCaption = viewModel::setCaption,
            onUnpin = viewModel::unpinPhoto,
            onDelete = viewModel::deletePhoto,
            onClose = { viewingPhoto = null },
        )
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        // A share of the height rather than a fixed one, so landscape and a large font still leave the map.
        val sheetHeight = maxHeight / 2
        val paneWidth = minOf(SIDE_PANE_WIDTH, maxWidth * SIDE_PANE_SHARE)
        val folds =
            !sidePane &&
                !fullScreen &&
                state.cue != null &&
                foldsRouteSheet(
                    screen = constraints.maxHeight,
                    sheet = followingSheet,
                    above = searchRowHeight,
                    card = cardWhole,
                    below = controlsHeight,
                    gap = gap,
                )
        // The banners and results stack under the card, so its room ends above them.
        val belowCard = (overlayHeight - rowsHeight).coerceAtLeast(0)
        val cue = state.cue
        val cardVoice =
            state.route.following
                ?.takeIf { state.voiceMutable }
                ?.let { CardVoice(it.muted, viewModel::setVoiceMuted) }
        val pinned = sidePane && cue != null && pinsCardInPane(mapHeight, cardWhole, controlsHeight, gap)
        val cardRow: @Composable () -> Unit = {
            Row(Modifier.padding(Spacing.tight)) {
                Box(Modifier.weight(1f)) {
                    cue?.takeUnless { pinned }?.let {
                        JunctionCard(
                            it,
                            state.route.mode,
                            mapHeight,
                            aboveControls - gap - belowCard,
                            voice = cardVoice,
                            spoken = state.voiceSpeaks,
                            onWhole = { cardWhole = it },
                        )
                    }
                }
                SafetyButton(onOpenSafety)
            }
        }
        val searchRow: @Composable () -> Unit = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.tight),
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                    Modifier
                        .onSizeChanged { searchRowHeight = it.height }
                        .padding(Spacing.tight),
            ) {
                SearchField(
                    text = searchText,
                    available = state.search.available,
                    onText = {
                        searchText = it
                        viewModel.search(it)
                    },
                    modifier = Modifier.weight(1f),
                )
                if (!sidePane) SafetyButton(onOpenSafety)
                FilledTonalIconButton(onClick = onOpenSettings) {
                    Icon(
                        Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.settings_title),
                    )
                }
            }
        }
        val controls =
            if (modeRowShown && !sidePane) {
                val button = with(density) { LocalMinimumInteractiveComponentSize.current.roundToPx() }
                controlsRoom(mapHeight, rowsHeight, creditHeight, button, gap)
            } else {
                ControlsRoom.STACKED
            }
        val layersKept = layersShown || layersClosing
        val layersFit = controls != ControlsRoom.NONE || !otherSheetFilled
        val leaveLayersButton by rememberUpdatedState(otherSheetFilled && !(modeRowShown && layersFit))
        LaunchedEffect(layersClosing) {
            if (!layersClosing) return@LaunchedEffect
            repeat(2) { withFrameNanos {} }
            if (leaveLayersButton) sheetFocus.requestFocus(FocusDirection.Down)
            layersClosing = false
        }
        val modeSwitch: @Composable () -> Unit = {
            if (modeRowShown) {
                ModeSwitch(
                    mode = state.mode,
                    filter = state.bikeRouteFilter,
                    onMode = viewModel::setMode,
                    onFilter = viewModel::setBikeRouteFilter,
                    layersHidden = state.hiddenLayers.isNotEmpty(),
                    layersShown = layersShown,
                    onLayers = {
                        if (layersOpen) {
                            closeLayers()
                        } else {
                            layersClosing = false
                            layersOpen = true
                        }
                    },
                    layersButton = layersKept || layersFit,
                    layersFocus = layersFocus,
                    modifier = Modifier.padding(horizontal = Spacing.tight),
                )
            }
        }
        val searchFoundAny = state.search.results.isNotEmpty() || state.search.otherModeMatches > 0
        val searchShown = !fullScreen && searchText.isNotBlank() && searchFoundAny
        val searchResults: @Composable (Modifier) -> Unit = { resultsModifier ->
            // A new Mode's results start at their best match, not at the old list's scroll.
            key(state.mode) {
                SearchResults(
                    results = state.search.results,
                    onPick = {
                        searchText = ""
                        layersOpen = false
                        focus.clearFocus()
                        viewModel.pick(it)
                    },
                    modifier = resultsModifier.padding(horizontal = Spacing.tight),
                    last = {
                        OtherModeHint(
                            mode = state.mode.other,
                            matches = state.search.otherModeMatches,
                            onSwitch = { viewModel.setMode(state.mode.other) },
                        )
                    },
                )
            }
        }
        val offeredPlace: @Composable () -> Unit = {
            offered?.let {
                OfferedPlace(
                    place = it,
                    first = state.route.points.isEmpty(),
                    onAdd = viewModel::addOffered,
                    modifier = Modifier.padding(horizontal = Spacing.tight),
                )
            }
        }
        val progressLine: @Composable (Modifier) -> Unit = { lineModifier ->
            state.progress?.let {
                ProgressLine(
                    progress = it,
                    onRetry = viewModel::retry,
                    onConfirm = { viewModel.confirm(confirmation) },
                    modifier = lineModifier.padding(horizontal = Spacing.base),
                )
            }
        }
        val locationBanners: @Composable () -> Unit = {
            LocationBanner(
                read = state.location,
                age = age,
                preciseRefused = preciseRefused,
                onAllowPrecise = {
                    askingForPrecise = true
                    ask.launch(LOCATION_PERMISSIONS)
                },
            )
            if (positionOutside) WarningBanner(title = stringResource(R.string.map_position_outside))
        }
        val leavingBanner: @Composable () -> Unit = {
            state.route.following
                ?.leaving
                ?.takeIf { it.shown }
                ?.let { leaving ->
                    WarningBanner(
                        title =
                            stringResource(
                                R.string.following_left,
                                distance(leaving.metres, LocalConfiguration.current.locales[0]),
                            ),
                        actionLabel = stringResource(R.string.following_back),
                        onAct = { viewModel.backToRoute(state.fix?.toFollowFix()) },
                    )
                }
        }
        val mapArea: @Composable (Modifier, @Composable ColumnScope.() -> Unit) -> Unit = { areaModifier, overlay ->
            Box(
                areaModifier
                    .onSizeChanged { mapHeight = it.height }
                    .onGloballyPositioned { mapTop = it.positionInRoot().y.toInt() },
            ) {
                AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
                // Above the position button, which search results reach down over.
                Column(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .zIndex(1f)
                        .onSizeChanged { overlayHeight = it.height },
                    content = overlay,
                )
                if (!mapBearing.isNorth()) {
                    Compass(
                        bearing = mapBearing,
                        onClick = {
                            if (camera.mode == CameraMode.COURSE_UP) {
                                turnOn(CameraMode.CENTRED)
                                viewModel.setOrientation(MapOrientation.NORTH_UP)
                            }
                            map?.animateCamera(CameraUpdateFactory.bearingTo(0.0))
                        },
                        modifier =
                            Modifier
                                .align(Alignment.TopEnd)
                                .offset { IntOffset(0, (overlayHeight - compassRim).coerceAtLeast(0)) }
                                .padding(end = Spacing.tight),
                    )
                }
                // The credit takes a row of its own: a long translation reaches across the whole width.
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(Spacing.tight),
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .onSizeChanged { controlsHeight = it.height }
                            .padding(Spacing.tight),
                ) {
                    val fullScreenButton: @Composable () -> Unit = {
                        FullScreenButton(
                            fullScreen,
                            onClick = { onFullScreen(!fullScreen) },
                            modifier = Modifier.onGloballyPositioned { fullScreenTop = it.positionInRoot().y.toInt() },
                        )
                    }
                    val recordButton: @Composable () -> Unit = {
                        if (state.recording == null) {
                            val recordDescription = stringResource(state.mode.recordName)
                            FilledTonalButton(
                                onClick = { onRecord(state.mode) },
                                modifier = Modifier.semantics { contentDescription = recordDescription },
                            ) {
                                Icon(
                                    painterResource(state.mode.icon),
                                    contentDescription = null,
                                )
                                Spacer(Modifier.width(Spacing.tight))
                                Text(stringResource(R.string.record), Modifier.clearAndSetSemantics {})
                            }
                        }
                    }
                    val positionButton: @Composable () -> Unit = {
                        PositionButton(
                            mode = camera.mode,
                            approximateOnly = approximateOnly,
                            onClick = showPosition,
                        )
                    }
                    val recordRow =
                        Modifier.fillMaxWidth().onGloballyPositioned {
                            recordRowTop =
                                it.positionInRoot().y.toInt()
                        }
                    val besideLayers = controls == ControlsRoom.NONE && !otherSheetFilled && !layersKept
                    if (sidePane || controls == ControlsRoom.ONE_ROW || besideLayers) {
                        // A short map column has no height for the full-screen button stacked above the rest.
                        FlowRow(itemVerticalAlignment = Alignment.CenterVertically, modifier = recordRow) {
                            recordButton()
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(Spacing.tight, Alignment.End),
                                modifier = Modifier.weight(1f),
                            ) {
                                fullScreenButton()
                                positionButton()
                            }
                        }
                    } else if (controls == ControlsRoom.STACKED || !layersKept) {
                        fullScreenButton()
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = recordRow) {
                            recordButton()
                            Spacer(Modifier.weight(1f))
                            positionButton()
                        }
                    }
                    OsmCredit(
                        state.osmDate,
                        relief = state.reliefShown,
                        modifier = Modifier.onSizeChanged { creditHeight = it.height },
                    )
                }
            }
        }
        val trailWords = rememberTrailWords()
        val bikeRouteWords = rememberBikeRouteWords()
        val shownBikeRoute = state.bikeRoute.shown
        val shownTrail = state.trail.shown
        val sheet: @Composable (Modifier) -> Unit = { shownModifier ->
            val sheetModifier = shownModifier.focusRequester(sheetFocus).focusGroup()
            if (layersShown) {
                MapLayersSheet(
                    hidden = state.hiddenLayers,
                    mode = state.mode,
                    onShow = viewModel::showLayer,
                    onDetail = viewModel::setDetail,
                    onClose = ::closeLayers,
                    modifier = shownModifier,
                )
            } else if (state.bikeRoute.choices.isNotEmpty()) {
                BikeRouteChooser(
                    choices = state.bikeRoute.choices,
                    words = bikeRouteWords,
                    onPick = viewModel::chooseBikeRoute,
                    onDismiss = viewModel::dismissBikeRouteChoices,
                    modifier = sheetModifier,
                )
            } else if (shownBikeRoute != null) {
                BikeRouteSheet(
                    route = shownBikeRoute,
                    words = bikeRouteWords,
                    onClose = viewModel::closeSelection,
                    onShowWhole = viewModel::showWholeBikeRoute,
                    onShowSections = viewModel::showBikeRouteSections,
                    planningRoute = state.bikeRoute.planningRoute,
                    onPlanRoute = viewModel::planAlongBikeRoute.takeIf { state.route.following == null },
                    gpx = gpx,
                    onExportGpx = viewModel::exportBikeRouteGpx,
                    onDismissGpxFailure = viewModel::dismissGpxFailure,
                    modifier = sheetModifier,
                )
            } else if (state.trail.choices.isNotEmpty()) {
                TrailChooser(
                    choices = state.trail.choices,
                    words = trailWords,
                    onPick = viewModel::chooseTrail,
                    onDismiss = viewModel::dismissTrailChoices,
                    modifier = sheetModifier,
                )
            } else if (shownTrail != null) {
                TrailSheet(
                    trail = shownTrail,
                    words = trailWords,
                    onClose = viewModel::closeSelection,
                    onShowWhole = viewModel::showWholeTrail,
                    onShowLongDistance = viewModel::showLongDistance,
                    planningRoute = state.trail.planningRoute,
                    onPlanRoute = viewModel::planAlongTrail,
                    gpx = gpx,
                    onExportGpx = viewModel::exportTrailGpx,
                    onDismissGpxFailure = viewModel::dismissGpxFailure,
                    modifier = sheetModifier,
                )
            } else if (outing != null) {
                OutingSheet(
                    outing = outing,
                    onClose = viewModel::closeOuting,
                    onRename = viewModel::renameOuting,
                    onStartTrim = viewModel::startTrim,
                    onTrimChange = viewModel::trimTo,
                    onCancelTrim = viewModel::cancelTrim,
                    onTrim = viewModel::trim,
                    onDelete = viewModel::deleteOuting,
                    onSetNote = viewModel::setNote,
                    onAddPhotos = {
                        pickingFor = outing.id
                        pickPhotos.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onOpenPhoto = { viewingPhoto = it },
                    gpx = gpx,
                    onExportGpx = viewModel::exportOutingGpx,
                    onDismissGpxFailure = viewModel::dismissGpxFailure,
                    modifier = sheetModifier,
                    onPickBike = viewModel::setOutingBike,
                    onSetMode = viewModel::setOutingMode,
                    onOpenBikes = onOpenBikes,
                )
            } else if (state.route.points.isNotEmpty()) {
                RouteSheet(
                    route = state.route,
                    pace = state.pace,
                    bikePace = state.bikePace,
                    bikes = state.bikes,
                    onPickBike = viewModel::setCurrentBike,
                    onOpenBikes = onOpenBikes,
                    onRemove = viewModel::removePoint,
                    onMove = viewModel::movePoint,
                    onReverse = viewModel::reverse,
                    onShowSaveDialog = viewModel::showSaveDialog,
                    onSave = viewModel::save,
                    onFollow = follow,
                    onStopFollowing = viewModel::stopFollowing,
                    onFindMe = { viewModel.findMeOnRoute(state.fix?.toFollowFix()) },
                    onDismissNote = viewModel::dismissFollowingNote,
                    modifier = sheetModifier,
                    onExpanded = { routeSheetExpanded = it },
                    fullScreen = fullScreen,
                    onLeaveFullScreen = { onFullScreen(false) },
                    folded = folds,
                    onFollowingHeight = { followingSheet = it },
                )
            } else if (state.route.undoable != null) {
                ClosedRouteBar(onUndo = viewModel::undoCloseRoute)
            }
        }
        if (sidePane) {
            // The keyboard leaves the pane a strip, which the search row needs whole.
            val typing = keyboard.getBottom(density) > 0
            Row(Modifier.fillMaxSize()) {
                mapArea(Modifier.weight(1f).fillMaxHeight()) {
                    Column(Modifier.fillMaxWidth().onSizeChanged { rowsHeight = it.height }) { cardRow() }
                }
                Column(Modifier.width(paneWidth).fillMaxHeight()) {
                    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                        val paneHeight = constraints.maxHeight
                        val cardShown = !typing && pinned && cue != null
                        var cardHeight by remember { mutableIntStateOf(0) }
                        var leavingHeight by remember { mutableIntStateOf(0) }
                        val bannersScroll = rememberScrollState()
                        val leaving =
                            state.route.following
                                ?.leaving
                                ?.shown == true
                        LaunchedEffect(leaving) { if (leaving) bannersScroll.scrollTo(0) }
                        Column(Modifier.fillMaxSize()) {
                            if (cardShown && cue != null) {
                                JunctionCard(
                                    cue,
                                    state.route.mode,
                                    mapHeight,
                                    paneHeight,
                                    Modifier.onSizeChanged { cardHeight = it.height }.padding(Spacing.tight),
                                    voice = cardVoice,
                                    spoken = state.voiceSpeaks,
                                )
                            }
                            if (!typing) {
                                val bannersRoom = paneHeight - if (cardShown) cardHeight else 0
                                Column(
                                    Modifier
                                        .heightIn(
                                            max =
                                                with(density) {
                                                    bannersCap(paneHeight, bannersRoom, leavingHeight).toDp()
                                                },
                                        ).verticalScroll(bannersScroll),
                                ) {
                                    Box(Modifier.onSizeChanged { leavingHeight = it.height }) { leavingBanner() }
                                    locationBanners()
                                    progressLine(Modifier.align(Alignment.CenterHorizontally))
                                }
                            }
                            BoxWithConstraints(Modifier.weight(1f)) {
                                val shown = maxHeight
                                val scroll = rememberScrollState()
                                Column(
                                    Modifier
                                        .fillMaxSize()
                                        .nestedScroll(rememberScrollsFirst(scroll))
                                        .verticalScroll(scroll),
                                ) {
                                    if (!fullScreen) {
                                        searchRow()
                                        modeSwitch()
                                    }
                                    if (searchShown) searchResults(Modifier)
                                    offeredPlace()
                                    sheet(Modifier.heightIn(max = shown))
                                }
                            }
                        }
                    }
                    if (!typing) recordingBar()
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                mapArea(Modifier.weight(1f).fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().onSizeChanged { rowsHeight = it.height }) {
                        if (fullScreen) cardRow() else searchRow()
                        if (!fullScreen && cue != null) {
                            JunctionCard(
                                cue,
                                state.route.mode,
                                mapHeight - searchRowHeight,
                                aboveControls - searchRowHeight - belowCard,
                                Modifier.padding(horizontal = Spacing.tight),
                                voice = cardVoice,
                                spoken = state.voiceSpeaks,
                                onWhole = { cardWhole = it },
                            )
                        }
                        modeSwitch()
                    }
                    if (searchShown) searchResults(Modifier)
                    offeredPlace()
                    progressLine(Modifier.align(Alignment.CenterHorizontally))
                    locationBanners()
                    leavingBanner()
                }
                sheet(Modifier.heightIn(max = sheetHeight))
            }
        }
    }
}

/** Scrolls ahead of a sheet inside it, so the search row gives way before the sheet's own content moves. */
@Composable
private fun rememberScrollsFirst(state: ScrollState): NestedScrollConnection =
    remember(state) {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource,
            ): Offset = if (available.y < 0) Offset(0f, -state.dispatchRawDelta(-available.y)) else Offset.Zero
        }
    }

/** The ids drawn under a finger's width around [at], from every Region's [layer] and, below zoom 10, the highlighted walk. */
private fun MapLibreMap.routesAt(
    at: LatLng,
    style: Style?,
    radius: Float,
    layer: String,
    idProperty: String,
): List<Long> {
    val layers =
        style
            ?.layers
            ?.map { it.id }
            ?.filter { it.startsWith("$layer-") || it == TRAIL_WALK_LAYER } ?: return emptyList()
    val point = projection.toScreenLocation(at)
    val box = RectF(point.x - radius, point.y - radius, point.x + radius, point.y + radius)
    return queryRenderedFeatures(box, *layers.toTypedArray())
        .mapNotNull { it.getNumberProperty(idProperty)?.toLong() }
        .distinct()
}

private fun MapLibreMap.placeAt(
    at: LatLng,
    style: Style?,
): Place? {
    val point = projection.toScreenLocation(at)
    val layers = style?.layers?.map { it.id } ?: return null
    for (layer in PLACE_LABEL_LAYERS) {
        for (id in layers.filter { it.startsWith("$layer-") }) {
            val place =
                queryRenderedFeatures(point, id).firstNotNullOfOrNull { feature ->
                    val name = feature.getStringProperty("name")?.takeIf { it.isNotBlank() }
                    val spot = feature.geometry() as? Point
                    if (name == null || spot == null) {
                        null
                    } else {
                        Place(
                            id = 0,
                            kind = PlaceKind.of(feature.getStringProperty("kind").orEmpty()),
                            latitude = spot.latitude(),
                            longitude = spot.longitude(),
                            region = id.removePrefix("$layer-"),
                            name = name,
                        )
                    }
                }
            if (place != null) return place
        }
    }
    return null
}

/**
 * Until the map stops changing size and the keyboard has gone: a bounds fit is worked out from the map's
 * size at that moment, and a search pick closes the keyboard and opens a sheet as it asks for one.
 */
private suspend fun awaitLayoutSettled(
    height: () -> Int,
    keyboard: () -> Int,
) {
    withTimeoutOrNull(LAYOUT_SETTLE_LIMIT_MS) {
        var last = height()
        while (true) {
            delay(LAYOUT_SETTLE_STEP_MS)
            val now = height()
            if (now == last && keyboard() == 0) break
            last = now
        }
    }
}

private const val LAYOUT_SETTLE_STEP_MS = 150L
private const val LAYOUT_SETTLE_LIMIT_MS = 1_500L

/** Matches no feature for no ids, as the style's own filter does until something is selected. */
private fun selectedFilter(
    idProperty: String,
    ids: List<Long>,
): Expression =
    if (ids.isEmpty()) {
        Expression.eq(Expression.get(idProperty), Expression.literal(-1))
    } else {
        Expression.any(
            *ids.distinct().map { Expression.eq(Expression.get(idProperty), Expression.literal(it)) }.toTypedArray(),
        )
    }

private val SIDE_PANE_WIDTH = 340.dp

/** Leaves the map room for the Junction card beside the Safety button in a 640 dp window. */
private const val SIDE_PANE_SHARE = 0.45f

/**
 * docs/phase-6d.md § 6: the pane's banners take at most two thirds of the [pane], so a large font still leaves the
 * sheet a strip, but never cut the off-Route banner where the [room] the pinned card leaves holds it whole.
 */
internal fun bannersCap(
    pane: Int,
    room: Int,
    leavingBannerHeight: Int,
): Int = if (leavingBannerHeight in 1..room) maxOf(pane * 2 / 3, leavingBannerHeight) else pane * 2 / 3

private const val TRAIL_ID = "trail"
private const val BIKE_ROUTE_ID = "bike_route"

private fun CameraBounds.latLngBounds() = LatLngBounds.from(north, east, south, west)

/** As far as shows every Region north-up and flat, so the limit depends on the view's size alone. */
private fun MapLibreMap.zoomOutNoFurtherThan(regions: CameraBounds) {
    getCameraForLatLngBounds(
        regions.latLngBounds(),
        intArrayOf(0, 0, 0, 0),
        0.0,
        0.0,
    )?.zoom?.let(::setMinZoomPreference)
}

@Composable
private fun rememberMapView(onStop: () -> Unit): MapView {
    val context = LocalContext.current
    val mapView = remember { MapView(context).apply { onCreate(null) }.also(::logFrames) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnStop by rememberUpdatedState(onStop)
    DisposableEffect(lifecycle, mapView) {
        val observer =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_START -> mapView.onStart()
                    Lifecycle.Event.ON_RESUME -> mapView.onResume()
                    Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                    Lifecycle.Event.ON_STOP -> {
                        mapView.onStop()
                        currentOnStop()
                    }
                    else -> Unit
                }
            }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) mapView.onPause()
            // Leaving Home for another entry disposes it with no ON_STOP, so the stop is this.
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                mapView.onStop()
                currentOnStop()
            }
            mapView.onDestroy()
        }
    }
    return mapView
}

/** Every row of docs/phase-2.md § 4's table but "not asked" and "denied", which show only the button. */
@Composable
private fun LocationBanner(
    read: LocationRead?,
    age: PositionAge?,
    preciseRefused: Boolean,
    onAllowPrecise: () -> Unit,
) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val staleLine =
        (age as? PositionAge.Stale)?.age?.let {
            stringResource(
                R.string.map_position_stale,
                it.short(locale),
            )
        }
    val settings = stringResource(R.string.map_location_settings)
    when {
        read == null || read.grant == LocationGrant.NONE -> Unit
        !read.on ->
            WarningBanner(
                title = stringResource(R.string.map_location_off),
                actionLabel = settings,
                onAct = { context.startActivitySafely(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) },
            )
        read.grant == LocationGrant.APPROXIMATE ->
            WarningBanner(
                title = stringResource(R.string.map_location_approximate),
                body = listOfNotNull(stringResource(R.string.map_location_approximate_body), staleLine),
                actionLabel = if (preciseRefused) settings else stringResource(R.string.map_location_allow),
                onAct = {
                    if (preciseRefused) {
                        context.startActivitySafely(
                            context.appSettings(),
                        )
                    } else {
                        onAllowPrecise()
                    }
                },
            )
        staleLine != null -> WarningBanner(title = staleLine)
    }
}

/** Re-read every second, so a fix that stops arriving goes stale on screen. */
@Composable
private fun rememberPositionAge(
    fix: Location?,
    approximateOnly: Boolean,
): PositionAge? {
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(fix) {
        while (fix != null) {
            delay(1.seconds)
            tick++
        }
    }
    return remember(fix, approximateOnly, tick) {
        fix?.let { positionAge(it.elapsedRealtimeNanos, SystemClock.elapsedRealtimeNanos(), approximateOnly) }
    }
}

// Its own stale state is off: it never reads the fix's age, so PositionAge greys the dot instead.
private fun dotOptions(
    context: Context,
    colors: ColorScheme,
    stale: Boolean,
): LocationComponentOptions {
    val tint = (if (stale) colors.outline else colors.primary).toArgb()
    return LocationComponentOptions
        .builder(context)
        .enableStaleState(false)
        .foregroundTintColor(tint)
        .bearingTintColor(tint)
        .accuracyColor(tint)
        .backgroundTintColor(colors.surface.toArgb())
        .build()
}

@SuppressLint("MissingPermission")
private fun LocationComponent.show(shown: Boolean) {
    isLocationComponentEnabled = shown
}

private fun android.app.Activity?.mayAskAgain(): Boolean =
    this != null && ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.ACCESS_FINE_LOCATION)

private fun Context.appSettings() =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))

@Composable
private fun ProgressLine(
    progress: MapProgress,
    onRetry: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MapLabel(modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = Spacing.base, vertical = Spacing.tight),
        ) {
            Text(
                text =
                    when (progress) {
                        is MapProgress.Downloading ->
                            stringResource(
                                R.string.map_downloading,
                                progress.ready,
                                progress.total,
                            )
                        MapProgress.WaitingForWifi -> stringResource(R.string.map_waiting_for_wifi)
                        MapProgress.NeedsConfirmation -> stringResource(R.string.map_needs_confirmation)
                        is MapProgress.Failed -> stringResource(R.string.map_download_failed)
                        MapProgress.Updating -> stringResource(R.string.map_updating)
                    },
                style = MaterialTheme.typography.bodyLarge,
            )
            when (progress) {
                MapProgress.WaitingForWifi ->
                    TextButton(onClick = onConfirm) { Text(stringResource(R.string.map_mobile_data)) }
                MapProgress.NeedsConfirmation ->
                    TextButton(onClick = onConfirm) { Text(stringResource(R.string.map_confirm)) }
                is MapProgress.Failed ->
                    TextButton(onClick = onRetry) {
                        Text(
                            progress.size?.let {
                                stringResource(
                                    R.string.map_retry_sized,
                                    Formatter.formatShortFileSize(LocalContext.current, it),
                                )
                            }
                                ?: stringResource(R.string.map_retry),
                        )
                    }
                is MapProgress.Downloading, MapProgress.Updating -> Unit
            }
        }
    }
}

@Composable
private fun OsmCredit(
    osmDate: Instant?,
    relief: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val credit = stringResource(R.string.map_osm_credit)
    val reliefCredit = stringResource(R.string.map_relief_credit, RELIEF_SOURCES)
    MapLabel(modifier) {
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.padding(horizontal = Spacing.tight, vertical = Spacing.hair),
        ) {
            Text(
                text =
                    buildAnnotatedString {
                        withLink(
                            LinkAnnotation.Clickable(
                                tag = OSM_COPYRIGHT,
                                styles = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary)),
                            ) { context.startActivitySafely(Intent(Intent.ACTION_VIEW, OSM_COPYRIGHT.toUri())) },
                        ) { append(credit) }
                        if (relief) append(" · $reliefCredit")
                    },
                style = MaterialTheme.typography.labelSmall,
            )
            if (osmDate != null) {
                Text(osmDateLine(osmDate), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

/** Text laid straight over Trails and map labels is unreadable, so it sits on a surface of its own. */
@Composable
private fun MapLabel(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        shape = MaterialTheme.shapes.small,
        modifier = modifier,
        content = content,
    )
}

private val CameraSaver =
    Saver<MapCamera?, DoubleArray>(
        save = { camera -> camera?.let { doubleArrayOf(it.latitude, it.longitude, it.zoom) } },
        restore = { (latitude, longitude, zoom) -> MapCamera(latitude, longitude, zoom) },
    )

/** Close enough that the Trails around a picked place are drawn. */
private const val OFFERED_ZOOM = 13.0

// About a fingertip's half-width, so a tap between two strands drawn side by side catches both.
private val TRAIL_TOUCH_RADIUS = 16.dp

// Bounds how long one pick takes to write, each photo decoded and encoded twice; not the picker's own limit.
private const val MAX_PHOTOS_PICKED = 50

private const val OSM_COPYRIGHT = "https://www.openstreetmap.org/copyright"

/** The relief's three agencies, by the names their licences ask for (docs/phase-4.md § 3). */
private const val RELIEF_SOURCES = "GUGiK, ÚGKK SR, ČÚZK"

private fun MapCamera.toCameraUpdate(): CameraUpdate =
    CameraUpdateFactory.newCameraPosition(
        CameraPosition
            .Builder()
            .target(LatLng(latitude, longitude))
            .zoom(zoom)
            .build(),
    )

private fun CameraPosition.toMapCamera(): MapCamera? = target?.let { MapCamera(it.latitude, it.longitude, zoom) }

/** Drops the follow camera's padding, keeping what the map shows where it is. */
private fun MapLibreMap.clearPadding() {
    if (cameraPosition.padding?.any { it != 0.0 } != true) return
    val centre = projection.fromScreenLocation(PointF(width / 2, height / 2))
    val unpadded =
        CameraPosition
            .Builder(cameraPosition)
            .target(centre)
            .padding(0.0, 0.0, 0.0, 0.0)
            .build()
    moveCamera(CameraUpdateFactory.newCameraPosition(unpadded))
}

private fun filterOf(layer: Layer): Expression? =
    when (layer) {
        is LineLayer -> layer.filter
        is SymbolLayer -> layer.filter
        else -> null
    }

private fun setFilterOf(
    layer: Layer,
    filter: Expression,
) {
    when (layer) {
        is LineLayer -> layer.setFilter(filter)
        is SymbolLayer -> layer.setFilter(filter)
    }
}

/** Every place but the [hidden] kinds, and the [offered] one whatever its kind, so a search never lands on nothing. */
private fun placesFilter(
    hidden: Set<MapLayer>,
    offered: Place?,
): Expression {
    val kinds = hidden.flatMap { PLACE_KINDS[it].orEmpty() }
    if (kinds.isEmpty()) return Expression.literal(true)
    val kind = Expression.get("kind")
    val shown = Expression.all(*kinds.map { Expression.neq(kind, Expression.literal(it)) }.toTypedArray())
    if (offered == null) return shown
    return Expression.any(
        shown,
        Expression.all(
            Expression.eq(kind, Expression.literal(offered.kind.stored)),
            Expression.eq(Expression.get("name"), Expression.literal(offered.name)),
        ),
    )
}

private fun bikeRouteFilter(
    own: Expression?,
    kind: String?,
): Expression {
    val chosen = kind?.let { Expression.eq(Expression.get("kind"), Expression.literal(it)) }
    return when {
        own != null && chosen != null -> Expression.all(own, chosen)
        else -> own ?: chosen ?: Expression.literal(true)
    }
}

@get:StringRes
private val Mode.recordName: Int get() = if (this == Mode.HIKING) R.string.record_a_hike else R.string.record_a_ride

/** docs/phase-6d.md § 1: a one-finger move is a pan at once; a two-finger one only if it did not zoom, since a pinch is not a pan. */
private class PanListener(
    private val map: MapLibreMap,
    private val onPan: () -> Unit,
) : MapLibreMap.OnMoveListener {
    private var fingers = 0
    private var zoom = 0.0

    override fun onMoveBegin(detector: MoveGestureDetector) {
        fingers = detector.pointersCount
        zoom = map.cameraPosition.zoom
        if (fingers == 1) onPan()
    }

    override fun onMove(detector: MoveGestureDetector) {
        fingers = maxOf(fingers, detector.pointersCount)
    }

    override fun onMoveEnd(detector: MoveGestureDetector) {
        if (fingers > 1 && abs(map.cameraPosition.zoom - zoom) < PINCH_ZOOM) onPan()
    }
}

// A two-finger pan leaves the zoom where it was; any pinch moves it by more.
private const val PINCH_ZOOM = 0.05

private const val TURN_MILLIS = 1_000

private fun Double.isNorth(): Boolean = abs((this % 360 + 540) % 360 - 180) < NORTH_DEGREES

private const val NORTH_DEGREES = 0.1

@Composable
private fun PositionButton(
    mode: CameraMode,
    approximateOnly: Boolean,
    onClick: () -> Unit,
) {
    val icon =
        when (mode) {
            CameraMode.FREE -> R.drawable.ic_location_searching
            CameraMode.CENTRED -> R.drawable.ic_my_location
            CameraMode.COURSE_UP -> R.drawable.ic_navigation
        }
    val description =
        when {
            mode == CameraMode.FREE -> R.string.map_position_show
            mode == CameraMode.CENTRED && !approximateOnly -> R.string.map_position_course_up
            mode == CameraMode.COURSE_UP -> R.string.map_position_north_up
            else -> R.string.map_position_show
        }
    FilledTonalIconButton(onClick = onClick) {
        Icon(painterResource(icon), contentDescription = stringResource(description))
    }
}

@Composable
private fun SafetyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalIconButton(onClick = onClick, modifier = modifier) {
        Icon(painterResource(R.drawable.ic_emergency), contentDescription = stringResource(R.string.safety_title))
    }
}

@Composable
private fun FullScreenButton(
    fullScreen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalIconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painterResource(if (fullScreen) R.drawable.ic_fullscreen_exit else R.drawable.ic_fullscreen),
            contentDescription =
                stringResource(
                    if (fullScreen) R.string.map_full_screen_leave else R.string.map_full_screen,
                ),
        )
    }
}

/** Drawn here rather than by MapLibre, whose compass turns the map north without telling anyone (docs/phase-6d.md § 4). */
@Composable
private fun Compass(
    bearing: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val drawable = remember(colors, density) { CompassDrawable(colors, density) }
    val description = stringResource(R.string.map_compass)
    Canvas(
        modifier
            .size(CompassDrawable.SIZE)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description }
            .rotate(-bearing.toFloat()),
    ) {
        drawIntoCanvas { canvas ->
            drawable.setBounds(0, 0, size.width.toInt(), size.height.toInt())
            drawable.draw(canvas.nativeCanvas)
        }
    }
}

private val FollowCameraSaver =
    Saver<FollowCamera, DoubleArray>(
        save = { camera ->
            doubleArrayOf(
                camera.mode.ordinal.toDouble(),
                camera.pan?.atMillis?.toDouble() ?: Double.NaN,
                camera.pan?.latitude ?: Double.NaN,
                camera.pan?.longitude ?: Double.NaN,
            )
        },
        restore = { (mode, at, latitude, longitude) ->
            FollowCamera(
                CameraMode.entries[mode.toInt()],
                at.takeUnless { it.isNaN() }?.let {
                    Pan(it.toLong(), latitude.takeUnless(Double::isNaN), longitude.takeUnless(Double::isNaN))
                },
            )
        },
    )
