package com.example.nikonzpilot

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.combinedClickable
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.res.Configuration
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.nikonzpilot.ui.theme.NikonZPilotTheme

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.Saver
import androidx.compose.ui.graphics.toArgb
import java.util.Locale

@Preview(showBackground = true, device = "spec:width=1280dp,height=800dp,orientation=landscape")
@Composable
fun MonitoringLandscapePreview() {
    NikonZPilotTheme {
        MonitoringScreen()
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp,orientation=portrait")
@Composable
fun MonitoringPortraitPreview() {
    NikonZPilotTheme {
        MonitoringScreen()
    }
}

enum class ComponentSize { SMALL, MEDIUM, FULL }

@Composable
fun MonitoringDisplay(toolMode: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(Color.Black)
            .padding(2.dp)
    ) {
        when (toolMode) {
            0 -> {
                // Waveform with values
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(start = 26.dp, bottom = 12.dp, top = 24.dp, end = 4.dp)) {
                        val path = Path()
                        path.moveTo(0f, size.height * 0.8f)
                        val points = 80 // Plus de points pour remplir
                        for (i in 1..points) {
                            path.lineTo(i * (size.width / points), size.height * (0.1f + (0..100).random() / 100f * 0.8f))
                        }
                        drawPath(path, Color.Green.copy(alpha = 0.8f), style = Stroke(1.dp.toPx()))
                        
                        // Scale lines (Full width)
                        for (i in 0..10 step 2) {
                            val y = size.height * (1f - i / 10f)
                            drawLine(Color.Gray.copy(alpha = 0.4f), Offset(0f, y), Offset(size.width, y), strokeWidth = 0.5.dp.toPx())
                        }
                    }
                    // Vertical axis labels
                    Column(
                        modifier = Modifier.fillMaxHeight().width(24.dp).padding(bottom = 12.dp, top = 24.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End
                    ) {
                        listOf("100", "80", "60", "40", "20", "0").forEach { label ->
                            Text(label, color = Color.LightGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("WAVEFORM (IRE)", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopStart).padding(start = 30.dp, top = 4.dp))
                }
            }
            1 -> {
                // Histogram with values
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(bottom = 20.dp, top = 24.dp, start = 4.dp, end = 4.dp)) {
                        val points = 100 // Plus de barres
                        val barWidth = size.width / points
                        for (i in 0 until points) {
                            val h = size.height * (0.05f + (0..95).random() / 100f * (1f - Math.abs(i - points/2f) / (points/2f)))
                            drawRect(
                                color = Color.White.copy(alpha = 0.7f),
                                topLeft = Offset(i * barWidth, size.height - h),
                                size = Size(barWidth - 0.2.dp.toPx(), h)
                            )
                        }
                        // Scale lines
                        for (i in 1..3) {
                            val x = size.width * (i / 4f)
                            drawLine(Color.Gray.copy(alpha = 0.4f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.5.dp.toPx())
                        }
                    }
                    // Horizontal axis labels
                    Row(
                        modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(start = 8.dp, end = 8.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0", color = Color.LightGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("128", color = Color.LightGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("255", color = Color.LightGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("HISTOGRAM", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopStart).padding(top = 4.dp, start = 4.dp))
                }
            }
            else -> {
                // Vectorscope (Simulated)
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize(0.85f)) {
                        val center = Offset(size.width / 2, size.height / 2)
                        val radius = size.minDimension / 2 * 0.95f
                        drawCircle(Color.Gray.copy(alpha = 0.4f), radius = radius, center = center, style = Stroke(1.dp.toPx()))
                        
                        // Crosshair
                        drawLine(Color.Gray.copy(alpha = 0.4f), Offset(center.x - radius, center.y), Offset(center.x + radius, center.y))
                        drawLine(Color.Gray.copy(alpha = 0.4f), Offset(center.x, center.y - radius), Offset(center.x, center.y + radius))
                        
                        // Color targets
                        val targets = 6
                        for (i in 0 until targets) {
                            val angle = i * 60.0 - 90.0
                            val tX = center.x + radius * 0.75f * Math.cos(Math.toRadians(angle)).toFloat()
                            val tY = center.y + radius * 0.75f * Math.sin(Math.toRadians(angle)).toFloat()
                            drawRect(Color.Gray.copy(alpha = 0.6f), Offset(tX - 6f, tY - 6f), Size(12f, 12f), style = Stroke(1.5f))
                        }

                        // Simulated data
                        val points = 60
                        for (i in 0 until points) {
                            val angle = (0..360).random().toDouble()
                            val dist = (0..85).random() / 100f * radius
                            val pX = center.x + dist * Math.cos(Math.toRadians(angle)).toFloat()
                            val pY = center.y + dist * Math.sin(Math.toRadians(angle)).toFloat()
                            drawCircle(Color.Cyan.copy(alpha = 0.5f), radius = 2.dp.toPx(), center = Offset(pX, pY))
                        }
                    }
                    Text("VECTORSCOPE", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopStart).padding(top = 4.dp, start = 4.dp))
                }
            }
        }
    }
}

