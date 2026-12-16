package com.example.logistica.feature.routing.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.logistica.core.data.ZonesRepositoryImpl
import com.example.logistica.core.ui.CityMap

@Composable
fun RoutingScreen(
    viewModel: RoutingViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    val zonesRepository = remember { ZonesRepositoryImpl() }
    val graph = remember { zonesRepository.getGraph() }

    var selectedZoneId by remember { mutableStateOf<Int?>(1) }

    val demoRoute = remember { listOf(1, 3, 4, 10, 11, 12, 14, 15) }
    val highlightedRoads = remember { setOf(1 to 3, 3 to 4, 4 to 10, 10 to 11, 11 to 12, 12 to 14, 14 to 15) }
    val zoneColors = remember {
        mapOf(
            1 to Color(0xFFD32F2F),
            15 to Color(0xFF388E3C)
        )
    }

    val selectedZoneName = graph.zones.find { it.id == selectedZoneId }?.name ?: "Ninguna"

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            CityMap(
                zones = graph.zones,
                roads = graph.roads,
                highlightedRoads = highlightedRoads,
                routeZoneIds = demoRoute,
                selectedZoneIds = selectedZoneId?.let { setOf(it) } ?: emptySet(),
                zoneColors = zoneColors,
                onZoneTap = { zoneId ->
                    selectedZoneId = zoneId
                },
                modifier = Modifier.fillMaxSize()
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .align(Alignment.TopCenter),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Mapa de Rutas - La Paz",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Zona seleccionada: $selectedZoneName (ID: ${selectedZoneId ?: "N/A"})",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Rutas activas en sistema: ${state.activeRouteCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}
