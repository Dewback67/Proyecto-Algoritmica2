package com.example.logistica.core.ui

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.logistica.core.data.ZonesRepositoryImpl

/**
 * Pantalla de prueba para verificar que el mapa interactivo CityMap se muestra y funciona correctamente.
 */
@Composable
fun MapDemoScreen(
    modifier: Modifier = Modifier
) {
    val repository = remember { ZonesRepositoryImpl() }
    val graph = remember { repository.getGraph() }

    var selectedZoneId by remember { mutableStateOf<Int?>(1) }

    val sampleRoute = remember { listOf(1, 3, 4, 10, 11, 12) }
    val sampleHighlightedRoads = remember { setOf(1 to 3, 3 to 4, 4 to 10, 10 to 11, 11 to 12) }
    val sampleZoneColors = remember {
        mapOf(
            1 to Color(0xFFD32F2F),
            12 to Color(0xFF388E3C)
        )
    }

    val selectedZoneName = graph.zones.find { it.id == selectedZoneId }?.name ?: "Ninguna"

    Box(modifier = modifier.fillMaxSize()) {
        CityMap(
            zones = graph.zones,
            roads = graph.roads,
            highlightedRoads = sampleHighlightedRoads,
            routeZoneIds = sampleRoute,
            selectedZoneIds = selectedZoneId?.let { setOf(it) } ?: emptySet(),
            zoneColors = sampleZoneColors,
            onZoneTap = { zoneId ->
                selectedZoneId = zoneId
            },
            modifier = Modifier.fillMaxSize()
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Mapa Interactivo de La Paz (OpenStreetMap)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Zona seleccionada: $selectedZoneName (ID: ${selectedZoneId ?: "N/A"})",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Ruta de prueba: Almacén -> Sopocachi -> San Jorge -> Obrajes -> Calacoto -> Cota Cota",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