@Composable
fun DiagnosticConsole(
    logList: List<String>,
    stats: ConnectionStats,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(200.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.7f))
            .padding(8.dp)
    ) {
        Text("DIAGNOSTICS", color = Color(0xFFFFB300), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text("RX: ${stats.framesReceived} | DC: ${stats.framesDecoded}", color = Color.White, fontSize = 9.sp)
        Text("Rate: ${"%.1f".format(stats.bitrateKbps)} KB/s", color = Color.White, fontSize = 9.sp)
        
        if (stats.isStalled) {
            Text("DATA STREAM STALLED", color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
        }

        Spacer(modifier = Modifier.height(8.dp))
        
        logList.forEach { log ->
            Text(log, color = Color.LightGray, fontSize = 8.sp, maxLines = 1)
        }
    }
}

@Composable
fun MonitoringScreen() {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    
    // Savers pour les types complexes
    val ColorSaver = Saver<Color, Int>(save = { it.toArgb() }, restore = { Color(it) })
    val OffsetSaver = Saver<Offset, List<Float>>(save = { listOf(it.x, it.y) }, restore = { Offset(it[0], it[1]) })

    var selectedMode by rememberSaveable { mutableStateOf<String?>(null) }
    var currentIso by rememberSaveable { mutableStateOf("100") }
    var currentShutter by rememberSaveable { mutableStateOf("1/50") }
    var shutterAngle by rememberSaveable { mutableStateOf("180°") }
    var isShutterAngleMode by rememberSaveable { mutableStateOf(false) }
    var currentAperture by rememberSaveable { mutableStateOf("f/2.8") }
    var currentWB by rememberSaveable { mutableStateOf("5600K") }
    var currentQuality by rememberSaveable { mutableStateOf("N-RAW") }
    var currentFPS by rememberSaveable { mutableStateOf("24p") }
    var currentRes by rememberSaveable { mutableStateOf("8K") }
    
    // Réglages Frame Lines
    var selectedFrameRatio by rememberSaveable { mutableStateOf("16:9") }
    var frameColor by rememberSaveable(stateSaver = ColorSaver) { mutableStateOf(Color.White) }
    var isFrameAlwaysOn by rememberSaveable { mutableStateOf(false) }
    var customRatioValue by rememberSaveable { mutableFloatStateOf(2.40f) }
    
    var selectedLUT by rememberSaveable { mutableStateOf("REC.709") }
    var isPeakingActive by rememberSaveable { mutableStateOf(false) }
    var isLocked by rememberSaveable { mutableStateOf(false) }

    // Nouveaux états pour les outils de monitoring
    var isLutActive by rememberSaveable { mutableStateOf(false) }
    var isFrameActive by rememberSaveable { mutableStateOf(false) }

    val onLutToggle: (Boolean) -> Unit = { isLutActive = it }
    val onFrameToggle: (Boolean) -> Unit = { isFrameActive = it }
    var isFalseColorActive by rememberSaveable { mutableStateOf(false) }
    var isAudioActive by rememberSaveable { mutableStateOf(true) }
    var isWaveformActive by rememberSaveable { mutableStateOf(false) }
    var isZebraActive by rememberSaveable { mutableStateOf(false) }
    
    // États pour l'enregistrement et waveform
    var isRecording by rememberSaveable { mutableStateOf(false) }
    var isUiVisible by rememberSaveable { mutableStateOf(true) }
    var waveformSize by rememberSaveable { mutableStateOf(ComponentSize.SMALL) }
    var monitoringToolMode by rememberSaveable { mutableIntStateOf(0) } // 0: Wave, 1: Histo
    
    val connectionState = cameraManager.connectionState.value
    val connectionStats by cameraManager.connectionStats.collectAsState()
    val logList by cameraManager.logs.collectAsState()

    // Auto-hide UI pendant l'enregistrement
    LaunchedEffect(isRecording, isUiVisible) {
        if (isRecording && isUiVisible) {
            delay(3000)
            isUiVisible = false
        }
    }

    // Masquer la barre système
    val view = androidx.compose.ui.platform.LocalView.current
    SideEffect {
        val window = (view.context as? android.app.Activity)?.window
        if (window != null) {
            androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
            val controller = androidx.core.view.WindowCompat.getInsetsController(window, view)
            controller.hide(androidx.core.view.WindowInsetsCompat.Type.statusBars())
            controller.hide(androidx.core.view.WindowInsetsCompat.Type.navigationBars())
            controller.systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
    
    // Offsets pour le drag & drop - Initialisation intelligente
    val initialWaveformX = if (isLandscape) 160.dp.value else 0f
    val initialWaveformY = if (!isLandscape) -120.dp.value else 0f
    
    var waveformOffset by rememberSaveable(stateSaver = OffsetSaver) { 
        mutableStateOf(Offset(initialWaveformX, initialWaveformY)) 
    }

    // Réinitialiser la position lors du changement d'orientation pour éviter le hors-champ
    LaunchedEffect(isLandscape) {
        waveformOffset = Offset(initialWaveformX, initialWaveformY)
    }

    // Personnalisation des boutons
    var showCustomizeDialog by rememberSaveable { mutableStateOf<Int?>(null) }
    val toolsList = listOf("SHUT", "IRIS", "ISO", "WB", "QUAL", "FPS", "RES", "LUT", "F.CLR", "ZEBRA", "WAVE", "AUDIO", "FRAME", "PEAK", "PRESET")
    
    // SnapshotStateList supporté via listSaver
    val activeTools = rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { it.toMutableStateList() }
    )) { 
        mutableStateListOf("SHUT", "IRIS", "ISO", "WB", "QUAL", "FPS", "RES", "LUT", "FRAME", "PEAK", "WAVE", "ZEBRA") 
    }
    
    // Forcer l'orientation si verrouillé
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(isLocked) {
        val activity = context as? android.app.Activity
        if (isLocked) {
            activity?.requestedOrientation = if (isLandscape) {
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
            } else {
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
            }
        } else {
            activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }
    
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures { isUiVisible = true }
            }
    ) {
        val density = androidx.compose.ui.platform.LocalDensity.current
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }
        val padding16Px = with(density) { 16.dp.toPx() }

        // Simulation du flux vidéo (arrière-plan) en PORTRAIT uniquement
        // En paysage, le flux est géré à l'intérieur de MonitoringLandscape pour le side-by-side
        if (!isLandscape) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 155.dp) // Hauteur de la barre de boutons en portrait
            ) {
                VideoFeedBase(
                    isLutActive = isLutActive,
                    isFalseColorActive = isFalseColorActive,
                    isZebraActive = isZebraActive,
                    selectedLUT = selectedLUT,
                    selectedFrameRatio = selectedFrameRatio,
                    frameColor = frameColor,
                    isPeakingActive = isPeakingActive,
                    isFrameActive = isFrameActive || isFrameAlwaysOn,
                    isLandscape = false
                )
            }
        }

        // Timecode en haut
        if (!isLandscape) {
            TimecodeDisplay(
                isRecording = isRecording,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 40.dp)
            )
        }

        // Diagnostic Console (Overlay)
        if (isUiVisible) {
            DiagnosticConsole(
                logList = logList,
                stats = connectionStats,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = if (isLandscape) 60.dp else 100.dp, start = if (isLandscape) 220.dp else 20.dp)
            )
        }

        // Icône de connexion USB (Haut Droite)
        if (!isLandscape) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 40.dp, end = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(45.dp)
                        .clip(CircleShape)
                        .background(
                            when (connectionState) {
                                ConnectionState.CONNECTED -> Color(0xFF4CAF50).copy(alpha = 0.6f)
                                ConnectionState.SEARCHING -> Color(0xFFFFB300).copy(alpha = 0.6f)
                                ConnectionState.ERROR -> Color(0xFFF44336).copy(alpha = 0.6f)
                                else -> Color.Black.copy(alpha = 0.4f)
                            }
                        )
                        .clickable {
                            if (connectionState == ConnectionState.DISCONNECTED || connectionState == ConnectionState.ERROR) {
                                cameraManager.startDiscovery(context)
                            } else {
                                cameraManager.disconnect()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Usb,
                        contentDescription = "Connection",
                        tint = if (connectionState == ConnectionState.DISCONNECTED) Color.White.copy(alpha = 0.5f) else Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Overlays de monitoring (Waveform, Audio, Exposure)
        MonitoringOverlays(
            isWaveformActive = isWaveformActive,
            waveformSize = waveformSize,
            onWaveformClick = {
                waveformSize = when(waveformSize) {
                    ComponentSize.SMALL -> ComponentSize.MEDIUM
                    ComponentSize.MEDIUM -> ComponentSize.FULL
                    ComponentSize.FULL -> ComponentSize.SMALL
                }
            },
            waveformOffset = waveformOffset,
            onWaveformDrag = { dragAmount -> 
                if (isLocked) return@MonitoringOverlays
                val wPx = with(density) {
                    when(waveformSize) {
                        ComponentSize.SMALL -> 180.dp.toPx()
                        ComponentSize.MEDIUM -> 350.dp.toPx()
                        ComponentSize.FULL -> screenWidthPx
                    }
                }
                val hPx = with(density) {
                    when(waveformSize) {
                        ComponentSize.SMALL -> 100.dp.toPx()
                        ComponentSize.MEDIUM -> 200.dp.toPx()
                        ComponentSize.FULL -> screenHeightPx
                    }
                }
                
                val toolbarH = with(density) { 155.dp.toPx() }
                val newX = (waveformOffset.x + dragAmount.x).coerceIn(
                    -padding16Px, 
                    screenWidthPx - wPx - padding16Px
                )
                val newY = (waveformOffset.y + dragAmount.y).coerceIn(
                    -(screenHeightPx - hPx - (if (!isLandscape) toolbarH else 0f) - padding16Px),
                    padding16Px
                )
                waveformOffset = Offset(newX, newY)
            },
            isAudioActive = isAudioActive,
            currentIso = currentIso,
            currentShutter = if (isShutterAngleMode) shutterAngle else currentShutter,
            currentAperture = currentAperture,
            isRecording = isRecording,
            isShutterAngleMode = isShutterAngleMode,
            isLocked = isLocked,
            onLockToggle = { isLocked = it },
            onRecordToggle = { isRecording = !isRecording },
            shiftUp = !isLandscape,
            hasSettingsOpen = selectedMode != null,
            monitoringToolMode = monitoringToolMode
        )

        val onModeToggled: (String) -> Unit = { mode ->
            if (!isLocked || mode == "LOCK") {
                isUiVisible = true 
                
                // Logique de toggle pour les états binaires
                when (mode) {
                    "LUT" -> isLutActive = !isLutActive
                    "F.CLR" -> isFalseColorActive = !isFalseColorActive
                    "AUDIO" -> isAudioActive = !isAudioActive
                    "WAVE" -> {
                        if (isLandscape) {
                            monitoringToolMode = (monitoringToolMode + 1) % 3
                        } else {
                            if (!isWaveformActive) {
                                isWaveformActive = true
                                monitoringToolMode = 0
                            } else {
                                if (monitoringToolMode < 2) {
                                    monitoringToolMode++
                                } else {
                                    isWaveformActive = false
                                    monitoringToolMode = 0
                                }
                            }
                        }
                    }
                    "ZEBRA" -> isZebraActive = !isZebraActive
                    "PEAK" -> isPeakingActive = !isPeakingActive
                    "FRAME" -> {
                        if (isFrameAlwaysOn) {
                            // Si c'est en "Always ON", le bouton ne fait qu'ouvrir les réglages
                        } else {
                            isFrameActive = !isFrameActive
                        }
                    }
                }

                // Ouvrir le menu de réglages pour TOUS les modes qui en ont
                val modesWithSettings = listOf("SHUT", "IRIS", "ISO", "WB", "QUAL", "FPS", "RES", "LUT", "FRAME", "PRESET")
                if (modesWithSettings.contains(mode)) {
                    selectedMode = if (selectedMode == mode) null else mode
                } else {
                    selectedMode = null // Ferme les réglages si on clique sur un outil simple
                }
            }
        }

        // Animation des barres
        val toolbarOffset by animateDpAsState(
            targetValue = if (isUiVisible) 0.dp else (-160).dp,
            animationSpec = tween(durationMillis = 500)
        )
        val settingsOffset by animateDpAsState(
            targetValue = if (isUiVisible) 0.dp else 160.dp,
            animationSpec = tween(durationMillis = 500)
        )

        // Interface Translucide (Outils toujours au premier plan)
        if (isLandscape) {
            MonitoringLandscape(
                modifier = Modifier.offset(x = toolbarOffset),
                settingsModifier = Modifier.offset(x = settingsOffset),
                selectedMode = selectedMode,
                onModeSelected = onModeToggled,
                currentIso = currentIso,
                onIsoChanged = { currentIso = it },
                currentShutter = currentShutter,
                isShutterAngleMode = isShutterAngleMode,
                onShutterModeToggle = { isShutterAngleMode = it },
                currentAperture = currentAperture,
                currentWB = currentWB,
                currentQuality = currentQuality,
                currentFPS = currentFPS,
                currentRes = currentRes,
                isLutActive = isLutActive,
                isFalseColorActive = isFalseColorActive,
                isAudioActive = isAudioActive,
                isZebraActive = isZebraActive,
                isPeakingActive = isPeakingActive,
                isFrameActive = isFrameActive || isFrameAlwaysOn,
                frameColor = frameColor,
                onFrameColorChanged = { frameColor = it },
                isFrameAlwaysOn = isFrameAlwaysOn,
                onFrameAlwaysOnToggle = { 
                    isFrameAlwaysOn = it
                    if (it) isFrameActive = true 
                },
                customRatioValue = customRatioValue,
                onCustomRatioChanged = { customRatioValue = it },
                selectedFrameRatio = selectedFrameRatio,
                shutterAngle = shutterAngle,
                onFrameRatioChanged = { selectedFrameRatio = it },
                selectedLUT = selectedLUT,
                onLUTChanged = { selectedLUT = it },
                onLutToggle = onLutToggle,
                onFrameToggle = onFrameToggle,
                activeTools = activeTools,
                onLongClick = { index -> showCustomizeDialog = index },
                monitoringToolMode = monitoringToolMode,
                isRecording = isRecording,
                onRecordToggle = { isRecording = !isRecording },
                isLocked = isLocked,
                onLockToggle = { isLocked = !isLocked },
                connectionState = connectionState,
                onConnectClick = {
                    if (connectionState == ConnectionState.DISCONNECTED || connectionState == ConnectionState.ERROR) {
                        cameraManager.startDiscovery(context)
                    } else {
                        cameraManager.disconnect()
                    }
                }
            )
        } else {
            MonitoringPortrait(
                selectedMode = selectedMode,
                onModeSelected = onModeToggled,
                currentIso = currentIso,
                onIsoChanged = { currentIso = it },
                currentShutter = currentShutter,
                currentAperture = currentAperture,
                currentWB = currentWB,
                currentQuality = currentQuality,
                currentFPS = currentFPS,
                currentRes = currentRes,
                isLutActive = isLutActive,
                isFalseColorActive = isFalseColorActive,
                isAudioActive = isAudioActive,
                isZebraActive = isZebraActive,
                isPeakingActive = isPeakingActive,
                isFrameActive = isFrameActive || isFrameAlwaysOn,
                frameColor = frameColor,
                onFrameColorChanged = { frameColor = it },
                isFrameAlwaysOn = isFrameAlwaysOn,
                onFrameAlwaysOnToggle = { 
                    isFrameAlwaysOn = it
                    if (it) isFrameActive = true 
                },
                customRatioValue = customRatioValue,
                onCustomRatioChanged = { customRatioValue = it },
                selectedFrameRatio = selectedFrameRatio,
                shutterAngle = shutterAngle,
                onFrameRatioChanged = { selectedFrameRatio = it },
                selectedLUT = selectedLUT,
                onLUTChanged = { selectedLUT = it },
                onLutToggle = onLutToggle,
                onFrameToggle = onFrameToggle,
                activeTools = activeTools,
                onLongClick = { index -> showCustomizeDialog = index },
                isShutterAngleMode = isShutterAngleMode,
                onShutterModeToggle = { isShutterAngleMode = it },
                isWaveformActive = isWaveformActive,
                monitoringToolMode = monitoringToolMode
            )
        }

        // Dialogue de personnalisation en Grille
        if (showCustomizeDialog != null) {
            CustomizeGridDialog(
                toolsList = toolsList,
                activeTools = activeTools,
                onToolSelected = { selectedTool ->
                    val oldTool = activeTools[showCustomizeDialog!!]
                    val existingIndex = activeTools.indexOf(selectedTool)
                    if (existingIndex != -1) {
                        activeTools[existingIndex] = oldTool
                    }
                    activeTools[showCustomizeDialog!!] = selectedTool
                    showCustomizeDialog = null
                },
                onDismiss = { showCustomizeDialog = null }
            )
        }
    }
}

