package com.example.a132dash

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.session.MediaController
import android.content.Intent
import android.os.Bundle
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.example.a132dash.media.MediaSessionController
import com.example.a132dash.media.MediaSessionListenerService
import com.example.a132dash.ui.theme._132DASHTheme
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.math.roundToInt

private val Background = Color(0xFF000000)
private val Panel = Color(0xFF151D22)
private val PanelLight = Color(0xFF1B252B)
private val Accent = Color(0xFF0081E5)
private val Muted = Color(0xFF89969D)

private data class MusicAppItem(
    val packageName: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.ImageBitmap,
    val isAudioCategory: Boolean,
    val suggestedForMusic: Boolean
)

private data class SavedMapDestination(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val icon: String = "📍"
)

private data class SharedMapPlace(val latitude: Double, val longitude: Double, val suggestedName: String)

@Composable
private fun DashGlyph(name: String, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        // Icon geometry is authored in a 24x24 coordinate space; scale from
        // the top-left origin so the drawing stays centered inside its Canvas.
        scale(size.minDimension / 24f, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            val stroke = Stroke(width = 2.1f, cap = StrokeCap.Round)
            fun line(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(
                tint, androidx.compose.ui.geometry.Offset(x1, y1), androidx.compose.ui.geometry.Offset(x2, y2),
                strokeWidth = 2.1f, cap = StrokeCap.Round
            )
            when (name) {
                "home" -> {
                    drawPath(Path().apply { moveTo(3f, 11f); lineTo(12f, 4f); lineTo(21f, 11f); moveTo(5.5f, 10f); lineTo(5.5f, 20f); lineTo(18.5f, 20f); lineTo(18.5f, 10f); moveTo(10f, 20f); lineTo(10f, 14f); lineTo(14f, 14f); lineTo(14f, 20f) }, tint, style = stroke)
                }
                "music" -> {
                    drawPath(Path().apply { moveTo(10f, 17f); lineTo(10f, 5f); lineTo(20f, 3f); lineTo(20f, 15f) }, tint, style = stroke)
                    drawCircle(tint, 2.5f, androidx.compose.ui.geometry.Offset(7.5f, 18f))
                    drawCircle(tint, 2.5f, androidx.compose.ui.geometry.Offset(17.5f, 16f))
                }
                "radio" -> {
                    drawRoundRect(tint, androidx.compose.ui.geometry.Offset(3f, 7f), androidx.compose.ui.geometry.Size(18f, 14f), androidx.compose.ui.geometry.CornerRadius(3f), style = stroke)
                    line(7f, 4f, 17f, 7f)
                    drawCircle(tint, 1.5f, androidx.compose.ui.geometry.Offset(8f, 14f))
                    drawArc(tint, 300f, 120f, false, androidx.compose.ui.geometry.Offset(11f, 10f), androidx.compose.ui.geometry.Size(6f, 8f), style = Stroke(1.7f))
                }
                "apps" -> for (row in 0..1) for (col in 0..1) {
                    drawRoundRect(tint, androidx.compose.ui.geometry.Offset(4f + col * 9f, 4f + row * 9f), androidx.compose.ui.geometry.Size(7f, 7f), androidx.compose.ui.geometry.CornerRadius(1.5f), style = stroke)
                }
                "settings" -> {
                    drawCircle(tint, 7f, androidx.compose.ui.geometry.Offset(12f, 12f), style = stroke)
                    drawCircle(tint, 2.5f, androidx.compose.ui.geometry.Offset(12f, 12f), style = stroke)
                    for (angle in 0..7) {
                        val a = angle * Math.PI / 4.0
                        line((12 + 8 * kotlin.math.cos(a)).toFloat(), (12 + 8 * kotlin.math.sin(a)).toFloat(),
                            (12 + 10 * kotlin.math.cos(a)).toFloat(), (12 + 10 * kotlin.math.sin(a)).toFloat())
                    }
                }
                "map" -> drawPath(Path().apply { moveTo(3f, 6f); lineTo(9f, 3.5f); lineTo(15f, 6f); lineTo(21f, 3.5f); lineTo(21f, 18f); lineTo(15f, 20.5f); lineTo(9f, 18f); lineTo(3f, 20.5f); close(); moveTo(9f, 3.5f); lineTo(9f, 18f); moveTo(15f, 6f); lineTo(15f, 20.5f) }, tint, style = stroke)
                "play" -> drawPath(Path().apply { moveTo(8f, 5f); lineTo(19f, 12f); lineTo(8f, 19f); close() }, tint)
                "pause" -> { line(8f, 5f, 8f, 19f); line(16f, 5f, 16f, 19f) }
                "previous" -> { line(6f, 5f, 6f, 19f); drawPath(Path().apply { moveTo(19f, 5f); lineTo(9f, 12f); lineTo(19f, 19f); close() }, tint) }
                "next" -> { line(18f, 5f, 18f, 19f); drawPath(Path().apply { moveTo(5f, 5f); lineTo(15f, 12f); lineTo(5f, 19f); close() }, tint) }
                "navigate" -> drawPath(Path().apply {
                    moveTo(12f, 2.5f); lineTo(20.5f, 21f); lineTo(12f, 16.2f); lineTo(3.5f, 21f); close()
                }, tint)
                "heart" -> drawPath(Path().apply {
                    moveTo(12f, 20f); cubicTo(10f, 18f, 3f, 13f, 3f, 8.5f)
                    cubicTo(3f, 3f, 9f, 2f, 12f, 7f); cubicTo(15f, 2f, 21f, 3f, 21f, 8.5f)
                    cubicTo(21f, 13f, 14f, 18f, 12f, 20f); close()
                }, tint, style = stroke)
                "heartFilled" -> drawPath(Path().apply {
                    moveTo(12f, 20f); cubicTo(10f, 18f, 3f, 13f, 3f, 8.5f)
                    cubicTo(3f, 3f, 9f, 2f, 12f, 7f); cubicTo(15f, 2f, 21f, 3f, 21f, 8.5f)
                    cubicTo(21f, 13f, 14f, 18f, 12f, 20f); close()
                }, tint)
                "chevronDown" -> drawPath(Path().apply {
                    moveTo(6f, 9f); lineTo(12f, 15f); lineTo(18f, 9f)
                }, tint, style = stroke)
                "chevronUp" -> drawPath(Path().apply {
                    moveTo(6f, 15f); lineTo(12f, 9f); lineTo(18f, 15f)
                }, tint, style = stroke)
            }
        }
    }
}

/** Opens the system screen where the user can allow this app to see media sessions. */
private fun openNotificationAccessSettings(context: android.content.Context) {
    val intent = android.content.Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}

