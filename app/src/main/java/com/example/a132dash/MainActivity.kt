package com.example.a132dash

import android.media.session.MediaController
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.graphics.drawable.toBitmap
import com.example.a132dash.media.MediaSessionController
import com.example.a132dash.media.MediaSessionListenerService
import com.example.a132dash.ui.theme._132DASHTheme
import kotlinx.coroutines.delay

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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.statusBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        setContent {
            _132DASHTheme(dynamicColor = false, darkTheme = true) {
                Dashboard()
            }
        }
    }
}

@Composable
private fun Dashboard() {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) {
            LandscapeDashboard()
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
private fun LandscapeDashboard() {
    var selectedTab by remember { mutableStateOf("Drive") }
    var carTapped by remember { mutableStateOf(false) }
    val media = rememberMediaSessionController()
    val context = LocalContext.current
    val allMusicLaunchers = remember(context) { discoverMusicApps(context) }
    val preferences = remember(context) { context.getSharedPreferences("dashboard_settings", android.content.Context.MODE_PRIVATE) }
    var selectedMusicPackages by remember(context) {
        val saved = preferences.getStringSet("music_apps", null)
        val initial = if (saved != null) {
            allMusicLaunchers.filter { it.packageName in saved }.take(4).map { it.packageName }.toSet()
        } else {
            allMusicLaunchers.filter { it.suggestedForMusic }.take(4).map { it.packageName }.toSet()
        }
        mutableStateOf(initial)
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
            Text("132 DASH", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
            Spacer(Modifier.weight(1f))
            Text("☁  18°", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.width(12.dp))
            Text("8:42 PM", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }

        if (selectedTab == "Music") {
            MusicPage(
                Modifier.weight(1f).fillMaxWidth(),
                media,
                allMusicLaunchers.filter { it.packageName in selectedMusicPackages }
            )
        } else if (selectedTab == "Settings") {
            MusicAppSettingsPage(
                Modifier.weight(1f).fillMaxWidth(),
                apps = allMusicLaunchers,
                selectedPackages = selectedMusicPackages,
                onToggle = { packageName ->
                    selectedMusicPackages = if (packageName in selectedMusicPackages) {
                        selectedMusicPackages - packageName
                    } else {
                        if (selectedMusicPackages.size < 4) {
                            selectedMusicPackages + packageName
                        } else {
                            android.widget.Toast.makeText(context, "You can select up to 4 apps", android.widget.Toast.LENGTH_SHORT).show()
                            selectedMusicPackages
                        }
                    }
                    preferences.edit().putStringSet("music_apps", selectedMusicPackages.toSet()).apply()
                }
            )
        } else {
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(.85f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CompactSpeed(Modifier.weight(.72f).fillMaxWidth())
                    CompactCar(Modifier.weight(1.28f).fillMaxWidth(), carRotation) { carTapped = !carTapped }
                }
                LandscapeMap(Modifier.weight(1.5f).fillMaxSize())
                LandscapePlayer(Modifier.weight(1.15f).fillMaxSize(), media)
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
                "Radio" to "radio",
                "Apps" to "apps",
                "Settings" to "settings"
            ).forEach { (label, icon) ->
                val active = selectedTab == label
                Column(
                    Modifier.weight(1f).fillMaxSize()
                        .background(if (active) Color.White.copy(alpha = .16f) else Color.White.copy(alpha = .075f), RoundedCornerShape(16.dp))
                        .border(1.dp, Color.White.copy(alpha = if (active) .25f else .12f), RoundedCornerShape(16.dp))
                        .clickable { selectedTab = label },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    DashGlyph(icon, if (active) Accent else Color.White, Modifier.size(25.dp))
                    Text(label, color = if (active) Color.White else Color(0xFFD0D6D9), fontSize = 11.sp, lineHeight = 13.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium)
                }
            }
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
private fun MusicAppSettingsPage(
    modifier: Modifier = Modifier,
    apps: List<MusicAppItem>,
    selectedPackages: Set<String>,
    onToggle: (String) -> Unit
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
            Column(Modifier.weight(1f)) {
                Text("MUSIC APPS", color = Color(0xFF9BCBFF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Spacer(Modifier.height(4.dp))
                Text("Choose up to 4 players for your Music page", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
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
        if (filtered.isEmpty()) {
            Text("No launchable apps found", color = Color.White.copy(alpha = .65f), fontSize = 14.sp)
        } else {
            Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                filtered.forEach { app ->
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
                        Checkbox(checked = app.packageName in selectedPackages, onCheckedChange = { onToggle(app.packageName) })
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
    Column(modifier.background(Color(0xFF172027).copy(alpha = .88f), shape)
        .border(1.dp, Color.White.copy(alpha = .12f), shape).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center) {
        Text("GPS  ·  KM/H", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Row(verticalAlignment = Alignment.Bottom) {
            Text("0", color = Color.White, fontSize = 38.sp, lineHeight = 40.sp, fontWeight = FontWeight.Light)
            Text(" km/h", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(bottom = 5.dp, start = 3.dp))
        }
    }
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
private fun LandscapePlayer(modifier: Modifier = Modifier, media: MediaSessionController?) {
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
        sourceIcon = MediaSessionController.appIcon(context, active)?.asImageBitmap(),
        playing = playing,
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
    sourceIcon: androidx.compose.ui.graphics.ImageBitmap?,
    playing: Boolean,
    onPrevious: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Box(modifier.clip(shape).background(Color(0xFF111820)).border(1.dp, Color.White.copy(alpha = .14f), shape)) {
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
                    Text("NOW PLAYING", color = Color.White.copy(alpha = .72f), fontSize = 10.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
                    Spacer(Modifier.height(9.dp))
                    Text(title, color = Color.White, fontSize = 20.sp, lineHeight = 24.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    Text(artist, color = Color.White.copy(alpha = .74f), fontSize = 13.sp,
                        fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Box(
                    Modifier.padding(start = 12.dp).size(42.dp)
                        .background(Color.White.copy(alpha = .16f), RoundedCornerShape(13.dp))
                        .border(1.dp, Color.White.copy(alpha = .2f), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (sourceIcon != null) {
                        Image(sourceIcon, contentDescription = "Music app", contentScale = ContentScale.Fit,
                            modifier = Modifier.size(27.dp).clip(RoundedCornerShape(7.dp)))
                    } else {
                        DashGlyph("music", Color.White, Modifier.size(21.dp))
                    }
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
    Column(modifier.height(174.dp).background(Panel, RoundedCornerShape(24.dp)).padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("GPS SPEED", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(7.dp).background(Accent, CircleShape))
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text("0", color = Color.White, fontSize = 54.sp, lineHeight = 56.sp, fontWeight = FontWeight.Light)
            Text(" km/h", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(bottom = 9.dp, start = 4.dp))
        }
        Text("Waiting for GPS signal", color = Muted, fontSize = 11.sp)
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