@Composable
fun TimecodeDisplay(isRecording: Boolean, modifier: Modifier = Modifier) {
    var ticks by remember { mutableLongStateOf(0L) }
    
    LaunchedEffect(isRecording) {
        if (isRecording) {
            while (true) {
                delay(1000)
                ticks++
            }
        } else {
            ticks = 0
        }
    }

    val hours = (ticks / 3600).toString().padStart(2, '0')
    val minutes = ((ticks % 3600) / 60).toString().padStart(2, '0')
    val seconds = (ticks % 60).toString().padStart(2, '0')

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color.Black.copy(alpha = 0.7f))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (isRecording) Color.Red else Color.Gray)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$hours:$minutes:$seconds:00",
            color = if (isRecording) Color.Red else Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
    }
}

@Composable
fun RecordButton(isRecording: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable { onClick() }
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        // Cercle extérieur blanc
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White,
                radius = size.minDimension / 2,
                style = Stroke(width = 2.dp.toPx())
            )
        }
        
        // Indicateur central rouge
        val sizeAnim by animateDpAsState(
            targetValue = if (isRecording) 18.dp else 22.dp,
            animationSpec = tween(durationMillis = 300)
        )
        
        Box(
            modifier = Modifier
                .size(sizeAnim)
                .clip(if (isRecording) RoundedCornerShape(4.dp) else CircleShape)
                .background(Color.Red)
        )
    }
}