class MainActivity : ComponentActivity() {
    private val sharedMapPlace = mutableStateOf<SharedMapPlace?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        receiveSharedMapIntent(intent)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.statusBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        setContent {
            _132DASHTheme(dynamicColor = false, darkTheme = true) {
                Dashboard(sharedMapPlace.value) {
                    sharedMapPlace.value = null
                    setIntent(Intent(this@MainActivity, MainActivity::class.java))
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        receiveSharedMapIntent(intent)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        val preferences = getSharedPreferences("dashboard_settings", android.content.Context.MODE_PRIVATE)
        if (preferences.getBoolean("floating_return_enabled", false) && android.provider.Settings.canDrawOverlays(this)) {
            androidx.core.content.ContextCompat.startForegroundService(
                this,
                Intent(this, com.example.a132dash.FloatingDashboardService::class.java)
            )
        }
    }

    override fun onResume() {
        super.onResume()
        stopService(Intent(this, com.example.a132dash.FloatingDashboardService::class.java))
    }

    private fun receiveSharedMapIntent(intent: Intent?) {
        if (intent == null) return
        val sharedText = when (intent.action) {
            Intent.ACTION_SEND -> intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString().orEmpty()
            Intent.ACTION_VIEW -> intent.dataString.orEmpty()
            else -> return
        }
        val title = intent.getCharSequenceExtra(Intent.EXTRA_TITLE)?.toString().orEmpty()
        val directMatch = parseSharedMapPlace(sharedText, title)
        if (directMatch != null) {
            sharedMapPlace.value = directMatch
            return
        }
        val sharedUrl = Regex("https?://\\S+").find(sharedText)?.value?.trimEnd(')', ']', '.', ',')
        if (sharedUrl == null) {
            android.widget.Toast.makeText(this, "Couldn't read a location from that share", android.widget.Toast.LENGTH_LONG).show()
            return
        }
        lifecycleScope.launch {
            val resolvedText = withContext(Dispatchers.IO) { resolveSharedMapUrl(sharedUrl) }
            val resolvedPlace = parseSharedMapPlace(resolvedText, title)
            if (resolvedPlace != null) {
                sharedMapPlace.value = resolvedPlace
            } else {
                android.widget.Toast.makeText(this@MainActivity, "This map link doesn't include readable coordinates", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }
}

@Composable
private fun Dashboard(sharedPlace: SharedMapPlace?, onShareHandled: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) {
            LandscapeDashboard(sharedPlace, onShareHandled)
        } else {
            PortraitDashboard()
        }
    }
}

@Composable
private fun PortraitDashboard() {
    var carTapped by remember { mutableStateOf(false) }
    val carRotation by animateFloatAsState(
        targetValue = if (carTapped) -5f else 0f,
        animationSpec = tween(260), label = "car tilt"
    )
    val media = rememberMediaSessionController()

    Surface(modifier = Modifier.fillMaxSize(), color = Background) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("132 DASH", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("Good evening", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(Modifier.size(44.dp).background(Panel, CircleShape), contentAlignment = Alignment.Center) {
                    Text("☼", color = Accent, fontSize = 24.sp)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SpeedCard(Modifier.weight(1.15f))
                CarCard(Modifier.weight(0.85f), carRotation) { carTapped = !carTapped }
            }

            MapCard()

            PortraitPlayer(media)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction("◉", "Radio", Modifier.weight(1f))
                QuickAction("☁", "Weather", Modifier.weight(1f))
                QuickAction("⌖", "Places", Modifier.weight(1f))
            }
            Text("DRIVE SAFE  ·  KEEP YOUR EYES ON THE ROAD", color = Muted, fontSize = 10.sp, letterSpacing = 1.1.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 14.dp))
        }
    }
}

@Composable
private fun LandscapeDashboard(sharedPlace: SharedMapPlace?, onShareHandled: () -> Unit) {
    var selectedTab by remember { mutableStateOf("Drive") }
    var settingsSection by remember { mutableStateOf<String?>(null) }
    var carTapped by remember { mutableStateOf(false) }
    val media = rememberMediaSessionController()
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("dashboard_settings", android.content.Context.MODE_PRIVATE) }
    var floatingEnabled by remember(context) {
        mutableStateOf(preferences.getBoolean("floating_return_enabled", false) && android.provider.Settings.canDrawOverlays(context))
    }
    val overlayPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        val granted = android.provider.Settings.canDrawOverlays(context)
        floatingEnabled = granted
        preferences.edit().putBoolean("floating_return_enabled", granted).apply()
        if (!granted) android.widget.Toast.makeText(context, "Allow display over other apps to enable the floating button", android.widget.Toast.LENGTH_LONG).show()
    }
    val dashboardLifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    DisposableEffect(dashboardLifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                floatingEnabled = preferences.getBoolean("floating_return_enabled", false) &&
                    android.provider.Settings.canDrawOverlays(context)
            }
        }
        dashboardLifecycleOwner.lifecycle.addObserver(observer)
        onDispose { dashboardLifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var selectedMusicPackages by remember(context) {
        mutableStateOf(preferences.getStringSet("music_apps", null)?.toSet() ?: emptySet())
    }
    var pinnedPackages by remember(context) {
        mutableStateOf(preferences.getStringSet("pinned_apps", null)?.toSet() ?: emptySet())
    }
    var savedDestinations by remember(context) { mutableStateOf(readSavedDestinations(preferences)) }
    var sharedDestinationName by remember(sharedPlace) { mutableStateOf(sharedPlace?.suggestedName.orEmpty()) }
    var allMusicLaunchers by remember(context) { mutableStateOf(emptyList<MusicAppItem>()) }
    var appListLoaded by remember(context) { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        val cachedApps = withContext(Dispatchers.IO) { LauncherCatalogCache.read(context) }
        if (cachedApps.isNotEmpty()) {
            allMusicLaunchers = cachedApps
            appListLoaded = true
            if (!preferences.contains("music_apps")) {
                val suggested = cachedApps.filter { it.suggestedForMusic }.take(4).map { it.packageName }.toSet()
                selectedMusicPackages = suggested
                preferences.edit().putStringSet("music_apps", suggested).apply()
            }
        }

        val installedApps = withContext(Dispatchers.IO) { discoverMusicApps(context) }
        if (installedApps.isNotEmpty()) {
            allMusicLaunchers = installedApps
            withContext(Dispatchers.IO) { LauncherCatalogCache.write(context, installedApps) }
            if (!preferences.contains("music_apps")) {
                val suggested = installedApps.filter { it.suggestedForMusic }.take(4).map { it.packageName }.toSet()
                selectedMusicPackages = suggested
                preferences.edit().putStringSet("music_apps", suggested).apply()
            }
        }
        appListLoaded = true
    }
    val musicPage = selectedTab == "Music"
    val pageArtwork = media?.current()?.let { MediaSessionController.cover(it)?.asImageBitmap() }
    val carRotation by animateFloatAsState(if (carTapped) -5f else 0f, tween(260), label = "car tilt")

    Box(Modifier.fillMaxSize()) {
        if (musicPage && pageArtwork != null) {
            Image(
                bitmap = pageArtwork,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().blur(44.dp).graphicsLayer(scaleX = 1.18f, scaleY = 1.18f)
            )
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .72f)))
            Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = .3f), Color.Black.copy(alpha = .62f)))))
        } else if (musicPage) {
            // Some players (including podcast apps) publish no album art. Never leave the
            // transparent music page over the Activity's light window background.
            Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF17232D), Color(0xFF080B0E), Color(0xFF18202A)))))
        }

        Column(
            Modifier.fillMaxSize().background(if (musicPage) Color.Transparent else Background).padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
        Row(Modifier.fillMaxWidth().height(30.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.fillMaxWidth().height(30.dp)) {
                Image(
                    painter = painterResource(R.drawable.dash),
                    contentDescription = "132 DASH",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.align(Alignment.Center).width(126.dp).height(22.dp)
                )
                Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) {
                    Text("☁  18°", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.width(12.dp))
                    Text("8:42 PM", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        AnimatedContent(
            targetState = selectedTab to settingsSection,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = {
                val direction = when {
                    initialState.first == targetState.first && initialState.second == null && targetState.second != null -> 1
                    initialState.first == targetState.first && initialState.second != null && targetState.second == null -> -1
                    listOf("Drive", "Music", "Navigate", "Apps", "Settings").indexOf(targetState.first) >=
                        listOf("Drive", "Music", "Navigate", "Apps", "Settings").indexOf(initialState.first) -> 1
                    else -> -1
                }
                (fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { width -> direction * width / 14 }) togetherWith
                    (fadeOut(tween(150, easing = FastOutSlowInEasing)) +
                        slideOutHorizontally(tween(210, easing = FastOutSlowInEasing)) { width -> -direction * width / 14 })
            },
            label = "dashboard page transition"
        ) { (tab, section) ->
            when {
                tab == "Music" -> MusicPage(Modifier.fillMaxSize(), media,
                    allMusicLaunchers.filter { it.packageName in selectedMusicPackages })
                tab == "Settings" && section == "apps" -> MusicAppSettingsPage(
                    Modifier.fillMaxSize(),
                    apps = allMusicLaunchers,
                    selectedPackages = selectedMusicPackages,
                    pinnedPackages = pinnedPackages,
                    isLoading = !appListLoaded,
                    onToggle = { packageName ->
                        selectedMusicPackages = if (packageName in selectedMusicPackages) {
                            selectedMusicPackages - packageName
                        } else if (selectedMusicPackages.size < 4) {
                            selectedMusicPackages + packageName
                        } else {
                            android.widget.Toast.makeText(context, "You can select up to 4 apps", android.widget.Toast.LENGTH_SHORT).show()
                            selectedMusicPackages
                        }
                        preferences.edit().putStringSet("music_apps", selectedMusicPackages.toSet()).apply()
                    },
                    onTogglePin = { packageName ->
                        val updatedPins = if (packageName in pinnedPackages) pinnedPackages - packageName
                        else if (pinnedPackages.size < 6) pinnedPackages + packageName
                        else {
                            android.widget.Toast.makeText(context, "You can pin up to 6 apps", android.widget.Toast.LENGTH_SHORT).show()
                            pinnedPackages
                        }
                        pinnedPackages = updatedPins
                        preferences.edit().putStringSet("pinned_apps", updatedPins.toSet()).apply()
                    },
                    onBack = { settingsSection = null }
                )
                tab == "Settings" && section == "map" -> MapDestinationSettingsPage(
                    Modifier.fillMaxSize(),
                    destinations = savedDestinations,
                    onChange = { updated ->
                        savedDestinations = updated
                        preferences.edit().putString("map_destinations", encodeDestinations(updated)).apply()
                    },
                    onBack = { settingsSection = null }
                )
                tab == "Settings" -> SettingsHomePage(
                    Modifier.fillMaxSize(),
                    onApps = { settingsSection = "apps" },
                    onMap = { settingsSection = "map" },
                    floatingEnabled = floatingEnabled,
                    onToggleFloating = { enabled ->
                        if (!enabled) {
                            floatingEnabled = false
                            preferences.edit().putBoolean("floating_return_enabled", false).apply()
                            context.stopService(Intent(context, FloatingDashboardService::class.java))
                        } else if (android.provider.Settings.canDrawOverlays(context)) {
                            floatingEnabled = true
                            preferences.edit().putBoolean("floating_return_enabled", true).apply()
                        } else {
                            val overlayIntent = Intent(
                                android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                android.net.Uri.parse("package:${context.packageName}")
                            )
                            overlayPermissionLauncher.launch(overlayIntent)
                        }
                    }
                )
                tab == "Apps" -> AppsPage(
                    modifier = Modifier.fillMaxSize(), apps = allMusicLaunchers,
                    pinnedPackages = pinnedPackages, isLoading = !appListLoaded,
                    onLaunch = { launchMusicApp(context, it.packageName) }
                )
                tab == "Navigate" -> SavedDestinationsPage(
                    modifier = Modifier.fillMaxSize(), destinations = savedDestinations,
                    onOpenSettings = { selectedTab = "Settings"; settingsSection = "map" }
                )
                else -> Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(.85f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CompactSpeed(Modifier.weight(.72f).fillMaxWidth())
                        CompactCar(Modifier.weight(1.28f).fillMaxWidth(), carRotation) { carTapped = !carTapped }
                    }
                    LandscapeMap(Modifier.weight(1.5f).fillMaxSize())
                    LandscapePlayer(Modifier.weight(1.15f).fillMaxSize(), media) { selectedTab = "Music" }
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().height(60.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                "Drive" to "home",
                "Music" to "music",
                "Navigate" to "navigate",
                "Apps" to "apps",
                "Settings" to "settings"
            ).forEach { (label, icon) ->
                val active = selectedTab == label
                val iconScale by animateFloatAsState(
                    targetValue = if (active) 1.08f else .96f,
                    animationSpec = tween(200, easing = FastOutSlowInEasing),
                    label = "$label nav icon scale"
                )
                Column(
                    Modifier.weight(1f).fillMaxSize()
                        .background(
                            if (active) Brush.verticalGradient(listOf(Accent.copy(alpha = .3f), Accent.copy(alpha = .12f)))
                            else Brush.verticalGradient(listOf(Color.White.copy(alpha = .09f), Color.White.copy(alpha = .045f))),
                            RoundedCornerShape(18.dp)
                        )
                        .border(1.dp, if (active) Accent.copy(alpha = .5f) else Color.White.copy(alpha = .1f), RoundedCornerShape(18.dp))
                        .clickable {
                            selectedTab = label
                            if (label == "Settings") settingsSection = null
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
                ) {
                    DashGlyph(icon, if (active) Color(0xFF66B6FF) else Color.White.copy(alpha = .78f),
                        Modifier.size(24.dp).graphicsLayer { scaleX = iconScale; scaleY = iconScale })
                    Text(label, color = if (active) Color.White else Color(0xFFC2CBD1), fontSize = 11.sp, lineHeight = 13.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
        if (sharedPlace != null) {
            AlertDialog(
                onDismissRequest = onShareHandled,
                title = { Text("Save destination") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${sharedPlace.latitude}, ${sharedPlace.longitude}", color = Muted, fontSize = 12.sp)
                        OutlinedTextField(
                            value = sharedDestinationName,
                            onValueChange = { sharedDestinationName = it },
                            singleLine = true,
                            label = { Text("Destination name") }
                        )
                    }
                },
                confirmButton = {
                    TextButton(enabled = sharedDestinationName.isNotBlank(), onClick = {
                        val added = SavedMapDestination(
                            id = System.currentTimeMillis().toString(),
                            name = sharedDestinationName.trim(),
                            latitude = sharedPlace.latitude,
                            longitude = sharedPlace.longitude
                        )
                        savedDestinations = savedDestinations + added
                        preferences.edit().putString("map_destinations", encodeDestinations(savedDestinations)).apply()
                        selectedTab = "Navigate"
                        onShareHandled()
                    }) { Text("SAVE") }
                },
                dismissButton = { TextButton(onClick = onShareHandled) { Text("CANCEL") } }
            )
        }
    }
    }
}

@Composable
private fun MusicPage(modifier: Modifier = Modifier, media: MediaSessionController?, apps: List<MusicAppItem>) {
    val context = LocalContext.current
    val active = media?.current()
    val hasAccess = MediaSessionListenerService.isGranted(context)
    val title = MediaSessionController.title(active).ifBlank {
        if (hasAccess) "Nothing playing" else "Allow media access"
    }
    val artist = MediaSessionController.artist(active)
    val playing = MediaSessionController.isPlaying(active)
    val liked = media?.liked() == true
    var playbackPosition by remember(active?.sessionToken) {
        mutableLongStateOf(MediaSessionController.position(active))
    }
    val duration = MediaSessionController.duration(active).coerceAtLeast(0L)
    val cover = MediaSessionController.cover(active)?.asImageBitmap()
    val appIcon = MediaSessionController.appIcon(context, active)?.asImageBitmap()
    val shape = RoundedCornerShape(24.dp)
    var appsExpanded by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(active?.sessionToken, title, duration, playing) {
        if (!playing) playbackPosition = MediaSessionController.position(active)
        while (playing) {
            playbackPosition = MediaSessionController.position(active)
            delay(500L)
        }
    }

    BoxWithConstraints(modifier) {
        val appsBarHeight = 52.dp
        val artSize = (maxHeight - (if (appsExpanded) appsBarHeight else 0.dp) - 52.dp)
            .coerceAtLeast(0.dp).coerceAtMost(maxWidth * .42f)

        if (appsExpanded) {
            MusicAppsBar(
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(horizontal = 16.dp).height(appsBarHeight),
                apps = apps,
                activePackage = active?.packageName,
                expanded = true,
                onToggle = { appsExpanded = false },
                onSelect = { app ->
                    launchMusicApp(context, app.packageName)
                    appsExpanded = false
                }
            )
        }

        Row(
            Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp,
                top = if (appsExpanded) appsBarHeight + 8.dp else 8.dp, bottom = 8.dp)
                .background(Color.White.copy(alpha = .085f), shape)
                .border(1.dp, Color.White.copy(alpha = .18f), shape)
                .clip(shape)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Explicit 1:1 bounds keep album artwork square on every landscape screen size.
            Box(
                Modifier.size(artSize).clip(RoundedCornerShape(19.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF263749), Color(0xFF16212A))))
                    .border(1.dp, Color.White.copy(alpha = .18f), RoundedCornerShape(19.dp))
            ) {
                if (cover != null) {
                    Image(cover, contentDescription = "Album cover for $title", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        DashGlyph("music", Color.White.copy(alpha = .8f), Modifier.size(58.dp))
                        Text("NO ARTWORK", color = Color.White.copy(alpha = .55f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    }
                }
            }

            Column(Modifier.weight(1f).fillMaxHeight().padding(vertical = 6.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(title, color = Color.White, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(8.dp))
                        Text(artist.ifBlank { MediaSessionController.appLabel(context, active) ?: "Choose music from a supported app" },
                            color = Color.White.copy(alpha = .72f), fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Row(
                        Modifier.padding(start = 12.dp).height(46.dp)
                            .background(Color.White.copy(alpha = .1f), RoundedCornerShape(14.dp))
                            .border(1.dp, Color.White.copy(alpha = .2f), RoundedCornerShape(14.dp))
                            .clickable { appsExpanded = !appsExpanded }
                            .padding(start = 7.dp, end = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (appIcon != null) {
                            Image(appIcon, contentDescription = "Show music apps", contentScale = ContentScale.Fit,
                                modifier = Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)))
                        } else {
                            DashGlyph("apps", Color.White.copy(alpha = .86f), Modifier.size(27.dp))
                        }
                        Box(Modifier.size(19.dp).background(Color.White.copy(alpha = .14f), CircleShape), contentAlignment = Alignment.Center) {
                            DashGlyph(if (appsExpanded) "chevronUp" else "chevronDown", Color.White, Modifier.size(14.dp))
                        }
                    }
                }

                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MusicSeekBar(
                        positionMs = playbackPosition,
                        durationMs = duration,
                        enabled = media?.canSeek() == true,
                        onSeek = { target ->
                            playbackPosition = target
                            media?.seekTo(target)
                        }
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    GlassControl("previous", { media?.previous() }, Modifier.weight(1f), height = 64.dp, iconSize = 32.dp)
                    Box(
                        Modifier.weight(1.35f).height(70.dp).background(Color.White.copy(alpha = .92f), RoundedCornerShape(20.dp))
                            .clickable { if (hasAccess) media?.playPause() else openNotificationAccessSettings(context) },
                        contentAlignment = Alignment.Center
                    ) {
                        DashGlyph(if (playing) "pause" else "play", Color(0xFF101820), Modifier.size(34.dp))
                    }
                    GlassControl("next", { media?.next() }, Modifier.weight(1f), height = 64.dp, iconSize = 32.dp)
                    Box(
                        Modifier.size(58.dp).background(
                            if (liked) Accent.copy(alpha = .24f) else Color.White.copy(alpha = .12f), RoundedCornerShape(18.dp)
                        ).border(1.dp, Color.White.copy(alpha = .18f), RoundedCornerShape(18.dp))
                            .clickable(enabled = media?.canLike() == true) {
                                media?.toggleLike()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        DashGlyph(if (liked) "heartFilled" else "heart",
                            if (media?.canLike() == true) Color.White else Color.White.copy(alpha = .32f), Modifier.size(28.dp))
                    }
                    }
                }
            }
        }
    }
}

@Composable
private fun MusicAppsBar(
    modifier: Modifier,
    apps: List<MusicAppItem>,
    activePackage: String?,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSelect: (MusicAppItem) -> Unit
) {
    val visibleApps = apps.take(4)

    Row(
        modifier.background(Color.Black.copy(alpha = .22f), RoundedCornerShape(18.dp))
            .border(1.dp, Color.White.copy(alpha = .13f), RoundedCornerShape(18.dp))
            .clickable(enabled = !expanded, onClick = onToggle)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(if (expanded) "MUSIC APPS" else "APPS  ▾", color = Color.White.copy(alpha = .72f), fontSize = 10.sp,
            fontWeight = FontWeight.Bold, letterSpacing = .7.sp,
            modifier = Modifier.clickable(onClick = onToggle).padding(horizontal = 5.dp))
        if (expanded && visibleApps.isEmpty()) {
            Text("Choose apps in Settings", color = Color.White.copy(alpha = .68f), fontSize = 11.sp)
        } else if (expanded) {
            visibleApps.forEach { app ->
                MusicAppChip(app, selected = app.packageName == activePackage) { onSelect(app) }
            }
        }
    }
}

@Composable
private fun MusicAppChip(app: MusicAppItem, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.height(38.dp).widthIn(max = 96.dp).background(
            if (selected) Color.White.copy(alpha = .2f) else Color.White.copy(alpha = .08f), RoundedCornerShape(12.dp)
        ).border(1.dp, Color.White.copy(alpha = if (selected) .26f else .1f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick).padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Image(app.icon, contentDescription = null, modifier = Modifier.size(23.dp).clip(RoundedCornerShape(6.dp)))
        Text(app.label, color = Color.White, fontSize = 10.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AppsPage(
    modifier: Modifier,
    apps: List<MusicAppItem>,
    pinnedPackages: Set<String>,
    isLoading: Boolean,
    onLaunch: (MusicAppItem) -> Unit
) {
    val pinned = apps.filter { it.packageName in pinnedPackages }
    val orderedApps = pinned + apps.filterNot { it.packageName in pinnedPackages }

    when {
        isLoading -> Box(modifier, contentAlignment = Alignment.Center) {
            Text("Loading apps…", color = Color.White.copy(alpha = .7f), fontSize = 14.sp)
        }
        apps.isEmpty() -> Box(modifier, contentAlignment = Alignment.Center) {
            Text("No launchable apps found", color = Color.White.copy(alpha = .7f), fontSize = 14.sp)
        }
        else -> LazyVerticalGrid(
            columns = GridCells.Fixed(6),
            modifier = modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            gridItems(orderedApps, key = { it.packageName }) { app ->
                AppTile(app, onLaunch)
            }
        }
    }
}

@Composable
private fun AppTile(app: MusicAppItem, onLaunch: (MusicAppItem) -> Unit) {
    Column(
        Modifier.fillMaxWidth().height(108.dp).clickable { onLaunch(app) }.padding(horizontal = 4.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Image(app.icon, contentDescription = app.label, contentScale = ContentScale.Fit,
            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(15.dp)))
        Text(app.label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium,
            maxLines = 2, lineHeight = 13.sp, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SettingsHomePage(
    modifier: Modifier,
    onApps: () -> Unit,
    onMap: () -> Unit,
    floatingEnabled: Boolean,
    onToggleFloating: (Boolean) -> Unit
) {
    Column(
        modifier.padding(horizontal = 18.dp, vertical = 8.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("SETTINGS", color = Color(0xFF9BCBFF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Row(
            Modifier.fillMaxWidth().height(82.dp)
                .background(Brush.horizontalGradient(listOf(Color(0xFF182630), Color(0xFF111820))), RoundedCornerShape(20.dp))
                .border(1.dp, if (floatingEnabled) Accent.copy(alpha = .38f) else Color.White.copy(alpha = .13f), RoundedCornerShape(20.dp))
                .clickable { onToggleFloating(!floatingEnabled) }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                Modifier.size(42.dp).background(Accent.copy(alpha = .2f), CircleShape)
                    .border(1.dp, Accent.copy(alpha = .35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("132", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Return to 132 DASH", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Show a movable button over other apps. Tap it to come back.",
                    color = Muted, fontSize = 10.sp, lineHeight = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Switch(checked = floatingEnabled, onCheckedChange = onToggleFloating, modifier = Modifier.scale(.85f))
        }
        SettingsOptionCard("Apps", "Choose music players and pin apps", "apps", onApps)
        SettingsOptionCard("Map destinations", "Add, edit or remove saved places", "map", onMap)
    }
}

@Composable
private fun SettingsOptionCard(title: String, subtitle: String, icon: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(82.dp)
            .background(Color.White.copy(alpha = .085f), RoundedCornerShape(18.dp))
            .border(1.dp, Color.White.copy(alpha = .14f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DashGlyph(icon, Accent, Modifier.size(28.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
        Text("›", color = Color.White.copy(alpha = .65f), fontSize = 26.sp)
    }
}

@Composable
private fun SavedDestinationsPage(
    modifier: Modifier,
    destinations: List<SavedMapDestination>,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    var pendingDestination by remember { mutableStateOf<SavedMapDestination?>(null) }
    val locationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val destination = pendingDestination
        pendingDestination = null
        if (result[Manifest.permission.ACCESS_FINE_LOCATION] == true || result[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            destination?.let { openDestinationInNeshan(context, it) }
        } else {
            android.widget.Toast.makeText(context, "Location permission is needed to start routing", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    fun navigate(destination: SavedMapDestination) {
        val hasLocationPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasLocationPermission) {
            openDestinationInNeshan(context, destination)
        } else {
            pendingDestination = destination
            locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    Column(modifier.padding(horizontal = 18.dp, vertical = 0.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.fillMaxWidth().height(32.dp), contentAlignment = Alignment.Center) {
            Text("Where to?", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }
        if (destinations.isEmpty()) {
            Column(
                Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(Modifier.size(72.dp).background(Accent.copy(alpha = .15f), RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
                    DashGlyph("map", Accent, Modifier.size(36.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text("Your favorite places live here", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Add home, work or any destination", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(3.dp))
                Text("ADD YOUR FIRST PLACE  +", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onOpenSettings).padding(10.dp))
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                gridItems(destinations, key = { it.id }) { destination ->
                    DestinationTile(destination) { navigate(destination) }
                }
            }
        }
    }
}

@Composable
private fun DestinationTile(destination: SavedMapDestination, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().height(138.dp)
            .background(Brush.linearGradient(listOf(Color(0xFF1B2A35), Color(0xFF10161C))), RoundedCornerShape(22.dp))
            .border(1.dp, Color.White.copy(alpha = .14f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick).padding(13.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Box(
                Modifier.size(52.dp).background(Accent.copy(alpha = .2f), RoundedCornerShape(17.dp))
                    .border(1.dp, Accent.copy(alpha = .22f), RoundedCornerShape(17.dp)),
                contentAlignment = Alignment.Center
            ) { Text(destination.icon, fontSize = 27.sp) }
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(36.dp).background(Color.White.copy(alpha = .09f), CircleShape), contentAlignment = Alignment.Center) {
                DashGlyph("navigate", Accent, Modifier.size(19.dp))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(destination.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${destination.latitude}, ${destination.longitude}", color = Muted, fontSize = 9.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun MapDestinationSettingsPage(
    modifier: Modifier,
    destinations: List<SavedMapDestination>,
    onChange: (List<SavedMapDestination>) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var latitudeText by remember { mutableStateOf("") }
    var longitudeText by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("📍") }
    var editingId by remember { mutableStateOf<String?>(null) }
    val latitude = latitudeText.toDoubleOrNull()
    val longitude = longitudeText.toDoubleOrNull()
    val valid = name.isNotBlank() && latitude != null && latitude in -90.0..90.0 &&
        longitude != null && longitude in -180.0..180.0

    Column(
        modifier.background(Color.White.copy(alpha = .075f), RoundedCornerShape(24.dp))
            .border(1.dp, Color.White.copy(alpha = .14f), RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("‹ SETTINGS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = onBack).padding(end = 12.dp))
            Column(Modifier.weight(1f)) {
                Text("MAP DESTINATIONS", color = Color(0xFF9BCBFF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Save places for one-tap routing", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(name, { name = it }, Modifier.weight(1.35f), singleLine = true, label = { Text("Name") })
            OutlinedTextField(latitudeText, { latitudeText = it }, Modifier.weight(1f), singleLine = true,
                label = { Text("Latitude") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(longitudeText, { longitudeText = it }, Modifier.weight(1f), singleLine = true,
                label = { Text("Longitude") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            Button(
                onClick = {
                    val lat = latitude ?: return@Button
                    val lon = longitude ?: return@Button
                    val (fixedLat, fixedLon) = normalizeIranCoordinateOrder(lat, lon)
                    val updated = if (editingId == null) {
                        destinations + SavedMapDestination(System.currentTimeMillis().toString(), name.trim(), fixedLat, fixedLon, selectedIcon)
                    } else {
                        destinations.map { if (it.id == editingId) it.copy(name = name.trim(), latitude = fixedLat, longitude = fixedLon, icon = selectedIcon) else it }
                    }
                    onChange(updated)
                    name = ""; latitudeText = ""; longitudeText = ""; selectedIcon = "📍"; editingId = null
                },
                enabled = valid
            ) { Text(if (editingId == null) "ADD" else "SAVE") }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("ICON", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("📍", "🏠", "💼", "⭐", "☕", "⛽", "🅿️", "🍽️", "🛒", "🏥", "✈️", "🏋️", "🎓").forEach { icon ->
                    Box(
                        Modifier.size(40.dp)
                            .background(if (selectedIcon == icon) Accent.copy(alpha = .26f) else Color.Black.copy(alpha = .16f), RoundedCornerShape(13.dp))
                            .border(1.dp, if (selectedIcon == icon) Accent else Color.White.copy(alpha = .12f), RoundedCornerShape(13.dp))
                            .clickable { selectedIcon = icon },
                        contentAlignment = Alignment.Center
                    ) { Text(icon, fontSize = 21.sp) }
                }
            }
        }
        if (destinations.isEmpty()) {
            Text("Example coordinates: 35.6892, 51.3890", color = Muted, fontSize = 11.sp)
        } else {
            Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                destinations.forEach { destination ->
                    Row(
                        Modifier.fillMaxWidth().background(Color.Black.copy(alpha = .16f), RoundedCornerShape(13.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(destination.icon, fontSize = 22.sp, modifier = Modifier.padding(end = 10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(destination.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text("${destination.latitude}, ${destination.longitude}", color = Muted, fontSize = 10.sp)
                        }
                        Text("EDIT", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                editingId = destination.id
                                name = destination.name
                                latitudeText = destination.latitude.toString()
                                longitudeText = destination.longitude.toString()
                                selectedIcon = destination.icon
                            }.padding(10.dp))
                        Text("DELETE", color = Color(0xFFFF6B60), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                onChange(destinations.filterNot { it.id == destination.id })
                                if (editingId == destination.id) {
                                    editingId = null; name = ""; latitudeText = ""; longitudeText = ""; selectedIcon = "📍"
                                }
                            }.padding(10.dp))
                    }
                }
            }
        }
    }
}

private fun readSavedDestinations(preferences: android.content.SharedPreferences): List<SavedMapDestination> = runCatching {
    val stored = preferences.getString("map_destinations", null) ?: return emptyList()
    val array = JSONArray(stored)
    buildList {
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val latitude = item.optDouble("latitude", Double.NaN)
            val longitude = item.optDouble("longitude", Double.NaN)
            if (!latitude.isFinite() || !longitude.isFinite()) continue
            val (fixedLatitude, fixedLongitude) = normalizeIranCoordinateOrder(latitude, longitude)
            add(
                SavedMapDestination(
                    id = item.optString("id", index.toString()),
                    name = item.optString("name", "Saved place"),
                    latitude = fixedLatitude,
                    longitude = fixedLongitude,
                    icon = item.optString("icon", "📍")
                )
            )
        }
    }
}.getOrDefault(emptyList())

private fun parseSharedMapPlace(sharedText: String, sharedTitle: String): SharedMapPlace? {
    val urls = Regex("https?://[^\\s<>]+").findAll(sharedText)
        .map { it.value.trimEnd(')', ']', '.', ',') }.toList()
    val candidates = urls + sharedText

    fun validPlace(latitude: Double?, longitude: Double?): Pair<Double, Double>? {
        if (latitude == null || longitude == null) return null
        if (!latitude.isFinite() || !longitude.isFinite()) return null
        if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0) return null
        return normalizeIranCoordinateOrder(latitude, longitude)
    }

    fun pairIn(value: String?): Pair<Double, Double>? {
        if (value == null) return null
        val match = Regex("(-?\\d{1,2}(?:\\.\\d+)?)\\s*,\\s*(-?\\d{1,3}(?:\\.\\d+)?)").find(value) ?: return null
        return validPlace(match.groupValues[1].toDoubleOrNull(), match.groupValues[2].toDoubleOrNull())
    }

    for (candidate in candidates) {
        val uri = runCatching { android.net.Uri.parse(candidate) }.getOrNull()
        if (uri != null) {
            val lat = uri.getQueryParameter("lat") ?: uri.getQueryParameter("latitude")
            val lon = uri.getQueryParameter("lng") ?: uri.getQueryParameter("lon") ?: uri.getQueryParameter("longitude")
            validPlace(lat?.toDoubleOrNull(), lon?.toDoubleOrNull())?.let { point ->
                val label = sharedTitle.ifBlank { sharedText.substringBefore("http").trim() }
                return SharedMapPlace(point.first, point.second, label)
            }
            listOf("destination", "daddr", "q", "ll", "query", "center", "origin").forEach { key ->
                pairIn(uri.getQueryParameter(key))?.let { point ->
                    val label = sharedTitle.ifBlank { sharedText.substringBefore("http").trim() }
                    return SharedMapPlace(point.first, point.second, label)
                }
            }
        }

        val googlePlace = Regex("!3d(-?\\d+(?:\\.\\d+)?)!4d(-?\\d+(?:\\.\\d+)?)").find(candidate)
        val atCoordinate = Regex("@(-?\\d+(?:\\.\\d+)?),(-?\\d+(?:\\.\\d+)?)").find(candidate)
        val point = googlePlace?.let { validPlace(it.groupValues[1].toDoubleOrNull(), it.groupValues[2].toDoubleOrNull()) }
            ?: atCoordinate?.let { validPlace(it.groupValues[1].toDoubleOrNull(), it.groupValues[2].toDoubleOrNull()) }
            ?: pairIn(candidate)
        if (point != null) {
            val label = sharedTitle.ifBlank { sharedText.substringBefore("http").trim() }
            return SharedMapPlace(point.first, point.second, label)
        }
    }
    return null
}

/** Map shares sometimes provide longitude,latitude. Recognize that order for Iranian coordinates. */
private fun normalizeIranCoordinateOrder(latitude: Double, longitude: Double): Pair<Double, Double> =
    if (latitude in 44.0..64.0 && longitude in 24.0..40.0) longitude to latitude else latitude to longitude

private fun resolveSharedMapUrl(url: String): String = runCatching {
    val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
    connection.instanceFollowRedirects = true
    connection.connectTimeout = 5_000
    connection.readTimeout = 5_000
    connection.setRequestProperty("User-Agent", "132DASH/1.0 (Android map share import)")
    try {
        val responseUrl = connection.url.toString()
        val content = runCatching { connection.inputStream.bufferedReader().use { it.readText().take(256_000) } }.getOrDefault("")
        "$responseUrl\n$content"
    } finally {
        connection.disconnect()
    }
}.getOrDefault(url)

private fun encodeDestinations(destinations: List<SavedMapDestination>): String = JSONArray().also { array ->
    destinations.forEach { destination ->
        array.put(
            JSONObject().put("id", destination.id).put("name", destination.name)
                .put("latitude", destination.latitude).put("longitude", destination.longitude).put("icon", destination.icon)
        )
    }
}.toString()

@Suppress("MissingPermission")
private fun openDestinationInNeshan(context: android.content.Context, destination: SavedMapDestination) {
    val (destinationLatitude, destinationLongitude) = normalizeIranCoordinateOrder(destination.latitude, destination.longitude)
    val locationManager = context.getSystemService(android.content.Context.LOCATION_SERVICE) as LocationManager
    val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val providers = runCatching {
        listOfNotNull(
            if (fineGranted && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) LocationManager.GPS_PROVIDER else null,
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) LocationManager.NETWORK_PROVIDER else null
        )
    }.getOrDefault(emptyList())

    val lastKnown = providers.mapNotNull { provider -> runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull() }
        .maxByOrNull { it.time }

    fun openRoute(location: Location?) {
        val destinationCoordinates = "$destinationLatitude,$destinationLongitude"
        val url = if (location != null) {
            "https://nshn.ir?origin=${location.latitude},${location.longitude}&destination=$destinationCoordinates&vehicle=d"
        } else {
            android.widget.Toast.makeText(context, "Current location unavailable; opening destination", android.widget.Toast.LENGTH_SHORT).show()
            "https://nshn.ir/?lat=$destinationLatitude&lng=$destinationLongitude"
        }
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))) }
            .onFailure {
                android.widget.Toast.makeText(context, "Could not open Neshan", android.widget.Toast.LENGTH_SHORT).show()
            }
    }

    val currentTime = System.currentTimeMillis()
    val recentLocation = lastKnown?.takeIf {
        currentTime - it.time in 0L..(2 * 60 * 1000L) && (!it.hasAccuracy() || it.accuracy <= 500f)
    }
    if (recentLocation != null) {
        openRoute(recentLocation)
    } else {
        val provider = providers.firstOrNull()
        if (provider == null) {
            openRoute(null)
        } else {
            runCatching {
                locationManager.getCurrentLocation(provider, null, context.mainExecutor) { location -> openRoute(location) }
            }.onFailure { openRoute(null) }
        }
    }
}

@Composable
private fun MusicAppSettingsPage(
    modifier: Modifier = Modifier,
    apps: List<MusicAppItem>,
    selectedPackages: Set<String>,
    pinnedPackages: Set<String>,
    isLoading: Boolean,
    onToggle: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter { it.label.contains(query, ignoreCase = true) }
    }
    val shape = RoundedCornerShape(24.dp)

    Column(
        modifier.background(Color.White.copy(alpha = .085f), shape)
            .border(1.dp, Color.White.copy(alpha = .16f), shape).clip(shape).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("‹ SETTINGS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = onBack).padding(end = 12.dp))
            Column(Modifier.weight(1f)) {
                Text("APP SETTINGS", color = Color(0xFF9BCBFF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Spacer(Modifier.height(4.dp))
                Text("Choose music players and pin apps to the top row", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
            Text("${selectedPackages.size} selected", color = Color.White.copy(alpha = .68f), fontSize = 12.sp)
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Find an installed app") }
        )
        if (isLoading) {
            Text("Loading installed apps…", color = Color.White.copy(alpha = .7f), fontSize = 14.sp)
        } else if (filtered.isEmpty()) {
            Text("No launchable apps found", color = Color.White.copy(alpha = .65f), fontSize = 14.sp)
        } else {
            LazyColumn(
                Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(if (app.packageName in selectedPackages) Color.White.copy(alpha = .07f) else Color.Transparent)
                            .clickable { onToggle(app.packageName) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(app.icon, contentDescription = null, modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)))
                        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(app.label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (app.isAudioCategory) Text("Audio app", color = Muted, fontSize = 10.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (app.packageName in pinnedPackages) "PINNED" else "PIN",
                                color = if (app.packageName in pinnedPackages) Accent else Muted,
                                fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { onTogglePin(app.packageName) }.padding(horizontal = 8.dp, vertical = 4.dp))
                            Text("MUSIC", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Checkbox(checked = app.packageName in selectedPackages, onCheckedChange = { onToggle(app.packageName) })
                        }
                    }
                }
            }
        }
    }
}

private fun discoverMusicApps(context: android.content.Context): List<MusicAppItem> {
    val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    @Suppress("DEPRECATION")
    val launchables = runCatching { context.packageManager.queryIntentActivities(launcherIntent, 0) }.getOrDefault(emptyList())
    val suggestedWords = listOf("music", "spotify", "deezer", "tidal", "soundcloud", "podcast", "castbox", "vlc", "aimp", "poweramp", "foobar")

    return launchables.distinctBy { it.activityInfo?.applicationInfo?.packageName }.mapNotNull { resolved ->
        val appInfo = resolved.activityInfo?.applicationInfo ?: return@mapNotNull null
        val label = runCatching { resolved.loadLabel(context.packageManager).toString() }.getOrDefault("")
        val searchableName = (label + " " + appInfo.packageName).lowercase()
        val audioCategory = appInfo.category == android.content.pm.ApplicationInfo.CATEGORY_AUDIO
        val icon = runCatching { resolved.loadIcon(context.packageManager).toBitmap(72, 72).asImageBitmap() }.getOrNull()
            ?: return@mapNotNull null
        MusicAppItem(appInfo.packageName, label.ifBlank { appInfo.packageName }, icon, audioCategory,
            suggestedWords.any(searchableName::contains))
    }.distinctBy { it.packageName }
        .sortedWith(compareByDescending<MusicAppItem> { it.isAudioCategory }.thenBy { it.label.lowercase() })
}

/** Persistent app/icon snapshot so Apps and Settings can render before PackageManager refresh finishes. */
private object LauncherCatalogCache {
    private const val INDEX_FILE = "launcher_catalog.json"
    private const val ICON_DIRECTORY = "launcher_catalog_icons"

    fun read(context: android.content.Context): List<MusicAppItem> = runCatching {
        val indexFile = File(context.filesDir, INDEX_FILE)
        if (!indexFile.isFile) return emptyList()
        val iconDirectory = File(context.filesDir, ICON_DIRECTORY)
        val entries = JSONArray(indexFile.readText())
        buildList {
            for (index in 0 until entries.length()) {
                val entry = entries.optJSONObject(index) ?: continue
                val packageName = entry.optString("package")
                val bitmapFile = File(iconDirectory, "${packageName}.png")
                if (packageName.isBlank() || !bitmapFile.isFile) continue
                val bitmap = BitmapFactory.decodeFile(bitmapFile.absolutePath) ?: continue
                add(
                    MusicAppItem(
                        packageName = packageName,
                        label = entry.optString("label", packageName),
                        icon = bitmap.asImageBitmap(),
                        isAudioCategory = entry.optBoolean("audio"),
                        suggestedForMusic = entry.optBoolean("music")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    fun write(context: android.content.Context, apps: List<MusicAppItem>) {
        runCatching {
            val iconDirectory = File(context.filesDir, ICON_DIRECTORY).apply { mkdirs() }
            val entries = JSONArray()
            apps.forEach { app ->
                val bitmapFile = File(iconDirectory, "${app.packageName}.png")
                if (!bitmapFile.isFile) {
                    runCatching {
                        bitmapFile.outputStream().use { output ->
                            app.icon.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, output)
                        }
                    }
                }
                entries.put(
                    JSONObject().put("package", app.packageName).put("label", app.label)
                        .put("audio", app.isAudioCategory).put("music", app.suggestedForMusic)
                )
            }
            val indexFile = File(context.filesDir, INDEX_FILE)
            val temporaryFile = File(context.filesDir, "$INDEX_FILE.tmp")
            temporaryFile.writeText(entries.toString())
            if (!temporaryFile.renameTo(indexFile)) indexFile.writeText(entries.toString())
        }
    }
}

private fun launchMusicApp(context: android.content.Context, packageName: String) {
    val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return
    runCatching { context.startActivity(intent) }
}

/** Owns the [MediaSessionController] for as long as the dashboard is on screen and re-renders on media changes. */
@Composable
private fun rememberMediaSessionController(): MediaSessionController? {
    val context = LocalContext.current
    val holder = remember { MediaSessionController.Holder() }
    val controller = remember(context) { MediaSessionController(context.applicationContext, holder) }

    DisposableEffect(controller) {
        controller.start()
        onDispose { controller.release() }
    }

    // Notification access is granted outside the app, so re-check and refresh whenever we come back.
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) controller.start()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    return controller
}

@Composable
private fun CompactSpeed(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    val gps = rememberGpsSpeed()
    Column(modifier.background(Color(0xFF172027).copy(alpha = .88f), shape)
        .border(1.dp, Color.White.copy(alpha = .12f), shape).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center) {
        Text("GPS  ·  KM/H", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(gps.speedKmh?.toString() ?: "--", color = speedColor(gps.speedKmh), fontSize = 38.sp, lineHeight = 40.sp, fontWeight = FontWeight.Light)
            Text(" km/h", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(bottom = 5.dp, start = 3.dp))
        }
        Text(gps.status, color = Muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = if (gps.hasPermission) Modifier else Modifier.clickable(onClick = gps.requestPermission))
    }
}

private data class GpsSpeedState(
    val speedKmh: Int?,
    val hasPermission: Boolean,
    val status: String,
    val requestPermission: () -> Unit
)

@Composable
private fun rememberGpsSpeed(): GpsSpeedState {
    val context = LocalContext.current
    val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    var hasPermission by remember { mutableStateOf(fineGranted || coarseGranted) }
    var speedKmh by remember { mutableStateOf<Int?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        hasPermission = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }
    val requestPermission = {
        permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    DisposableEffect(hasPermission) {
        if (!hasPermission) {
            speedKmh = null
            onDispose { }
        } else {
            val locationManager = context.getSystemService(android.content.Context.LOCATION_SERVICE) as LocationManager
            val provider = runCatching {
                when {
                    locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                    locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                    else -> null
                }
            }.getOrNull()
            var previousLocation: Location? = null
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    val previous = previousLocation
                    val currentIsAccurate = !location.hasAccuracy() || location.accuracy <= 75f
                    val previousIsAccurate = previous == null || !previous.hasAccuracy() || previous.accuracy <= 75f
                    val metersPerSecond = when {
                        location.hasSpeed() -> location.speed
                        currentIsAccurate && previousIsAccurate && previous != null &&
                            location.elapsedRealtimeNanos > previous.elapsedRealtimeNanos -> {
                            val seconds = (location.elapsedRealtimeNanos - previous.elapsedRealtimeNanos) / 1_000_000_000f
                            location.distanceTo(previous) / seconds
                        }
                        else -> 0f
                    }
                    val kmh = (metersPerSecond * 3.6f).coerceAtLeast(0f)
                    speedKmh = if (kmh < 2f) 0 else kmh.roundToInt()
                    previousLocation = Location(location)
                }
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) {
                    speedKmh = null
                }
                @Deprecated("Deprecated in Android")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            }
            if (provider != null) {
                runCatching { locationManager.requestLocationUpdates(provider, 500L, 0f, listener, Looper.getMainLooper()) }
            }
            onDispose { runCatching { locationManager.removeUpdates(listener) } }
        }
    }

    val status = when {
        !hasPermission -> "Tap to allow location"
        speedKmh == null -> "Waiting for GPS signal"
        else -> "GPS signal active"
    }
    return GpsSpeedState(speedKmh, hasPermission, status, requestPermission)
}

private fun speedColor(speedKmh: Int?): Color = when {
    speedKmh == null -> Color.White
    speedKmh > 120 -> Color(0xFFFF453A)
    speedKmh > 80 -> Color(0xFFFFD60A)
    else -> Color.White
}

@Composable
private fun CompactCar(modifier: Modifier = Modifier, rotation: Float, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(modifier.background(Color(0xFF172027).copy(alpha = .88f), shape)
        .border(1.dp, Color.White.copy(alpha = .12f), shape).clickable(onClick = onClick).padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("YOUR RIDE", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
            Spacer(Modifier.weight(1f)); Text("✦", color = Accent, fontSize = 12.sp)
        }
        Text("🚘", fontSize = 38.sp, modifier = Modifier.rotate(rotation))
        Text("Tap for a little joy", color = Muted, fontSize = 9.sp)
    }
}

@Composable
private fun LandscapeMap(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    Box(modifier.background(Color(0xFF172027).copy(alpha = .88f), shape)
        .border(1.dp, Color.White.copy(alpha = .12f), shape).clip(shape)) {
        Canvas(Modifier.fillMaxSize()) {
            val street = Color(0xFF344149)
            for (i in 1..4) {
                val x = size.width * i / 5f
                drawLine(street, androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Offset(x - size.width * .16f, size.height), 2.dp.toPx())
            }
            for (i in 1..3) {
                val y = size.height * i / 4f
                drawLine(street, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y - size.height * .12f), 2.dp.toPx())
            }
            val route = Path().apply {
                moveTo(size.width * .12f, size.height * .82f)
                cubicTo(size.width * .32f, size.height * .8f, size.width * .28f, size.height * .25f, size.width * .57f, size.height * .42f)
                cubicTo(size.width * .75f, size.height * .52f, size.width * .77f, size.height * .75f, size.width * .9f, size.height * .2f)
            }
            drawPath(route, Accent, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        }
        Row(Modifier.align(Alignment.TopStart).padding(12.dp).background(Background.copy(alpha = .88f), RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically) {
            DashGlyph("map", Accent, Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Where to?", color = Color.White, fontSize = 11.sp)
        }
        Box(Modifier.align(Alignment.Center).size(30.dp).background(Accent, CircleShape), contentAlignment = Alignment.Center) {
            Text("▲", color = Background, fontSize = 14.sp)
        }
        Box(Modifier.align(Alignment.BottomEnd).padding(10.dp).background(Background.copy(alpha = .86f), RoundedCornerShape(12.dp)).clickable { }.padding(horizontal = 11.dp, vertical = 8.dp)) {
            Text("Open map  ↗", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        }
    }
}

/** Minimal transport for the widget: previous, play/pause, next. Track list and seeking live on the Music page. */
@Composable
private fun LandscapePlayer(modifier: Modifier = Modifier, media: MediaSessionController?, onOpenMusic: () -> Unit) {
    val context = LocalContext.current
    val active = media?.current()
    val playing = MediaSessionController.isPlaying(active)
    val hasAccess = MediaSessionListenerService.isGranted(context)
    val title = MediaSessionController.title(active).ifBlank { if (hasAccess) "Nothing playing" else "Allow media access" }
    val artist = MediaSessionController.artist(active)
    val appLabel = MediaSessionController.appLabel(context, active)

    GlassPlayerCard(
        modifier = modifier,
        title = title,
        artist = when {
            !hasAccess -> "Tap play to enable media access"
            artist.isNotBlank() -> artist
            else -> appLabel ?: "Play something in your music app"
        },
        cover = MediaSessionController.cover(active)?.asImageBitmap(),
        appLabel = appLabel,
        playing = playing,
        onOpenMusic = onOpenMusic,
        onPrevious = { media?.previous() },
        onToggle = { if (hasAccess) media?.playPause() else openNotificationAccessSettings(context) },
        onNext = { media?.next() }
    )
}

@Composable
private fun GlassPlayerCard(
    modifier: Modifier,
    title: String,
    artist: String,
    cover: androidx.compose.ui.graphics.ImageBitmap?,
    appLabel: String?,
    playing: Boolean,
    onOpenMusic: () -> Unit,
    onPrevious: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Box(modifier.clip(shape).background(Color(0xFF111820)).border(1.dp, Color.White.copy(alpha = .14f), shape)
        .clickable(onClick = onOpenMusic)) {
        if (cover != null) {
            Image(
                bitmap = cover,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().blur(26.dp).graphicsLayer(scaleX = 1.12f, scaleY = 1.12f)
            )
        } else {
            Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF263749), Color(0xFF111820), Color(0xFF18222A)))))
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xA6101419), Color(0xBB090D11), Color(0xF2090B0F)))
            )
        )
        // Subtle top sheen; enough to read as glass without making the card decorative or noisy.
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = .24f)).align(Alignment.TopCenter))

        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text((appLabel ?: "MUSIC PLAYER").uppercase(), color = Accent, fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold, letterSpacing = 1.3.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(7.dp))
                    Text(title, color = Color.White, fontSize = 22.sp, lineHeight = 26.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    Text(artist, color = Color.White.copy(alpha = .74f), fontSize = 13.sp,
                        fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                GlassControl("previous", onPrevious, Modifier.weight(1f))
                Box(
                    Modifier.weight(1.35f).height(62.dp)
                        .background(Color.White.copy(alpha = .92f), RoundedCornerShape(19.dp))
                        .clickable(onClick = onToggle),
                    contentAlignment = Alignment.Center
                ) {
                    DashGlyph(if (playing) "pause" else "play", Color(0xFF101820), Modifier.size(31.dp))
                }
                GlassControl("next", onNext, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun GlassControl(
    icon: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 58.dp,
    iconSize: androidx.compose.ui.unit.Dp = 29.dp
) {
    Box(
        modifier.height(height).background(Color.White.copy(alpha = .15f), RoundedCornerShape(18.dp))
            .border(1.dp, Color.White.copy(alpha = .16f), RoundedCornerShape(18.dp)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        DashGlyph(icon, Color.White, Modifier.size(iconSize))
    }
}

@Composable
private fun MusicSeekBar(positionMs: Long, durationMs: Long, enabled: Boolean, onSeek: (Long) -> Unit) {
    var trackWidthPx by remember { mutableStateOf(0f) }
    val safeDuration = durationMs.coerceAtLeast(0L)
    val progress = if (safeDuration > 0L) (positionMs.toFloat() / safeDuration).coerceIn(0f, 1f) else 0f

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(formatTrackTime(positionMs), color = Color.White.copy(alpha = .72f), fontSize = 12.sp,
            fontWeight = FontWeight.Medium, modifier = Modifier.widthIn(min = 34.dp))
        Canvas(
            Modifier.weight(1f).height(34.dp)
                .onSizeChanged { trackWidthPx = it.width.toFloat() }
                .pointerInput(enabled, safeDuration, trackWidthPx) {
                    if (enabled && safeDuration > 0L) {
                        detectTapGestures { tap ->
                            if (trackWidthPx > 0f) onSeek(((tap.x / trackWidthPx).coerceIn(0f, 1f) * safeDuration).toLong())
                        }
                    }
                }
                .pointerInput(enabled, safeDuration, trackWidthPx) {
                    if (enabled && safeDuration > 0L) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            if (trackWidthPx > 0f) onSeek(((change.position.x / trackWidthPx).coerceIn(0f, 1f) * safeDuration).toLong())
                        }
                    }
                }
        ) {
            val trackHeight = 10.dp.toPx()
            val centerY = size.height / 2f
            drawRoundRect(Color.White.copy(alpha = .25f),
                topLeft = androidx.compose.ui.geometry.Offset(0f, centerY - trackHeight / 2f),
                size = androidx.compose.ui.geometry.Size(size.width, trackHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f))
            if (progress > 0f) drawRoundRect(Accent,
                topLeft = androidx.compose.ui.geometry.Offset(0f, centerY - trackHeight / 2f),
                size = androidx.compose.ui.geometry.Size(size.width * progress, trackHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f))
            drawCircle(if (enabled) Color.White else Muted, radius = 8.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(size.width * progress, centerY))
        }
        Text(formatTrackTime(durationMs), color = Color.White.copy(alpha = .72f), fontSize = 12.sp,
            fontWeight = FontWeight.Medium, modifier = Modifier.widthIn(min = 34.dp))
    }
}

private fun formatTrackTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds / 1_000L).coerceAtLeast(0L)
    return "%d:%02d".format(totalSeconds / 60L, totalSeconds % 60L)
}

@Composable
private fun PortraitPlayer(media: MediaSessionController?) {
    val context = LocalContext.current
    val active = media?.current()
    val playing = MediaSessionController.isPlaying(active)
    val hasAccess = MediaSessionListenerService.isGranted(context)
    val title = MediaSessionController.title(active).ifBlank { if (hasAccess) "Nothing playing" else "Allow media access" }

    Column(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(24.dp)).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).background(PanelLight, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                DashGlyph("music", Accent, Modifier.size(26.dp))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text("NOW PLAYING", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).clickable { media?.previous() }, contentAlignment = Alignment.Center) {
                DashGlyph("previous", Color.White, Modifier.size(26.dp))
            }
            Box(
                Modifier.size(52.dp).background(Accent, CircleShape).clickable {
                    if (hasAccess) media?.playPause() else openNotificationAccessSettings(context)
                },
                contentAlignment = Alignment.Center
            ) { DashGlyph(if (playing) "pause" else "play", Background, Modifier.size(26.dp)) }
            Box(Modifier.weight(1f).clickable { media?.next() }, contentAlignment = Alignment.Center) {
                DashGlyph("next", Color.White, Modifier.size(26.dp))
            }
        }
    }
}

@Composable
private fun SpeedCard(modifier: Modifier = Modifier) {
    val gps = rememberGpsSpeed()
    Column(modifier.height(174.dp).background(Panel, RoundedCornerShape(24.dp)).padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("GPS SPEED", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(7.dp).background(Accent, CircleShape))
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(gps.speedKmh?.toString() ?: "--", color = speedColor(gps.speedKmh), fontSize = 54.sp, lineHeight = 56.sp, fontWeight = FontWeight.Light)
            Text(" km/h", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(bottom = 9.dp, start = 4.dp))
        }
        Text(gps.status, color = Muted, fontSize = 11.sp,
            modifier = if (gps.hasPermission) Modifier else Modifier.clickable(onClick = gps.requestPermission))
    }
}

@Composable
private fun CarCard(modifier: Modifier = Modifier, rotation: Float, onClick: () -> Unit) {
    Column(modifier.height(174.dp).background(Panel, RoundedCornerShape(24.dp)).clickable(onClick = onClick).padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("YOUR RIDE", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.weight(1f)); Text("✦", color = Accent, fontSize = 14.sp)
        }
        Text("🚘", fontSize = 53.sp, modifier = Modifier.rotate(rotation))
        Text("Tap for a little joy", color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun MapCard() {
    Box(Modifier.fillMaxWidth().height(148.dp).background(Panel, RoundedCornerShape(24.dp))) {
        Canvas(Modifier.fillMaxSize()) {
            val street = Color(0xFF29353B)
            val route = Path().apply {
                moveTo(size.width * .08f, size.height * .82f)
                cubicTo(size.width * .32f, size.height * .82f, size.width * .25f, size.height * .2f, size.width * .53f, size.height * .3f)
                cubicTo(size.width * .75f, size.height * .4f, size.width * .69f, size.height * .8f, size.width * .94f, size.height * .18f)
            }
            drawLine(street, androidx.compose.ui.geometry.Offset(size.width * .1f, 0f), androidx.compose.ui.geometry.Offset(size.width * .42f, size.height), 3.dp.toPx())
            drawLine(street, androidx.compose.ui.geometry.Offset(size.width * .72f, 0f), androidx.compose.ui.geometry.Offset(size.width * .45f, size.height), 3.dp.toPx())
            drawPath(route, Accent.copy(alpha = .75f), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        }
        Column(Modifier.align(Alignment.TopStart).padding(16.dp)) {
            Text("YOUR MAP", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Text("Explore nearby", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
        Box(Modifier.align(Alignment.BottomEnd).padding(14.dp).background(Accent, RoundedCornerShape(14.dp)).clickable { }.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text("Open map  →", color = Background, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun QuickAction(icon: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier.height(76.dp).background(Panel, RoundedCornerShape(20.dp)).clickable { }.padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(icon, color = Accent, fontSize = 20.sp)
        Spacer(Modifier.height(3.dp))
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}
