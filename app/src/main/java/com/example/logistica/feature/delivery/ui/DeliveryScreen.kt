package com.example.logistica.feature.delivery.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.logistica.core.ui.CityMap
import com.example.logistica.core.ui.StepControls

@Composable
fun DeliveryScreen(
    viewModel: DeliveryViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val zoneMap = state.graph.zones.associateBy { it.id }
    val customerZones = state.graph.zones.filter { !it.isWarehouse }
    val route = state.tspRoute

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // Tarjeta de Control y Configuración de Reparto (TSP) (zIndex 1f para superponer sobre MapView)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(1f)
                .padding(bottom = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Optimización de Reparto (TSP)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Selector de Método TSP
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Método:", style = MaterialTheme.typography.bodySmall)
                    FilterChip(
                        selected = state.method == TspMethod.DYNAMIC_PROGRAMMING,
                        onClick = { viewModel.setMethod(TspMethod.DYNAMIC_PROGRAMMING) },
                        label = { Text("Prog. Dinámica (DP)") }
                    )
                    FilterChip(
                        selected = state.method == TspMethod.NEAREST_NEIGHBOR,
                        onClick = { viewModel.setMethod(TspMethod.NEAREST_NEIGHBOR) },
                        label = { Text("Vecino Más Cercano") }
                    )
                    FilterChip(
                        selected = state.method == TspMethod.BRUTE_FORCE,
                        onClick = { viewModel.setMethod(TspMethod.BRUTE_FORCE) },
                        label = { Text("Fuerza Bruta") }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Clientes seleccionados: ${state.selectedStopIds.size} / 8 (Mín 2)",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (state.errorMessage != null) {
                            Text(
                                text = state.errorMessage ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else if (route != null) {
                            val totalKmStr = "%.1f".format(route.totalKm)
                            Text(
                                text = "Distancia total: $totalKmStr km",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.calculateDeliveryRoute() },
                        enabled = !state.isLoading
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.height(20.dp).width(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Calcular ruta de reparto")
                        }
                    }
                }

                // Mostrar ruta numerada si está calculada
                if (route != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    val orderedNames = route.orderedZoneIds.map { id -> zoneMap[id]?.name ?: "Zona $id" }
                    Text(
                        text = "Ruta: ${orderedNames.joinToString(" → ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Mapa de la ciudad (clipToBounds restringe el MapView al contenedor)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clipToBounds()
        ) {
            val selectedIds = setOf(state.depotId) + state.selectedStopIds + state.highlightedZoneIds
            val zoneColors = mutableMapOf<Int, Color>()
            zoneColors[state.depotId] = Color(0xFFD50000) // Rojo para Almacén / Depósito
            state.selectedStopIds.forEach { id ->
                zoneColors[id] = Color(0xFF00C853) // Verde para Clientes seleccionados
            }

            CityMap(
                zones = state.graph.zones,
                roads = state.graph.roads,
                highlightedRoads = state.highlightedRoads,
                routeZoneIds = route?.orderedZoneIds ?: emptyList(),
                selectedZoneIds = selectedIds,
                zoneColors = zoneColors,
                onZoneTap = { zoneId -> viewModel.toggleStopSelection(zoneId) },
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Controles de paso a paso
        StepControls(
            stepPlayer = viewModel.stepPlayer,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Lista inferior de checkboxes para marcar clientes (2 a 8)
        Text(
            text = "Seleccione clientes (2 a 8):",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(customerZones) { zone ->
                val isSelected = zone.id in state.selectedStopIds
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected)
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else
                            MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = zone.name,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Lat: ${zone.lat}, Lon: ${zone.lon}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = {
                                viewModel.toggleStopSelection(zone.id)
                            }
                        )
                    }
                }
            }
        }
    }
}