@Composable
fun CustomizeGridDialog(
    toolsList: List<String>,
    activeTools: List<String>,
    onToolSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assigner une fonction", color = Color.White) },
        containerColor = Color(0xFF1A1A1A),
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                toolsList.chunked(4).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { tool ->
                            val isAlreadyActive = activeTools.contains(tool)
                            Button(
                                onClick = { onToolSelected(tool) },
                                modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isAlreadyActive) Color(0xFFFFB300) else Color.DarkGray
                                ),
                                contentPadding = PaddingValues(vertical = 12.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    androidx.compose.material3.Icon(
                                        imageVector = getToolIcon(tool),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                        tint = if (isAlreadyActive) Color.Black else Color.White
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        tool, 
                                        fontSize = 11.sp, 
                                        color = if (isAlreadyActive) Color.Black else Color.White,
                                        maxLines = 1,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        // Fill empty slots in the last row
                        if (row.size < 4) {
                            repeat(4 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Annuler", color = Color(0xFFFFB300)) }
        }
    )
}

fun getToolIcon(tool: String): ImageVector {
    return when(tool) {
        "SHUT" -> Icons.Default.AvTimer
        "IRIS" -> Icons.Default.Camera
        "ISO" -> Icons.Default.Iso
        "WB" -> Icons.Default.WbSunny
        "QUAL" -> Icons.Default.VideoFile
        "FPS" -> Icons.Default.SlowMotionVideo
        "RES" -> Icons.Default.Hd
        "LUT" -> Icons.Default.Filter
        "F.CLR" -> Icons.Default.Palette
        "ZEBRA" -> Icons.Default.GridOn
        "WAVE" -> Icons.Default.GraphicEq
        "AUDIO" -> Icons.Default.Mic
        "FRAME" -> Icons.Default.AspectRatio
        "PEAK" -> Icons.Default.CenterFocusStrong
        "PRESET" -> Icons.Default.LibraryAdd
        else -> Icons.Default.Settings
    }
}

@Composable
fun VideoFeedBase(
    isLutActive: Boolean,
    isFalseColorActive: Boolean,
    isZebraActive: Boolean,
    selectedLUT: String,
    selectedFrameRatio: String,
    frameColor: Color,
    isPeakingActive: Boolean,
    isFrameActive: Boolean,
    isLandscape: Boolean,
    modifier: Modifier = Modifier
) {
    val frameState = cameraManager.liveViewFrames.collectAsState()
    val frame = frameState.value

    Box(
        modifier = modifier
            .background(if (isFalseColorActive) Color(0xFF1A1A1A) else Color.DarkGray),
        contentAlignment = Alignment.Center
    ) {
        // Affichage du flux réel si disponible
        if (frame != null) {
            Image(
                bitmap = frame.asImageBitmap(),
                contentDescription = "LiveView Feed",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }

        if (isFalseColorActive) {
            Box(modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    colors = listOf(Color.Red, Color.Yellow, Color.Green, Color.Blue, Color.Magenta)
                ),
                alpha = 0.3f
            ))
            
            // Légende False Color HORIZONTALE en bas
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.8f))
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val colorScale = listOf(
                        Triple(Color.Red, "CLIP", "95-100%"),
                        Triple(Color.Yellow, "NEAR", "90-95%"),
                        Triple(Color(0xFFFFB300), "HIGH", "70-90%"),
                        Triple(Color.Green, "SKIN", "48-52%"),
                        Triple(Color.LightGray, "GRAY", "41-43%"),
                        Triple(Color.Blue, "LOW", "10-20%"),
                        Triple(Color(0xFF000080), "DARK", "2-5%"),
                        Triple(Color.Magenta, "BLACK", "0-2%")
                    )
                    colorScale.forEach { (color, label, percent) ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Box(modifier = Modifier.size(10.dp).background(color).border(0.5.dp, Color.White.copy(alpha = 0.5f)))
                            Column {
                                Text(label, color = Color.White, fontSize = 6.sp, fontWeight = FontWeight.Bold)
                                Text(percent, color = Color.Gray, fontSize = 5.sp)
                            }
                        }
                    }
                }
            }
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "VIDEO FEED",
                color = if (isLutActive) Color(0xFFCECECE) else Color.Gray,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold
            )
            if (isLutActive) Text("LUT: $selectedLUT ON", color = Color(0xFFFFB300), fontSize = 12.sp)
            if (isPeakingActive) Text("FOCUS PEAKING ON", color = Color.Red, fontSize = 10.sp)
        }

        // Overlay Frame Lines (seulement si actif)
        if (isFrameActive) {
            FrameLinesOverlay(selectedFrameRatio, frameColor, isLandscape)
        }

        if (isZebraActive) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 20.dp.toPx()
                for (i in 0..size.width.toInt() step (step * 2).toInt()) {
                    drawLine(
                        Color.White.copy(alpha = 0.3f),
                        Offset(i.toFloat(), 0f),
                        Offset(i.toFloat() + step, size.height),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }
        }
    }
}

