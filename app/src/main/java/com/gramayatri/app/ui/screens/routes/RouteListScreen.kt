package com.gramayatri.app.ui.screens.routes

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.gramayatri.app.data.models.Route
import com.gramayatri.app.ui.theme.*
import com.gramayatri.app.viewmodel.BusUiState
import com.gramayatri.app.viewmodel.BusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteListScreen(
    viewModel: BusViewModel,
    onRouteSelected: (String) -> Unit
) {
    val routes    by viewModel.routes.collectAsState()
    val uiState   by viewModel.uiState.collectAsState()
    val isRefresh by viewModel.isRefreshing.collectAsState()

    var searchQuery by remember { mutableStateOf("") }

    val filteredRoutes = remember(routes, searchQuery) {
        if (searchQuery.isBlank()) routes
        else routes.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.source.contains(searchQuery, ignoreCase = true) ||
            it.destination.contains(searchQuery, ignoreCase = true)
        }
    }

    val pullRefreshState = rememberPullToRefreshState()
    if (pullRefreshState.isRefreshing) {
        LaunchedEffect(true) {
            viewModel.refresh()
            pullRefreshState.endRefresh()
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text("Routes", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenPrimary)
                )
                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search routes, villages...") },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, null)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GreenPrimary)
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    singleLine = true
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(pullRefreshState.nestedScrollConnection)
                .padding(padding)
        ) {
            when (uiState) {
                is BusUiState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = GreenPrimary)
                        Spacer(Modifier.height(12.dp))
                        Text("Loading routes...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                is BusUiState.Empty -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Filled.Route, null, tint = PassedGray, modifier = Modifier.size(72.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("No routes found", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Routes will appear here once the admin adds them.", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                }
                is BusUiState.Offline -> {
                    RouteList(routes = filteredRoutes, onRouteSelected = onRouteSelected, isOffline = true)
                }
                else -> {
                    if (filteredRoutes.isEmpty() && searchQuery.isNotBlank()) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.SearchOff, null, tint = PassedGray, modifier = Modifier.size(56.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("No routes match \"$searchQuery\"", fontWeight = FontWeight.Medium)
                        }
                    } else {
                        RouteList(routes = filteredRoutes, onRouteSelected = onRouteSelected, isOffline = false)
                    }
                }
            }

            PullToRefreshContainer(
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = GreenPrimary,
                contentColor = Color.White
            )
        }
    }
}

@Composable
private fun RouteList(routes: List<Route>, onRouteSelected: (String) -> Unit, isOffline: Boolean) {
    LazyColumn(
        contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
    ) {
        if (isOffline) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AlertOrange.copy(alpha = 0.1f))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.WifiOff, null, tint = AlertOrange, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Showing cached data • Offline mode", style = MaterialTheme.typography.labelSmall, color = AlertOrange)
                }
            }
        }
        items(routes, key = { it.routeId }) { route ->
            EnhancedRouteCard(route = route, onClick = { onRouteSelected(route.routeId) })
        }
    }
}

@Composable
fun EnhancedRouteCard(route: Route, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 7.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(GreenPrimary, GreenLight))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.DirectionsBus, null, tint = Color.White, modifier = Modifier.size(30.dp))
                }

                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(route.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                    if (route.source.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(route.source, style = MaterialTheme.typography.bodySmall, color = TextSecondary, fontWeight = FontWeight.Medium)
                            Icon(Icons.Filled.ArrowRightAlt, null, tint = GreenPrimary, modifier = Modifier.size(18.dp))
                            Text(route.destination, style = MaterialTheme.typography.bodySmall, color = GreenPrimary, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Icon(Icons.Filled.ChevronRight, null, tint = PassedGray)
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = Divider)
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Stops chip
                RouteInfoChip(
                    icon = Icons.Filled.Place,
                    label = "${route.stops.size} stops",
                    color = GreenPrimary
                )
                // Live chip
                RouteInfoChip(
                    icon = Icons.Filled.FiberManualRecord,
                    label = "Live",
                    color = LiveGreen
                )
            }
        }
    }
}

@Composable
private fun RouteInfoChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.SemiBold)
    }
}
