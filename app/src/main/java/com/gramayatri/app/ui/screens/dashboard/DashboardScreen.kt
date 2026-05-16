package com.gramayatri.app.ui.screens.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.gramayatri.app.data.models.Alert
import com.gramayatri.app.data.models.Route
import com.gramayatri.app.data.models.UserProfile
import com.gramayatri.app.ui.theme.*
import com.gramayatri.app.viewmodel.AlertViewModel
import com.gramayatri.app.viewmodel.AuthViewModel
import com.gramayatri.app.viewmodel.BusUiState
import com.gramayatri.app.viewmodel.BusViewModel
import java.text.SimpleDateFormat
import java.util.*
import com.gramayatri.app.R
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    busViewModel: BusViewModel,
    authViewModel: AuthViewModel,
    alertViewModel: AlertViewModel,
    onRouteSelected: (String) -> Unit,
    onNavigateToRoutes: () -> Unit,
    onNavigateToAlerts: () -> Unit
) {
    val uiState   by busViewModel.uiState.collectAsState()
    val routes    by busViewModel.routes.collectAsState()
    val isRefresh by busViewModel.isRefreshing.collectAsState()
    val userProfile  by authViewModel.userProfile.collectAsState()
    val alerts    by alertViewModel.activeAlerts.collectAsState()

    val pullRefreshState = rememberPullToRefreshState()
    if (pullRefreshState.isRefreshing) {
        LaunchedEffect(true) {
            busViewModel.refresh()
            pullRefreshState.endRefresh()
        }
    }

    val lastUpdated = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()) }
    val isOffline = uiState is BusUiState.Offline

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                    Text(
                        stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            "Community Transit Tracker",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                },
                actions = {
                    if (isOffline) {
                        SuggestionChip(
                            onClick = {},
                            label = { Text(stringResource(id = R.string.app_name), color = Color.White, style = MaterialTheme.typography.labelSmall) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = AlertOrange,
                                labelColor = Color.White
                            ),
                            border = SuggestionChipDefaults.suggestionChipBorder(
                                enabled = true,
                                borderColor = Color.Transparent
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    IconButton(onClick = onNavigateToAlerts) {
                        BadgedBox(badge = {
                            if (alerts.isNotEmpty()) Badge { Text(alerts.size.toString()) }
                        }) {
                            Icon(Icons.Filled.NotificationsActive, null, tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenPrimary)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(pullRefreshState.nestedScrollConnection)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // ── Greeting header ───────────────────────────────────────────
                item {
                    UserGreetingHeader(
                        profile = userProfile,
                        lastUpdated = lastUpdated
                    )
                }

                // ── Active alerts banner ──────────────────────────────────────
                if (alerts.isNotEmpty()) {
                    item { AlertsBanner(alerts = alerts.take(2), onClick = onNavigateToAlerts) }
                }

                // ── Stats row ─────────────────────────────────────────────────
                item {
                    StatsRow(
                        routeCount = routes.size,
                        contributionCount = userProfile?.contributionCount ?: 0,
                        reputationScore = userProfile?.reputationScore ?: 100
                    )
                }

                // ── Available routes ──────────────────────────────────────────
                item {
                    SectionHeader(
                        title = stringResource(R.string.available_routes),
                        actionLabel = stringResource(R.string.see_all),
                        onAction = onNavigateToRoutes
                    )
                }

                when (uiState) {
                    is BusUiState.Loading -> item { LoadingRouteCards() }
                    is BusUiState.Empty   -> item { EmptyRoutesCard() }
                    is BusUiState.Error   -> item { ErrorCard((uiState as BusUiState.Error).message) { busViewModel.refresh() } }
                    else -> {
                        items(routes.take(4)) { route ->
                            DashboardRouteCard(route = route, onClick = { onRouteSelected(route.routeId) })
                        }
                    }
                }

                // ── Quick actions ─────────────────────────────────────────────
                item { 
                    QuickActionsSection(
                        onNavigateToRoutes = onNavigateToRoutes,
                        onSosClick = { /* Implement real SOS logic like SMS */ }
                    ) 
                }

                // ── Daily Insights ────────────────────────────────────────────
                item { DailyInsightsSection() }

                // ── Community tip ─────────────────────────────────────────────
                item { CommunityTipCard(profile = userProfile) }
            }

            PullToRefreshContainer(
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = padding.calculateTopPadding()),
                containerColor = GreenPrimary,
                contentColor = Color.White
            )
        }
    }
}

@Composable
private fun UserGreetingHeader(profile: UserProfile?, lastUpdated: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(GreenPrimary, GreenLight, GreenSurface)))
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (profile?.name?.firstOrNull() ?: "G").toString().uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        "Namaste, ${profile?.name?.split(" ")?.firstOrNull() ?: "Traveller"}! 🙏",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (profile?.village?.isNotEmpty() == true) profile.village
                        else stringResource(R.string.last_updated, lastUpdated),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Badge chip
            val badge = profile?.badge ?: "Newcomer"
            val badgeColor = when (badge) {
                "Champion"    -> AmberDark
                "Trusted"     -> Color(0xFF1565C0)
                "Contributor" -> GreenDark
                else          -> PassedGray
            }
            SuggestionChip(
                onClick = {},
                label = { Text("⭐ $badge", color = badgeColor, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold) },
                colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color.White)
            )
        }
    }
}