@Composable
fun FrameLinesOverlay(ratio: String, color: Color, isLandscape: Boolean) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val strokeWidth = 1.dp.toPx()
        val frameAlphaColor = color.copy(alpha = 0.7f)
        
        val targetRatio = try {
            if (ratio.contains(":")) {
                val parts = ratio.split(":")
                parts[0].toFloat() / parts[1].toFloat()
            } else {
                // Nettoyer la chaîne pour ne garder que le ratio (ex: "2.35:1" ou "2.35")
                ratio.split(":")[0].toFloat()
            }
        } catch (_: Exception) {
            1.777f
        }

        // Le cadre reste TOUJOURS horizontal (16:9 reste 16:9)
        // On calcule par rapport aux dimensions réelles de l'écran (size.width et size.height)
        val screenRatio = size.width / size.height
        
        if (targetRatio < screenRatio) {
            // Pillars (Barres verticales sur les côtés)
            // En Portrait (screenRatio < 1), cela n'arrivera que si targetRatio est minuscule
            val targetWidth = size.height * targetRatio
            val pillarWidth = (size.width - targetWidth) / 2
            drawLine(frameAlphaColor, Offset(pillarWidth, 0f), Offset(pillarWidth, size.height), strokeWidth)
            drawLine(frameAlphaColor, Offset(size.width - pillarWidth, 0f), Offset(size.width - pillarWidth, size.height), strokeWidth)
        } else {
            // Letterbox (Barres horizontales en haut/bas)
            // En Portrait, targetRatio (ex: 1.77) est > screenRatio (ex: 0.5), donc on entre ici.
            // Cela dessine les lignes horizontales qui encadrent la petite vidéo horizontale.
            val targetHeight = size.width / targetRatio
            val letterHeight = (size.height - targetHeight) / 2
            drawLine(frameAlphaColor, Offset(0f, letterHeight), Offset(size.width, letterHeight), strokeWidth)
            drawLine(frameAlphaColor, Offset(0f, size.height - letterHeight), Offset(size.width, size.height - letterHeight), strokeWidth)
        }
    }
}

@Composable
fun MonitoringOverlays(
    isWaveformActive: Boolean,
    waveformSize: ComponentSize,
    onWaveformClick: () -> Unit,
    waveformOffset: Offset,
    onWaveformDrag: (Offset) -> Unit,
    isAudioActive: Boolean,
    currentIso: String,
    currentShutter: String,
    currentAperture: String,
    isRecording: Boolean,
    onRecordToggle: () -> Unit,
    isShutterAngleMode: Boolean,
    isLocked: Boolean,
    onLockToggle: (Boolean) -> Unit,
    shiftUp: Boolean,
    hasSettingsOpen: Boolean,
    monitoringToolMode: Int
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Overlay Exposition Central Bas
        if (shiftUp) {
            val bottomPadding = if (hasSettingsOpen) 410.dp else 175.dp // Ajusté pour être au dessus de la barre (155dp) + reglages (240dp)

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = bottomPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isAudioActive) {
                    // Audio Meters (Horizontal au dessus de l'expo)
                    Column(
                        modifier = Modifier
                            .width(200.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        HorizontalAudioBar()
                        HorizontalAudioBar()
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp) // Plus d'espace pour inclure le bouton REC
                ) {
                    // Bouton LOCK à gauche (Uniquement si pas en paysage, car déplacé en haut à droite)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isLocked) Color(0xFFFFB300) else Color.Black.copy(alpha = 0.5f))
                            .clickable { onLockToggle(!isLocked) },
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription = "Lock",
                            tint = if (isLocked) Color.Black else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = if (isRecording) 0.15f else 0.5f))
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExposureItem(if (isShutterAngleMode) "ANG" else "SS", currentShutter)
                        ExposureItem("F", currentAperture)
                        ExposureItem("ISO", currentIso)
                    }

                    // Bouton Record (Uniquement si pas en paysage)
                    RecordButton(
                        isRecording = isRecording,
                        onClick = onRecordToggle,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }
        }

        if (isWaveformActive && shiftUp) {
            // Waveform Dynamique (Seulement en Portrait)
            val w = when(waveformSize) {
                ComponentSize.SMALL -> 180.dp
                ComponentSize.MEDIUM -> 350.dp
                ComponentSize.FULL -> maxWidth
            }
            val h = when(waveformSize) {
                ComponentSize.SMALL -> 100.dp
                ComponentSize.MEDIUM -> 200.dp
                ComponentSize.FULL -> maxHeight
            }

            MonitoringDisplay(
                toolMode = monitoringToolMode,
                modifier = Modifier
                    .offset { 
                        if (waveformSize == ComponentSize.FULL) {
                            IntOffset.Zero 
                        } else {
                            IntOffset(waveformOffset.x.roundToInt(), waveformOffset.y.roundToInt())
                        }
                    }
                    .pointerInput(waveformSize) {
                        if (waveformSize != ComponentSize.FULL) {
                            detectDragGesturesAfterLongPress { change, dragAmount ->
                                change.consume()
                                onWaveformDrag(dragAmount)
                            }
                        }
                    }
                    .align(if (waveformSize == ComponentSize.FULL) Alignment.Center else Alignment.BottomStart)
                    .width(w)
                    .height(h)
                    .clickable { onWaveformClick() }
            )
        }

        // Placeholder ou ancien emplacement si besoin (vide ici car déplacé au centre)
    }
}

@Composable
fun ExposureItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.Gray, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun HorizontalAudioBar() {
    Row(
        modifier = Modifier.fillMaxWidth().height(4.dp),
        horizontalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        repeat(40) { index ->
            val color = when {
                index > 32 -> Color.Red
                index > 25 -> Color.Yellow
                else -> Color.Green
            }
            val isActive = index < 15 + (0..20).random()
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(if (isActive) color else color.copy(alpha = 0.1f))
            )
        }
    }
}

