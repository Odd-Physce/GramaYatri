package com.gramayatri.app.ui.screens.routes

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.gramayatri.app.data.models.Stop
import com.gramayatri.app.ui.theme.*
import com.gramayatri.app.viewmodel.BusViewModel
import com.gramayatri.app.viewmodel.StopWithEta
import java.text.SimpleDateFormat
import java.util.*
import com.gramayatri.app.ui.utils.VoiceAssistant
import androidx.compose.ui.platform.LocalContext
import com.gramayatri.app.R
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteDetailScreen(
    routeId: String,
    viewModel: BusViewModel,
    onBack: () -> Unit
) {
    val stopsWithEta by viewModel.selectedRouteStopsWithEta.collectAsState()
    val pings        by viewModel.selectedRoutePings.collectAsState()
    val selectedRoute by viewModel.selectedRoute.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    // Get user info from current Firebase user (simplified)
    val currentUserId   = "user_123"
    val currentUserName = "You"

    var showPingDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val voiceAssistant = remember { VoiceAssistant(context) }
    var isVoiceEnabled by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.pingEvent.collect { message ->
            snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Short)
        }
    }

    // Voice announcement logic
    LaunchedEffect(stopsWithEta) {
        if (isVoiceEnabled) {
            val upcoming = stopsWithEta.firstOrNull { !it.isPassed && !it.isCurrent && it.etaMillis != null }
            upcoming?.let {
                val safeEtaMillis = it.etaMillis ?: System.currentTimeMillis()
                val mins = ((safeEtaMillis - System.currentTimeMillis()) / 60_000).coerceAtLeast(0)
                if (mins in 1..5) {
                    try {
                        voiceAssistant.speak("Bus arriving at ${it.stop.name} in $mins minutes")
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { voiceAssistant.shutdown() }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            selectedRoute?.name ?: "Route Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        if (selectedRoute?.source?.isNotEmpty() == true) {
                            Text(
                                "${selectedRoute?.source} → ${selectedRoute?.destination}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { isVoiceEnabled = !isVoiceEnabled }) {
                        Icon(
                            if (isVoiceEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                            null,
                            tint = if (isVoiceEnabled) AmberAccent else MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    IconButton(onClick = { /* TODO: favorite */ }) {
                        Icon(Icons.Outlined.FavoriteBorder, null, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenPrimary)
            )
        },
        floatingActionButton = {
            if (stopsWithEta.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showPingDialog = true },
                    containerColor = AmberAccent,
                    contentColor = Color.Black,
                    icon = { Icon(Icons.Filled.Campaign, null) },
                    text = { Text("Update Status", fontWeight = FontWeight.Bold) }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // ── Latest ping card ──────────────────────────────────────────────
            item {
                val latestPing = pings.firstOrNull()
                if (latestPing != null) {
                    LiveStatusCard(
                        reporterName = latestPing.reporterName,
                        pingType = latestPing.pingType,
                        timestamp = latestPing.timestamp,
                        delayMinutes = latestPing.delayMinutes
                    )
                } else {
                    NoPingsCard()
                }
            }

            // ── ETA summary row ───────────────────────────────────────────────
            val currentStop = stopsWithEta.firstOrNull { it.isCurrent }
            val nextUpcoming = stopsWithEta.firstOrNull { !it.isPassed && !it.isCurrent }

            if (currentStop != null || nextUpcoming != null) {
                item { EtaSummaryRow(currentStop = currentStop, nextUpcoming = nextUpcoming) }
            }

            // ── Section header ─────────────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Route, null, tint = GreenPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Route Timeline", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }

            // ── Timeline ───────────────────────────────────────────────────────
            itemsIndexed(stopsWithEta) { index, stopWithEta ->
                StopTimelineItem(
                    stopWithEta = stopWithEta,
                    isLast = index == stopsWithEta.size - 1
                )
            }

            // ── Recent reports ────────────────────────────────────────────────
            if (pings.isNotEmpty()) {
                item {
                    Text(
                        "Community Reports",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 8.dp)
                    )
                }
                items(pings.take(5)) { ping ->
                    CommunityReportRow(
                        reporterName = ping.reporterName,
                        pingType = ping.pingType,
                        timestamp = ping.timestamp
                    )
                }
            }
        }

        // Ping dialog
        if (showPingDialog && stopsWithEta.isNotEmpty()) {
            PingDialog(
                stops = stopsWithEta.map { it.stop },
                onDismiss = { showPingDialog = false },
                onPing = { stopId, type, delay ->
                    viewModel.sendPing(routeId, stopId, currentUserId, currentUserName, type, delay)
                    showPingDialog = false
                }
            )
        }
    }
}

@Composable
fun LiveStatusCard(reporterName: String, pingType: String, timestamp: Long, delayMinutes: Int) {
    val (bgColor, textColor, icon, statusText) = when (pingType) {
        "CANCELED" -> listOf(AlertRed.copy(0.1f), AlertRed, Icons.Filled.Cancel, "Bus Cancelled Today")
        "DELAYED"  -> listOf(DelayYellow.copy(0.1f), AmberDark, Icons.Filled.Warning, "Bus Delayed by ${delayMinutes}min")
        "ON_BUS"   -> listOf(GreenPrimary.copy(0.1f), GreenPrimary, Icons.Filled.DirectionsBus, "Someone on the bus reported")
        else       -> listOf(GreenPrimary.copy(0.1f), GreenPrimary, Icons.Filled.FiberManualRecord, "Bus location updated")
    }
    val minsAgo = ((System.currentTimeMillis() - timestamp) / 60_000).toInt().coerceAtLeast(0)

    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor as Color),
        border = BorderStroke(1.dp, (textColor as Color).copy(alpha = 0.3f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            // Animated live dot
            val pulse = rememberInfiniteTransition(label = "pulse")
            val scale by pulse.animateFloat(
                initialValue = 1f, targetValue = 1.3f,
                animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
                label = "dot"
            )
            Icon(
                icon as androidx.compose.ui.graphics.vector.ImageVector,
                null, tint = textColor,
                modifier = Modifier.size(24.dp).scale(scale)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(statusText as String, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = textColor)
                Text(
                    "Reported by $reporterName • ${if (minsAgo == 0) "just now" else "${minsAgo}m ago"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun NoPingsCard() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Info, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                "No recent updates — be the first to report!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun EtaSummaryRow(currentStop: StopWithEta?, nextUpcoming: StopWithEta?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (currentStop != null) {
            EtaCard(
                modifier = Modifier.weight(1f),
                label = "Bus Now At",
                stopName = currentStop.stop.name,
                etaText = "📍 Here",
                color = LiveGreen
            )
        }
        if (nextUpcoming?.etaMillis != null) {
            val mins = ((nextUpcoming.etaMillis - System.currentTimeMillis()) / 60_000).coerceAtLeast(0)
            EtaCard(
                modifier = Modifier.weight(1f),
                label = "Next Stop",
                stopName = nextUpcoming.stop.name,
                etaText = "~${mins}m",
                color = GreenPrimary
            )
        }
    }
}

@Composable
fun EtaCard(modifier: Modifier, label: String, stopName: String, etaText: String, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color.copy(alpha = 0.8f))
            Text(stopName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = color)
            Text(etaText, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = color)
        }
    }
}

@Composable
fun StopTimelineItem(stopWithEta: StopWithEta, isLast: Boolean) {
    val dotColor by animateColorAsState(
        targetValue = when {
            stopWithEta.isPassed  -> PassedGray
            stopWithEta.isCurrent -> LiveGreen
            else                  -> AmberAccent
        },
        label = "dot"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 16.dp)
    ) {
        // Timeline column
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(36.dp)
        ) {
            // Dot
            Box(
                modifier = Modifier
                    .padding(top = 16.dp)
                    .size(if (stopWithEta.isCurrent) 18.dp else 13.dp)
                    .clip(CircleShape)
                    .background(dotColor)
                    .then(
                        if (stopWithEta.isCurrent) Modifier.border(3.dp, LiveGreen.copy(alpha = 0.4f), CircleShape)
                        else Modifier
                    )
            )
            // Line
            if (!isLast) {
                Canvas(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .padding(top = 4.dp)
                ) {
                    drawLine(
                        color = if (stopWithEta.isPassed) PassedGray else Shimmer,
                        start = Offset(size.width / 2, 0f),
                        end = Offset(size.width / 2, size.height),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // Stop details
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp)
                .padding(vertical = 10.dp)
                .padding(bottom = if (isLast) 0.dp else 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stopWithEta.stop.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (stopWithEta.isCurrent) FontWeight.ExtraBold else FontWeight.Medium,
                    color = when {
                        stopWithEta.isPassed  -> PassedGray
                        stopWithEta.isCurrent -> GreenPrimary
                        else                  -> MaterialTheme.colorScheme.onSurface
                    }
                )
                if (stopWithEta.isCurrent) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(LiveGreen)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("LIVE", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(3.dp))

            val etaText = when {
                stopWithEta.isPassed -> "Already passed"
                stopWithEta.isCurrent && stopWithEta.etaMillis != null -> "🚌 Bus is here right now!"
                stopWithEta.etaMillis != null -> {
                    val mins = ((stopWithEta.etaMillis - System.currentTimeMillis()) / 60_000).coerceAtLeast(0)
                    val confPct = (stopWithEta.confidenceScore * 100).toInt()
                    "Arriving in ~${mins} min  •  ${confPct}% confidence"
                }
                else -> "Waiting for tracking data..."
            }
            Text(
                etaText,
                style = MaterialTheme.typography.bodySmall,
                color = when {
                    stopWithEta.isPassed  -> PassedGray
                    stopWithEta.isCurrent -> GreenDark
                    else                  -> TextSecondary
                },
                fontWeight = if (stopWithEta.isCurrent) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
fun CommunityReportRow(reporterName: String, pingType: String, timestamp: Long) {
    val (icon, color, label) = when (pingType) {
        "CANCELED"   -> listOf(Icons.Filled.Cancel, AlertRed, "Reported cancellation")
        "DELAYED"    -> listOf(Icons.Filled.Warning, DelayYellow, "Reported delay")
        "ON_BUS"     -> listOf(Icons.Filled.DirectionsBus, GreenPrimary, "I'm on the bus")
        else         -> listOf(Icons.Filled.Place, AmberAccent, "Bus passed me")
    }
    val minsAgo = ((System.currentTimeMillis() - timestamp) / 60_000).toInt().coerceAtLeast(0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background((color as Color).copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon as androidx.compose.ui.graphics.vector.ImageVector, null, tint = color, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label as String, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Text("by $reporterName", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Text(
            if (minsAgo == 0) "just now" else "${minsAgo}m ago",
            style = MaterialTheme.typography.labelSmall,
            color = PassedGray
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PingDialog(
    stops: List<Stop>,
    onDismiss: () -> Unit,
    onPing: (String, String, Int) -> Unit
) {
    var selectedStopId by remember { mutableStateOf(stops.firstOrNull()?.stopId ?: "") }
    var selectedPingType by remember { mutableStateOf("PASSED_ME") }
    var delayMinutes by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Campaign, null, tint = AmberAccent)
                Spacer(Modifier.width(8.dp))
                Text("Report Bus Status", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                // Ping type selection
                item {
                    Text("What is the bus status?", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                }
                val pingTypes = listOf(
                    Triple("PASSED_ME", "Bus just passed me", Icons.Filled.Place),
                    Triple("ON_BUS", "I'm currently on the bus", Icons.Filled.DirectionsBus),
                    Triple("DELAYED", "Bus is delayed", Icons.Filled.Warning),
                    Triple("CANCELED", "Bus is cancelled today", Icons.Filled.Cancel)
                )
                items(pingTypes) { (type, label, icon) ->
                    val isSelected = selectedPingType == type
                    val borderColor = if (isSelected) GreenPrimary else Color.Transparent
                    val bgColor = if (isSelected) GreenSurface else MaterialTheme.colorScheme.surfaceVariant
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bgColor)
                            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                            .clickable { selectedPingType = type }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedPingType = type },
                            colors = RadioButtonDefaults.colors(selectedColor = GreenPrimary)
                        )
                        Icon(icon, null, tint = if (isSelected) GreenPrimary else PassedGray, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            label,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (type == "CANCELED") AlertRed else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Delay minutes (only for DELAYED type)
                if (selectedPingType == "DELAYED") {
                    item {
                        Spacer(Modifier.height(10.dp))
                        Text("Delay duration:", style = MaterialTheme.typography.labelMedium)
                        Slider(
                            value = delayMinutes.toFloat(),
                            onValueChange = { delayMinutes = it.toInt() },
                            valueRange = 5f..60f,
                            steps = 10,
                            colors = SliderDefaults.colors(thumbColor = AmberAccent, activeTrackColor = AmberAccent)
                        )
                        Text("$delayMinutes minutes", style = MaterialTheme.typography.labelSmall, color = AmberDark)
                    }
                }

                // Stop selection (hide for CANCELED)
                if (selectedPingType != "CANCELED") {
                    item {
                        Spacer(Modifier.height(12.dp))
                        Text("At which stop?", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Spacer(Modifier.height(6.dp))
                    }
                    items(stops) { stop ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedStopId = stop.stopId }
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = stop.stopId == selectedStopId,
                                onClick = { selectedStopId = stop.stopId },
                                colors = RadioButtonDefaults.colors(selectedColor = GreenPrimary)
                            )
                            Text(stop.name, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onPing(selectedStopId, selectedPingType, delayMinutes) },
                colors = ButtonDefaults.buttonColors(containerColor = AmberAccent),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Filled.Send, null, tint = Color.Black)
                Spacer(Modifier.width(6.dp))
                Text("Submit Report", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}

// Helpers
fun formatTime(timeMillis: Long): String =
    SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(timeMillis))
