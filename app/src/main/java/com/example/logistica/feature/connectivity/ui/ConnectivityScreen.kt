package com.example.logistica.feature.connectivity.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.logistica.core.ui.CityMap
import com.example.logistica.core.ui.StepControls

@Composable
fun ConnectivityScreen(
    viewModel: ConnectivityViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val zoneMap = state.graph.zones.associateBy { it.id }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // Top Card: Summary & Analyze Button (zIndex 1f guarantees rendering above native MapView)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(1f)
                .padding(bottom = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Grupos de Zonas: ${state.totalGroups}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Zonas aisladas: ${if (state.isolatedZones.isEmpty()) "Ninguna" else state.isolatedZones.joinToString(", ")}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Button(
                        onClick = { viewModel.analyzeConnectivity() }
                    ) {
                        Text("Analizar conectividad")
                    }
                }
            }
        }

        // City Map (clipToBounds keeps native MapView strictly inside this container)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clipToBounds()
        ) {
            CityMap(
                zones = state.graph.zones,
                roads = state.graph.roads,
                highlightedRoads = state.highlightedRoads,
                routeZoneIds = state.highlightedZoneIds.toList(),
                selectedZoneIds = state.selectedZoneId?.let { setOf(it) } ?: emptySet(),
                zoneColors = state.zoneColors,
                onZoneTap = { zoneId -> viewModel.selectZone(zoneId) },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Step Controls for Algorithm Animation
        StepControls(
            stepPlayer = viewModel.stepPlayer,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Bottom List: Streets / Roads with Switch to block/unblock
        Text(
            text = "Control de Calles y Vías (Bloquear / Desbloquear):",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(state.graph.roads) { road ->
                val fromName = zoneMap[road.fromId]?.name ?: "Zona ${road.fromId}"
                val toName = zoneMap[road.toId]?.name ?: "Zona ${road.toId}"
                val isBlocked = state.blockedRoads.contains(road.fromId to road.toId) ||
                        state.blockedRoads.contains(road.toId to road.fromId)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isBlocked)
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                        else
                            MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$fromName ↔ $toName",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Distancia: ${road.distanceKm} km | Estado: ${if (isBlocked) "Bloqueada" else "Activa"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isBlocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isBlocked,
                            onCheckedChange = {
                                viewModel.toggleRoadBlock(road.fromId, road.toId)
                            }
                        )
                    }
                }
            }
        }
    }
}