@Composable
fun MonitoringLandscape(
    modifier: Modifier = Modifier,
    settingsModifier: Modifier = Modifier,
    selectedMode: String?,
    onModeSelected: (String) -> Unit,
    currentIso: String,
    onIsoChanged: (String) -> Unit,
    currentShutter: String,
    isShutterAngleMode: Boolean,
    onShutterModeToggle: (Boolean) -> Unit,
    currentAperture: String,
    currentWB: String,
    currentQuality: String,
    currentFPS: String,
    currentRes: String,
    isLutActive: Boolean,
    isFalseColorActive: Boolean,
    isAudioActive: Boolean,
    isZebraActive: Boolean,
    isPeakingActive: Boolean,
    isFrameActive: Boolean,
    frameColor: Color,
    onFrameColorChanged: (Color) -> Unit,
    isFrameAlwaysOn: Boolean,
    onFrameAlwaysOnToggle: (Boolean) -> Unit,
    customRatioValue: Float,
    onCustomRatioChanged: (Float) -> Unit,
    selectedFrameRatio: String,
    shutterAngle: String,
    onFrameRatioChanged: (String) -> Unit,
    selectedLUT: String,
    onLUTChanged: (String) -> Unit,
    onLutToggle: (Boolean) -> Unit,
    onFrameToggle: (Boolean) -> Unit,
    activeTools: List<String>,
    onLongClick: (Int) -> Unit,
    monitoringToolMode: Int,
    isRecording: Boolean,
    onRecordToggle: () -> Unit,
    isLocked: Boolean,
    onLockToggle: () -> Unit,
    connectionState: ConnectionState,
    onConnectClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Barre supérieure : Tout en un
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .background(Color.Black)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Infos d'exposition à gauche
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ExposureItem(if (isShutterAngleMode) "ANG" else "SS", if (isShutterAngleMode) shutterAngle else currentShutter)
                    ExposureItem("F", currentAperture)
                    ExposureItem("ISO", currentIso)
                    ExposureItem("WB", currentWB)
                    ExposureItem("RES", currentRes)
                    ExposureItem("FPS", currentFPS)
                }
                
                Spacer(modifier = Modifier.weight(1f))

                // Audio au centre-gauche
                if (isAudioActive) {
                    Box(modifier = Modifier.width(100.dp).padding(horizontal = 8.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            HorizontalAudioBar()
                            HorizontalAudioBar()
                        }
                    }
                }

                // Timecode au centre-droit
                TimecodeDisplay(
                    isRecording = isRecording,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                // Lock & USB à droite
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isLocked) Color(0xFFFFB300) else Color.White.copy(alpha = 0.1f))
                            .clickable { onLockToggle() },
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription = "Lock",
                            tint = if (isLocked) Color.Black else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                when (connectionState) {
                                    ConnectionState.CONNECTED -> Color(0xFF4CAF50).copy(alpha = 0.8f)
                                    ConnectionState.SEARCHING -> Color(0xFFFFB300).copy(alpha = 0.8f)
                                    ConnectionState.ERROR -> Color(0xFFF44336).copy(alpha = 0.8f)
                                    else -> Color.White.copy(alpha = 0.1f)
                                }
                            )
                            .clickable { onConnectClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Default.Usb,
                            contentDescription = "Connection",
                            tint = if (connectionState == ConnectionState.DISCONNECTED) Color.White.copy(alpha = 0.5f) else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Zone centrale (Waveform + Video Feed)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // 1. Waveform à gauche (Fixe)
                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .fillMaxHeight()
                        .background(Color.Black)
                        .padding(2.dp)
                ) {
                    MonitoringDisplay(toolMode = monitoringToolMode, modifier = Modifier.fillMaxSize())
                }

                // 2. Video Feed (Prend TOUT l'espace restant)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    VideoFeedBase(
                        isLutActive = isLutActive,
                        isFalseColorActive = isFalseColorActive,
                        isZebraActive = isZebraActive,
                        selectedLUT = selectedLUT,
                        selectedFrameRatio = selectedFrameRatio,
                        frameColor = frameColor,
                        isPeakingActive = isPeakingActive,
                        isFrameActive = isFrameActive || isFrameAlwaysOn,
                        isLandscape = true,
                        modifier = Modifier
                            .fillMaxSize()
                    )
                }
            }

            // Barre de contrôles tout en bas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .background(Color.Black)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    activeTools.forEachIndexed { index, tool ->
                        val isSelected = selectedMode == tool || 
                            (tool == "LUT" && isLutActive) || 
                            (tool == "F.CLR" && isFalseColorActive) ||
                            (tool == "ZEBRA" && isZebraActive) ||
                            (tool == "WAVE") || 
                            (tool == "AUDIO" && isAudioActive) ||
                            (tool == "PEAK" && isPeakingActive) ||
                            (tool == "FRAME" && isFrameActive)
                        
                        val value = when(tool) {
                            "SHUT" -> if (isShutterAngleMode) shutterAngle else currentShutter
                            "IRIS" -> currentAperture
                            "ISO" -> currentIso
                            "WB" -> currentWB
                            "QUAL" -> currentQuality
                            "FPS" -> currentFPS
                            "RES" -> currentRes
                            "FRAME" -> if (isFrameActive) selectedFrameRatio else "OFF"
                            "WAVE" -> when(monitoringToolMode) {
                                0 -> "WAVE"
                                1 -> "HISTO"
                                else -> "VECT"
                            }
                            "F.CLR" -> if (isFalseColorActive) "ON" else "OFF"
                            "LUT" -> if (isLutActive) selectedLUT else "OFF"
                            "ZEBRA" -> if (isZebraActive) "ON" else "OFF"
                            "PEAK" -> if (isPeakingActive) "ON" else "OFF"
                            "AUDIO" -> if (isAudioActive) "ON" else "OFF"
                            else -> if (isSelected) "ON" else "OFF"
                        }

                        ControlButton(
                            label = tool,
                            value = value,
                            isSelected = isSelected,
                            onClick = { onModeSelected(tool) },
                            onLongClick = { onLongClick(index) }
                        )
                    }
                }
            }
        }

        // 3. Bouton Record (Overlay au-dessus de la barre du bas)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 85.dp, end = 20.dp)
        ) {
            RecordButton(
                isRecording = isRecording,
                onClick = onRecordToggle,
                modifier = Modifier.size(60.dp)
            )
        }

        // 4. Barre de réglages (Overlay à droite)
        if (selectedMode != null) {
            Box(
                modifier = settingsModifier
                    .align(Alignment.CenterEnd)
                    .padding(bottom = 75.dp, top = 55.dp) // Entre la top bar et la bottom bar
                    .width(160.dp)
                    .fillMaxHeight()
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        SettingsContent(
                            selectedMode = selectedMode,
                            currentIso = currentIso,
                            onIsoChanged = onIsoChanged,
                            isShutterAngleMode = isShutterAngleMode,
                            currentShutter = currentShutter,
                            currentAperture = currentAperture,
                            currentWB = currentWB,
                            currentQuality = currentQuality,
                            currentFPS = currentFPS,
                            currentRes = currentRes,
                            selectedLUT = selectedLUT,
                            onLUTChanged = onLUTChanged,
                            isLutActive = isLutActive,
                            onLutToggle = onLutToggle,
                            isFrameActive = isFrameActive,
                            onFrameToggle = onFrameToggle,
                            selectedFrameRatio = selectedFrameRatio,
                            shutterAngle = shutterAngle,
                            onFrameRatioChanged = onFrameRatioChanged,
                            frameColor = frameColor,
                            onFrameColorChanged = onFrameColorChanged,
                            isFrameAlwaysOn = isFrameAlwaysOn,
                            onFrameAlwaysOnToggle = onFrameAlwaysOnToggle,
                            customRatioValue = customRatioValue,
                            onCustomRatioChanged = onCustomRatioChanged,
                            isVertical = true
                        )
                    }

                    SettingsBottomBar(
                        selectedMode = selectedMode,
                        isShutterAngleMode = isShutterAngleMode,
                        onShutterModeToggle = onShutterModeToggle
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsContent(
    selectedMode: String,
    currentIso: String,
    onIsoChanged: (String) -> Unit,
    isShutterAngleMode: Boolean,
    currentShutter: String,
    currentAperture: String,
    currentWB: String,
    currentQuality: String,
    currentFPS: String,
    currentRes: String,
    selectedLUT: String,
    onLUTChanged: (String) -> Unit,
    isLutActive: Boolean,
    onLutToggle: (Boolean) -> Unit,
    isFrameActive: Boolean,
    onFrameToggle: (Boolean) -> Unit,
    selectedFrameRatio: String,
    shutterAngle: String,
    onFrameRatioChanged: (String) -> Unit,
    frameColor: Color,
    onFrameColorChanged: (Color) -> Unit,
    isFrameAlwaysOn: Boolean,
    onFrameAlwaysOnToggle: (Boolean) -> Unit,
    customRatioValue: Float,
    onCustomRatioChanged: (Float) -> Unit,
    isVertical: Boolean
) {
    when (selectedMode) {
        "ISO" -> IsoSelector(onIsoSelected = onIsoChanged, modifier = Modifier.fillMaxSize(), isVertical = isVertical)
        "SHUT" -> Text(if (isShutterAngleMode) shutterAngle else currentShutter, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        "IRIS" -> Text(currentAperture, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        "WB" -> Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            SettingsGrid(
                mode = "WB",
                currentValue = currentWB,
                onItemSelected = { /* currentWB = it */ }
            )
        }
        "QUAL", "FPS", "RES", "LUT", "PRESET" -> Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            SettingsGrid(
                mode = selectedMode,
                currentValue = when(selectedMode) {
                    "QUAL" -> currentQuality
                    "FPS" -> currentFPS
                    "RES" -> currentRes
                    "LUT" -> selectedLUT
                    "PRESET" -> ""
                    else -> ""
                },
                onItemSelected = {
                    when(selectedMode) {
                        "QUAL" -> { /* camera settings */ }
                        "FPS" -> { /* camera settings */ }
                        "RES" -> { /* camera settings */ }
                        "LUT" -> { 
                            onLUTChanged(it)
                        }
                        "FRAME" -> {
                            onFrameRatioChanged(it)
                        }
                        "PRESET" -> { /* logic */ }
                    }
                }
            )
        }
        "FRAME" -> FrameSettings(
            selectedRatio = selectedFrameRatio,
            onRatioSelected = onFrameRatioChanged,
            currentColor = frameColor,
            onColorSelected = onFrameColorChanged,
            isAlwaysOn = isFrameAlwaysOn,
            onAlwaysOnToggle = onFrameAlwaysOnToggle,
            customRatio = customRatioValue,
            onCustomRatioChanged = onCustomRatioChanged,
            onFrameToggle = onFrameToggle
        )
        else -> Text(selectedMode, color = Color.White)
    }
}

@Composable
fun FrameSettings(
    selectedRatio: String,
    onRatioSelected: (String) -> Unit,
    currentColor: Color,
    onColorSelected: (Color) -> Unit,
    isAlwaysOn: Boolean,
    onAlwaysOnToggle: (Boolean) -> Unit,
    customRatio: Float,
    onCustomRatioChanged: (Float) -> Unit,
    onFrameToggle: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Switch Toujours Activé
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .clickable { onAlwaysOnToggle(!isAlwaysOn) }
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Afficher cadre en permanence", color = Color.White, fontSize = 10.sp)
            Box(
                modifier = Modifier
                    .size(width = 32.dp, height = 18.dp)
                    .clip(CircleShape)
                    .background(if (isAlwaysOn) Color(0xFFFFB300) else Color.Gray)
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .align(if (isAlwaysOn) Alignment.CenterEnd else Alignment.CenterStart)
                )
            }
        }

        // Grille de Ratios Presets
        SettingsGrid(
            mode = "FRAME",
            currentValue = selectedRatio,
            onItemSelected = onRatioSelected
        )

        // Custom Ratio Ajustement
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Ratio Perso: ${String.format(Locale.US, "%.2f", customRatio)}:1", color = Color.Gray, fontSize = 9.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("-", color = Color.White, modifier = Modifier.clickable { onCustomRatioChanged((customRatio - 0.01f).coerceAtLeast(1f)) }.padding(8.dp))
                Button(
                    onClick = { 
                        onRatioSelected(String.format(Locale.US, "%.2f", customRatio)) 
                        onFrameToggle(true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (selectedRatio == String.format(Locale.US, "%.2f", customRatio)) Color(0xFFFFB300) else Color.DarkGray),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(22.dp)
                ) {
                    Text("Appliquer", fontSize = 9.sp, color = if (selectedRatio == String.format(Locale.US, "%.2f", customRatio)) Color.Black else Color.White)
                }
                Text("+", color = Color.White, modifier = Modifier.clickable { onCustomRatioChanged((customRatio + 0.01f).coerceAtMost(4f)) }.padding(8.dp))
            }
        }

        // Présélections de Couleurs
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val colors = listOf(Color.White, Color.Yellow, Color.Red, Color.Green)
            colors.forEach { color ->
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(color)
                        .clickable { onColorSelected(color) }
                        .padding(2.dp)
                ) {
                    if (currentColor == color) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsBottomBar(
    selectedMode: String?,
    isShutterAngleMode: Boolean,
    onShutterModeToggle: (Boolean) -> Unit
) {
    if (selectedMode == "SHUT") {
        Row(
            modifier = Modifier
                .padding(top = 8.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.DarkGray.copy(alpha = 0.5f)),
        ) {
            val modes = listOf("SPD" to false, "ANG" to true)
            modes.forEach { (label, mode) ->
                val isSelected = isShutterAngleMode == mode
                Box(
                    modifier = Modifier
                        .background(if (isSelected) Color(0xFFFFB300) else Color.Transparent)
                        .clickable { onShutterModeToggle(mode) }
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        color = if (isSelected) Color.Black else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsGrid(mode: String, currentValue: String, onItemSelected: (String) -> Unit) {
    val items = when(mode) {
        "QUAL" -> listOf("N-RAW", "ProRes RAW", "ProRes HQ", "H.265")
        "FPS" -> listOf("24", "25", "30", "50", "60", "120")
        "RES" -> listOf("8K", "5.4K", "4K", "4K S35", "1080p")
        "LUT" -> listOf("REC.709", "LOG-V3", "CINEMA", "NEUTRAL", "CUSTOM 1", "ADD +")
        "FRAME" -> listOf("16:9", "2.35:1", "1.85:1", "1:1", "4:3", "9:16")
        "PRESET" -> listOf("SAVE NEW", "READ", "FAV", "EXPORT")
        "WB" -> listOf("AUTO", "5600K", "3200K", "SUN", "SHADE", "CLOUD", "INCAND.", "FLUOR.", "FLASH", "K", "PRE")
        else -> emptyList()
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { item ->
                    val isSelected = item == currentValue
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isSelected) Color(0xFFFFB300) else Color.White.copy(alpha = 0.1f))
                            .clickable { onItemSelected(item) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            item, 
                            color = if (isSelected) Color.Black else Color.White, 
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonitoringPortrait(
    selectedMode: String?,
    onModeSelected: (String) -> Unit,
    currentIso: String,
    onIsoChanged: (String) -> Unit,
    currentShutter: String,
    currentAperture: String,
    currentWB: String,
    currentQuality: String,
    currentFPS: String,
    currentRes: String,
    isLutActive: Boolean,
    isFalseColorActive: Boolean,
    isAudioActive: Boolean,
    isWaveformActive: Boolean,
    isZebraActive: Boolean,
    isPeakingActive: Boolean,
    isFrameActive: Boolean,
    frameColor: Color,
    onFrameColorChanged: (Color) -> Unit,
    isFrameAlwaysOn: Boolean,
    onFrameAlwaysOnToggle: (Boolean) -> Unit,
    customRatioValue: Float,
    onCustomRatioChanged: (Float) -> Unit,
    selectedFrameRatio: String,
    shutterAngle: String,
    onFrameRatioChanged: (String) -> Unit,
    selectedLUT: String,
    onLUTChanged: (String) -> Unit,
    onLutToggle: (Boolean) -> Unit,
    onFrameToggle: (Boolean) -> Unit,
    activeTools: List<String>,
    onLongClick: (Int) -> Unit,
    isShutterAngleMode: Boolean,
    onShutterModeToggle: (Boolean) -> Unit,
    monitoringToolMode: Int
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Bottom
    ) {
        // Sélecteur central quand actif (Zone de réglages comme en Paysage)
        // Il apparaît JUSTE AU DESSUS de la barre de contrôles
        if (selectedMode != null) {
             Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        SettingsContent(
                            selectedMode = selectedMode,
                            currentIso = currentIso,
                            onIsoChanged = onIsoChanged,
                            isShutterAngleMode = isShutterAngleMode,
                            currentShutter = currentShutter,
                            currentAperture = currentAperture,
                            currentWB = currentWB,
                            currentQuality = currentQuality,
                            currentFPS = currentFPS,
                            currentRes = currentRes,
                            selectedLUT = selectedLUT,
                            onLUTChanged = onLUTChanged,
                            isLutActive = isLutActive,
                            onLutToggle = onLutToggle,
                            isFrameActive = isFrameActive,
                            onFrameToggle = onFrameToggle,
                            selectedFrameRatio = selectedFrameRatio,
                            shutterAngle = shutterAngle,
                            onFrameRatioChanged = onFrameRatioChanged,
                            frameColor = frameColor,
                            onFrameColorChanged = onFrameColorChanged,
                            isFrameAlwaysOn = isFrameAlwaysOn,
                            onFrameAlwaysOnToggle = onFrameAlwaysOnToggle,
                            customRatioValue = customRatioValue,
                            onCustomRatioChanged = onCustomRatioChanged,
                            isVertical = false
                        )
                    }
                    
                    SettingsBottomBar(
                        selectedMode = selectedMode,
                        isShutterAngleMode = isShutterAngleMode,
                        onShutterModeToggle = onShutterModeToggle
                    )
                }
            }
        }

        // Barre de bas : Grille de sélection
        // Hauteur fixée à 155dp (identique à la largeur de la barre en paysage)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
                .background(Color.Black.copy(alpha = 0.7f))
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "CONTROLS", 
                    color = Color.Gray, 
                    fontSize = 9.sp, 
                    fontWeight = FontWeight.Bold, 
                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                )
                
                // On sépare la liste en deux pour créer 2 rangées fixes
                val half = (activeTools.size + 1) / 2
                val firstRow = activeTools.take(half)
                val secondRow = activeTools.drop(half)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    firstRow.forEachIndexed { index, tool ->
                        val isSelected = selectedMode == tool || 
                            (tool == "LUT" && isLutActive) || 
                            (tool == "F.CLR" && isFalseColorActive) ||
                            (tool == "ZEBRA" && isZebraActive) ||
                            (tool == "WAVE" && isWaveformActive) ||
                            (tool == "AUDIO" && isAudioActive) ||
                            (tool == "PEAK" && isPeakingActive) ||
                            (tool == "FRAME" && isFrameActive)
                        
                        val value = when(tool) {
                            "SHUT" -> if (isShutterAngleMode) shutterAngle else currentShutter
                            "IRIS" -> currentAperture
                            "ISO" -> currentIso
                            "WB" -> currentWB
                            "QUAL" -> currentQuality
                            "FPS" -> currentFPS
                            "RES" -> currentRes
                            "FRAME" -> selectedFrameRatio
                            "WAVE" -> if (isWaveformActive) {
                                when(monitoringToolMode) {
                                    0 -> "WAVE"
                                    1 -> "HISTO"
                                    else -> "VECT"
                                }
                            } else "OFF"
                            else -> if (isSelected) "ON" else "OFF"
                        }

                        ControlButton(
                            label = tool,
                            value = value,
                            isSelected = isSelected,
                            onClick = { onModeSelected(tool) },
                            onLongClick = { onLongClick(index) }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    secondRow.forEachIndexed { index, tool ->
                        val globalIndex = index + half
                        val isSelected = selectedMode == tool || 
                            (tool == "LUT" && isLutActive) || 
                            (tool == "F.CLR" && isFalseColorActive) ||
                            (tool == "ZEBRA" && isZebraActive) ||
                            (tool == "WAVE" && isWaveformActive) ||
                            (tool == "AUDIO" && isAudioActive) ||
                            (tool == "PEAK" && isPeakingActive) ||
                            (tool == "FRAME" && isFrameActive)
                        
                        val value = when(tool) {
                            "SHUT" -> if (isShutterAngleMode) shutterAngle else currentShutter
                            "IRIS" -> currentAperture
                            "ISO" -> currentIso
                            "WB" -> currentWB
                            "QUAL" -> currentQuality
                            "FPS" -> currentFPS
                            "RES" -> currentRes
                            "FRAME" -> selectedFrameRatio
                            "WAVE" -> if (isWaveformActive) {
                                when(monitoringToolMode) {
                                    0 -> "WAVE"
                                    1 -> "HISTO"
                                    else -> "VECT"
                                }
                            } else "OFF"
                            else -> if (isSelected) "ON" else "OFF"
                        }

                        ControlButton(
                            label = tool,
                            value = value,
                            isSelected = isSelected,
                            onClick = { onModeSelected(tool) },
                            onLongClick = { onLongClick(globalIndex) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ControlButton(
    label: String,
    value: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .width(70.dp)
            .height(55.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) Color(0xFFFFB300).copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) Color(0xFFFFB300) else Color.Gray,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = if (isSelected) Color(0xFFFFB300) else Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        if (isSelected) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(width = 20.dp, height = 2.dp)
                    .background(Color(0xFFFFB300))
            )
        }
    }
}
