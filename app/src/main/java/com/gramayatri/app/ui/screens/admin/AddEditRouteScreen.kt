package com.gramayatri.app.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gramayatri.app.data.models.Route
import com.gramayatri.app.data.models.Stop
import com.gramayatri.app.ui.theme.AlertRed
import com.gramayatri.app.ui.theme.GreenPrimary
import com.gramayatri.app.viewmodel.BusViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditRouteScreen(
    routeId: String?,
    busViewModel: BusViewModel,
    onBack: () -> Unit
) {
    val routes by busViewModel.routes.collectAsState()
    val existingRoute = routeId?.let { id -> routes.find { it.routeId == id } }

    var name by remember { mutableStateOf(existingRoute?.name ?: "") }
    var source by remember { mutableStateOf(existingRoute?.source ?: "") }
    var destination by remember { mutableStateOf(existingRoute?.destination ?: "") }
    var isActive by remember { mutableStateOf(existingRoute?.isActive ?: true) }

    // Use a list of stops that we can edit
    var stopsList by remember {
        mutableStateOf(
            existingRoute?.stops?.values?.sortedBy { it.order } ?: emptyList()
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (routeId == null) "Add Route" else "Edit Route",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val updatedRoute = Route(
                                routeId = routeId ?: UUID.randomUUID().toString(),
                                name = name,
                                source = source,
                                destination = destination,
                                isActive = isActive,
                                stops = stopsList.mapIndexed { index, stop ->
                                    stop.stopId to stop.copy(order = index)
                                }.toMap()
                            )
                            busViewModel.saveRoute(updatedRoute)
                            onBack()
                        }
                    ) {
                        Icon(Icons.Filled.Save, null, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenPrimary)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Route Name (e.g. 104A)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = source,
                        onValueChange = { source = it },
                        label = { Text("Source Village") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = destination,
                        onValueChange = { destination = it },
                        label = { Text("Destination Town") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Is Route Active?", style = MaterialTheme.typography.titleSmall)
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = GreenPrimary, checkedTrackColor = GreenPrimary.copy(alpha = 0.5f))
                    )
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Bus Stops", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    TextButton(onClick = {
                        val newStop = Stop(stopId = UUID.randomUUID().toString(), name = "New Stop", order = stopsList.size)
                        stopsList = stopsList + newStop
                    }) {
                        Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Stop")
                    }
                }
            }

            itemsIndexed(stopsList) { index, stop ->
                StopEditCard(
                    stop = stop,
                    index = index,
                    onStopChange = { updated ->
                        stopsList = stopsList.toMutableList().apply { set(index, updated) }
                    },
                    onRemove = {
                        stopsList = stopsList.toMutableList().apply { removeAt(index) }
                    }
                )
            }
        }
    }
}

@Composable
fun StopEditCard(stop: Stop, index: Int, onStopChange: (Stop) -> Unit, onRemove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${index + 1}.", fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                OutlinedTextField(
                    value = stop.name,
                    onValueChange = { onStopChange(stop.copy(name = it)) },
                    label = { Text("Stop Name") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                IconButton(onClick = onRemove) {
                    Icon(Icons.Filled.Delete, null, tint = AlertRed)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = stop.lat.takeIf { it != 0.0 }?.toString() ?: "",
                    onValueChange = { onStopChange(stop.copy(lat = it.toDoubleOrNull() ?: 0.0)) },
                    label = { Text("Lat (Opt)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = stop.lng.takeIf { it != 0.0 }?.toString() ?: "",
                    onValueChange = { onStopChange(stop.copy(lng = it.toDoubleOrNull() ?: 0.0)) },
                    label = { Text("Lng (Opt)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
