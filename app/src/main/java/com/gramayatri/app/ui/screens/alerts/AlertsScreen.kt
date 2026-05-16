package com.gramayatri.app.ui.screens.alerts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.gramayatri.app.data.models.Alert
import com.gramayatri.app.data.models.Route
import com.gramayatri.app.ui.theme.*
import com.gramayatri.app.viewmodel.AlertViewModel
import com.gramayatri.app.viewmodel.AuthViewModel
import com.gramayatri.app.viewmodel.BusViewModel
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    alertViewModel: AlertViewModel,
    busViewModel: BusViewModel,
    authViewModel: AuthViewModel
) {
    val alerts    by alertViewModel.alerts.collectAsState()
    val isLoading by alertViewModel.isLoading.collectAsState()
    val routes    by busViewModel.routes.collectAsState()
    val userProfile by authViewModel.userProfile.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showSubmitSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        alertViewModel.submitEvent.collectLatest {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Alerts", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenPrimary),
                actions = {
                    IconButton(onClick = { showSubmitSheet = true }) {
                        Icon(Icons.Filled.AddAlert, null, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showSubmitSheet = true },
                containerColor = AlertRed,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.AddAlert, null)
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GreenPrimary)
            }
        } else if (alerts.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.NotificationsNone, null, tint = PassedGray, modifier = Modifier.size(80.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No active alerts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("All routes are running smoothly!", color = TextSecondary)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                // Critical alerts header
                val critical = alerts.filter { it.severity == "CRITICAL" || it.severity == "HIGH" }
                if (critical.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.ErrorOutline, null, tint = AlertRed, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Critical Alerts", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = AlertRed)
                        }
                    }
                    items(critical, key = { it.alertId }) { alert ->
                        AlertCard(alert = alert)
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }

                val others = alerts.filter { it.severity != "CRITICAL" && it.severity != "HIGH" }
                if (others.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Info, null, tint = GreenPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Community Reports", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    items(others, key = { it.alertId }) { alert ->
                        AlertCard(alert = alert)
                    }
                }
            }
        }

        // Submit alert bottom sheet
        if (showSubmitSheet) {
            SubmitAlertBottomSheet(
                routes = routes,
                userId = userProfile?.userId ?: "",
                userName = userProfile?.name ?: "Anonymous",
                onDismiss = { showSubmitSheet = false },
                onSubmit = { alert ->
                    alertViewModel.submitAlert(alert)
                    showSubmitSheet = false
                }
            )
        }
    }
}

@Composable
fun AlertCard(alert: Alert) {
    val (bgColor, accentColor, icon) = when (alert.type) {
        "CANCEL"    -> listOf(AlertRed.copy(0.07f), AlertRed, Icons.Filled.Cancel)
        "DELAY"     -> listOf(DelayYellow.copy(0.07f), AmberDark, Icons.Filled.Warning)
        "BREAKDOWN" -> listOf(AlertOrange.copy(0.07f), AlertOrange, Icons.Filled.BuildCircle)
        "DIVERSION" -> listOf(Color(0xFF1565C0).copy(0.07f), Color(0xFF1565C0), Icons.Filled.AltRoute)
        "TRAFFIC"   -> listOf(DelayYellow.copy(0.07f), AmberAccent, Icons.Filled.Traffic)
        else        -> listOf(GreenPrimary.copy(0.07f), GreenPrimary, Icons.Filled.Info)
    }
    val minsAgo = ((System.currentTimeMillis() - alert.timestamp) / 60_000).toInt().coerceAtLeast(0)
    val severityChipColor = when (alert.severity) {
        "CRITICAL" -> AlertRed
        "HIGH"     -> AlertOrange
        "MEDIUM"   -> DelayYellow
        else       -> PassedGray
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor as Color),
        border = BorderStroke(1.dp, (accentColor as Color).copy(alpha = 0.25f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon as ImageVector, null, tint = accentColor, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        alertTypeLabel(alert.type),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(severityChipColor.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(alert.severity, style = MaterialTheme.typography.labelSmall, color = severityChipColor, fontWeight = FontWeight.Bold)
                    }
                }
                if (alert.routeName.isNotEmpty()) {
                    Text(alert.routeName, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                if (alert.message.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(alert.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "By ${alert.reporterName} • ${if (minsAgo < 60) "${minsAgo}m ago" else "${minsAgo / 60}h ago"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PassedGray
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitAlertBottomSheet(
    routes: List<Route>,
    userId: String,
    userName: String,
    onDismiss: () -> Unit,
    onSubmit: (Alert) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedRouteId by remember { mutableStateOf("") }
    var selectedRouteName by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("DELAY") }
    var selectedSeverity by remember { mutableStateOf("MEDIUM") }
    var message by remember { mutableStateOf("") }

    val alertTypes = listOf(
        "DELAY" to "Bus Delay",
        "CANCEL" to "Cancellation",
        "BREAKDOWN" to "Bus Breakdown",
        "DIVERSION" to "Route Diversion",
        "TRAFFIC" to "Heavy Traffic",
        "WEATHER" to "Weather Issue"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Report an Alert", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Help your community stay informed", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(20.dp))

            // Route selection
            if (routes.isNotEmpty()) {
                Text("Select Route", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                routes.take(5).forEach { route ->
                    val isSelected = route.routeId == selectedRouteId
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedRouteId = route.routeId; selectedRouteName = route.name },
                        label = { Text(route.name, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.padding(end = 6.dp, bottom = 6.dp),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GreenSurface, selectedLabelColor = GreenPrimary)
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            // Alert type
            Text("Alert Type", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Spacer(Modifier.height(8.dp))
            LazyVerticalGrid(
                columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
                modifier = Modifier.height(160.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(alertTypes.size) { i ->
                    val (type, label) = alertTypes[i]
                    val isSelected = selectedType == type
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedType = type },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenSurface,
                            selectedLabelColor = GreenPrimary
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Message
            Text("Additional Details (optional)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                placeholder = { Text("E.g., Bus broke down near the bridge...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenPrimary)
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    onSubmit(
                        Alert(
                            routeId = selectedRouteId,
                            routeName = selectedRouteName,
                            type = selectedType,
                            message = message,
                            reportedBy = userId,
                            reporterName = userName,
                            timestamp = System.currentTimeMillis(),
                            isActive = true,
                            severity = selectedSeverity
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
            ) {
                Icon(Icons.Filled.AddAlert, null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Submit Alert", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

private fun alertTypeLabel(type: String) = when (type) {
    "DELAY"     -> "🕐 Bus Delay"
    "CANCEL"    -> "❌ Cancelled"
    "BREAKDOWN" -> "🔧 Breakdown"
    "DIVERSION" -> "↗️ Diverted"
    "TRAFFIC"   -> "🚦 Heavy Traffic"
    "WEATHER"   -> "🌧 Weather Issue"
    else        -> type
}
