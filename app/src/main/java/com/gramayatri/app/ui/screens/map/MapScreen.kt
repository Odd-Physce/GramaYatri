package com.gramayatri.app.ui.screens.map

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.gramayatri.app.ui.theme.*
import com.gramayatri.app.viewmodel.BusViewModel

@OptIn(ExperimentalMaterial3Api::class, MapsComposeExperimentalApi::class)
@Composable
fun MapScreen(
    routeId: String,
    viewModel: BusViewModel
) {
    val stopsWithEta by viewModel.selectedRouteStopsWithEta.collectAsState()
    val selectedRoute by viewModel.selectedRoute.collectAsState()

    val defaultLocation = LatLng(15.8281, 78.0373) // Karnataka/AP region
    val firstStop = stopsWithEta.firstOrNull()?.stop
    val startLocation = if (firstStop != null && firstStop.lat != 0.0)
        LatLng(firstStop.lat, firstStop.lng)
    else defaultLocation

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(startLocation, 11f)
    }

    val currentStop = stopsWithEta.firstOrNull { it.isCurrent }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            uiSettings = MapUiSettings(
                zoomControlsEnabled = true,
                myLocationButtonEnabled = false
            ),
            properties = MapProperties(
                mapType = MapType.NORMAL,
                isTrafficEnabled = false
            )
        ) {
            val polylinePoints = mutableListOf<LatLng>()

            stopsWithEta.forEach { stopWithEta ->
                val stop = stopWithEta.stop
                if (stop.lat != 0.0 && stop.lng != 0.0) {
                    val latLng = LatLng(stop.lat, stop.lng)
                    polylinePoints.add(latLng)

                    Marker(
                        state = MarkerState(position = latLng),
                        title = stop.name,
                        snippet = when {
                            stopWithEta.isCurrent -> "🚌 Bus is HERE!"
                            stopWithEta.isPassed  -> "✅ Bus passed"
                            stopWithEta.etaMillis != null -> {
                                val mins = ((stopWithEta.etaMillis - System.currentTimeMillis()) / 60_000).coerceAtLeast(0)
                                "ETA: ~${mins} min"
                            }
                            else -> "Waiting for data"
                        }
                    )
                }
            }

            if (polylinePoints.isNotEmpty()) {
                Polyline(
                    points = polylinePoints,
                    color = GreenPrimary,
                    width = 8f,
                    geodesic = true
                )
            }
        }

        // Route info overlay
        Column(modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp)) {
            if (selectedRoute != null) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.DirectionsBus, null, tint = GreenPrimary, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            selectedRoute?.name ?: "Route Map",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Current bus location chip
        if (currentStop != null) {
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp, start = 20.dp, end = 20.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = LiveGreen),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.FiberManualRecord, null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Bus is Live at", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                        Text(currentStop.stop.name, color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp, start = 20.dp, end = 20.dp),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Info, null, tint = PassedGray, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${stopsWithEta.size} stops shown • Tap markers for ETA",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}
