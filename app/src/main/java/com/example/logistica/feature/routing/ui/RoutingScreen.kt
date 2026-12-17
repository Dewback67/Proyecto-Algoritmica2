package com.example.logistica.feature.routing.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.logistica.core.ui.CityMap
import com.example.logistica.core.ui.StepControls

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutingScreen(
    viewModel: RoutingViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val zoneMap = state.graph.zones.associateBy { it.id }

    var originExpanded by remember { mutableStateOf(false) }
    var destExpanded by remember { mutableStateOf(false) }

    val originName = state.originZoneId?.let { zoneMap[it]?.name } ?: "Seleccionar origen..."
    val destName = state.destinationZoneId?.let { zoneMap[it]?.name } ?: "Seleccionar destino..."

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // Tarjeta de Control: Origen, Destino, Selector de Modo y Botón Calcular (zIndex 1f para superponer sobre MapView)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(1f)
                .padding(bottom = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Planificador de Rutas (Dijkstra)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Selector de modo táctil en mapa
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tocar mapa asigna:", style = MaterialTheme.typography.bodySmall)
                    FilterChip(
                        selected = state.selectionMode == SelectionMode.ORIGIN,
                        onClick = { viewModel.setSelectionMode(SelectionMode.ORIGIN) },
                        label = { Text("Origen") }
                    )
                    FilterChip(
                        selected = state.selectionMode == SelectionMode.DESTINATION,
                        onClick = { viewModel.setSelectionMode(SelectionMode.DESTINATION) },
                        label = { Text("Destino") }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Dropdowns para Origen y Destino
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = originExpanded,
                        onExpandedChange = { originExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = originName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Origen") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = originExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = originExpanded,
                            onDismissRequest = { originExpanded = false }
                        ) {
                            state.graph.zones.forEach { zone ->
                                DropdownMenuItem(
                                    text = { Text(zone.name) },
                                    onClick = {
                                        viewModel.setOrigin(zone.id)
                                        originExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = destExpanded,
                        onExpandedChange = { destExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = destName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Destino") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = destExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = destExpanded,
                            onDismissRequest = { destExpanded = false }
                        ) {
                            state.graph.zones.forEach { zone ->
                                DropdownMenuItem(
                                    text = { Text(zone.name) },
                                    onClick = {
                                        viewModel.setDestination(zone.id)
                                        destExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (state.totalKm != null) {
                            Text(
                                text = "Distancia total: ${"%.1f".format(state.totalKm)} km",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        } else if (state.errorMessage != null) {
                            Text(
                                text = state.errorMessage ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            Text(
                                text = "Seleccione origen y destino",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.calculateRoute() }
                    ) {
                        Text("Calcular ruta")
                    }
                }
            }
        }

        // Mapa de la ciudad (clipToBounds restringe el MapView al contenedor)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clipToBounds()
        ) {
            val selectedIds = setOfNotNull(state.originZoneId, state.destinationZoneId) + state.highlightedZoneIds
            val zoneColors = mutableMapOf<Int, Color>()
            state.originZoneId?.let { zoneColors[it] = Color(0xFF1976D2) } // Azul para Origen
            state.destinationZoneId?.let { zoneColors[it] = Color(0xFF388E3C) } // Verde para Destino

            CityMap(
                zones = state.graph.zones,
                roads = state.graph.roads,
                highlightedRoads = state.highlightedRoads,
                routeZoneIds = state.pathResult?.zoneIds ?: emptyList(),
                selectedZoneIds = selectedIds,
                zoneColors = zoneColors,
                onZoneTap = { zoneId -> viewModel.onZoneTapped(zoneId) },
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Controles de reproducción paso a paso de Dijkstra
        StepControls(
            stepPlayer = viewModel.stepPlayer,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