@Composable
private fun AlertsBanner(alerts: List<Alert>, onClick: () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        alerts.forEach { alert ->
            val bgColor = when (alert.severity) {
                "CRITICAL" -> AlertRed.copy(alpha = 0.1f)
                "HIGH"     -> AlertOrange.copy(alpha = 0.1f)
                else       -> DelayYellow.copy(alpha = 0.1f)
            }
            val iconColor = when (alert.severity) {
                "CRITICAL" -> AlertRed
                "HIGH"     -> AlertOrange
                else       -> DelayYellow
            }
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable(onClick = onClick),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = bgColor),
                border = BorderStroke(1.dp, iconColor.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Warning, null, tint = iconColor, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            alert.routeName.ifEmpty { alertTypeLabel(alert.type) },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            alert.message.ifEmpty { alertTypeLabel(alert.type) },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Filled.ChevronRight, null, tint = iconColor, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun StatsRow(routeCount: Int, contributionCount: Int, reputationScore: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(Modifier.weight(1f), stringResource(R.string.app_name), "$routeCount", Icons.Filled.Route, GreenPrimary)
        StatCard(Modifier.weight(1f), "Reports", "$contributionCount", Icons.Filled.Campaign, AmberAccent)
        StatCard(Modifier.weight(1f), "Reputation", "$reputationScore", Icons.Filled.Star, Color(0xFF7C3AED))
    }
}

@Composable
private fun StatCard(modifier: Modifier, label: String, value: String, icon: ImageVector, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SectionHeader(title: String, actionLabel: String, onAction: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        TextButton(onClick = onAction) {
            Text(actionLabel, color = GreenPrimary, fontWeight = FontWeight.SemiBold)
            Icon(Icons.Filled.ChevronRight, null, tint = GreenPrimary, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun DashboardRouteCard(route: Route, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(GreenSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.DirectionsBus, null, tint = GreenPrimary, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(route.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    buildString {
                        if (route.source.isNotEmpty()) append("${route.source} → ${route.destination}")
                        else append("${route.stops.size} stops connected")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // Live dot
            Box(
                modifier = Modifier.size(10.dp).clip(CircleShape).background(LiveGreen)
            )
        }
    }
}

@Composable
private fun LoadingRouteCards() {
    repeat(3) {
        Card(
            modifier = Modifier.fillMaxWidth().height(80.dp).padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Shimmer)
        ) {}
    }
}

@Composable
private fun EmptyRoutesCard() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = GreenSurface)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.Route, null, tint = GreenPrimary, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(8.dp))
            Text("No routes available", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text("Routes will appear here once added by admin", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
private fun ErrorCard(message: String, onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.WifiOff, null, tint = AlertRed, modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(8.dp))
            Text("Connection error", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = AlertRed)
            Text(message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onRetry, border = BorderStroke(1.dp, AlertRed)) {
                Text("Retry", color = AlertRed)
            }
        }
    }
}

@Composable
private fun QuickActionsSection(onNavigateToRoutes: () -> Unit, onSosClick: () -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Quick Actions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickActionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Search,
                label = "Find Route",
                color = GreenPrimary,
                onClick = onNavigateToRoutes
            )
            QuickActionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Campaign,
                label = stringResource(R.string.bus_passed),
                color = AmberAccent,
                onClick = onNavigateToRoutes
            )
            QuickActionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Sos,
                label = stringResource(R.string.emergency_sos),
                color = AlertRed,
                onClick = onSosClick
            )
        }
    }
}

@Composable
private fun DailyInsightsSection() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Daily Insights 📊", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                InsightItem(Icons.Filled.TrendingUp, "Busiest", "Route 4A", GreenPrimary)
                VerticalDivider(modifier = Modifier.height(40.dp).padding(horizontal = 8.dp))
                InsightItem(Icons.Filled.CheckCircle, "Reliable", "Route 2B", Color(0xFF1565C0))
                VerticalDivider(modifier = Modifier.height(40.dp).padding(horizontal = 8.dp))
                InsightItem(Icons.Filled.Timer, "Avg Delay", "12m", AlertOrange)
            }
        }
    }
}

@Composable
private fun InsightItem(icon: ImageVector, label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun QuickActionCard(modifier: Modifier, icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = color)
        }
    }
}

@Composable
private fun CommunityTipCard(profile: UserProfile?) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = GreenSurface)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Lightbulb, null, tint = AmberAccent, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Community Tip 💡", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AmberDark)
                Text(
                    "Tap a route → press Update Status to report bus location. Your reports help the whole village!",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

private fun alertTypeLabel(type: String) = when (type) {
    "DELAY"     -> "Bus delayed"
    "CANCEL"    -> "Bus cancelled"
    "BREAKDOWN" -> "Bus breakdown"
    "DIVERSION" -> "Route diverted"
    "TRAFFIC"   -> "Heavy traffic"
    "WEATHER"   -> "Weather disruption"
    else        -> type
}
