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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.logistica.core.data.ZonesRepositoryImpl
import com.example.logistica.core.domain.AlgorithmStep

/**
 * Pantalla de prueba para verificar que el mapa interactivo CityMap y StepControls se muestran y funcionan.
 */
@Composable
fun MapDemoScreen(
    modifier: Modifier = Modifier
) {
    val repository = remember { ZonesRepositoryImpl() }
    val graph = remember { repository.getGraph() }
    val scope = rememberCoroutineScope()

    val sampleSteps = remember {
        listOf(
            AlgorithmStep("Paso 1: Inicio en Almacén Central", setOf(1), emptySet()),
            AlgorithmStep("Paso 2: Conectando con Sopocachi", setOf(1, 3), setOf(1 to 3)),
            AlgorithmStep("Paso 3: Avanzando hacia San Jorge", setOf(1, 3, 4), setOf(1 to 3, 3 to 4)),
            AlgorithmStep("Paso 4: Llegando a Obrajes", setOf(1, 3, 4, 10), setOf(1 to 3, 3 to 4, 4 to 10)),
            AlgorithmStep("Paso 5: Conexión con Calacoto", setOf(1, 3, 4, 10, 11), setOf(1 to 3, 3 to 4, 4 to 10, 10 to 11)),
            AlgorithmStep("Paso 6: Destino en Cota Cota alcanzado", setOf(1, 3, 4, 10, 11, 12), setOf(1 to 3, 3 to 4, 4 to 10, 10 to 11, 11 to 12))
        )
    }

    val stepPlayer = remember { StepPlayer(initialSteps = sampleSteps, coroutineScope = scope) }
    val currentStep by stepPlayer.currentStep.collectAsState()

    var selectedZoneId by remember { mutableStateOf<Int?>(1) }

    val highlightedRoads = currentStep?.highlightedRoads ?: emptySet()
    val highlightedZones = currentStep?.highlightedZoneIds ?: emptySet()
    val sampleRoute = highlightedZones.toList()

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
            highlightedRoads = highlightedRoads,
            routeZoneIds = sampleRoute,
            selectedZoneIds = (highlightedZones + (selectedZoneId?.let { setOf(it) } ?: emptySet())),
            zoneColors = sampleZoneColors,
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
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Simulador de Animación de Algoritmo",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Zona seleccionada manualmente: $selectedZoneName",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        StepControls(
            stepPlayer = stepPlayer,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        )
    }
}
