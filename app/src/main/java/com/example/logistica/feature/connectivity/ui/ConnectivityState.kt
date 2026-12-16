package com.example.logistica.feature.connectivity.ui

import androidx.compose.ui.graphics.Color
import com.example.logistica.core.domain.CityGraph

data class ConnectivityState(
    val graph: CityGraph,
    val blockedRoads: Set<Pair<Int, Int>> = emptySet(),
    val isAnalyzed: Boolean = false,
    val totalGroups: Int = 0,
    val isolatedZones: List<String> = emptyList(),
    val zoneColors: Map<Int, Color> = emptyMap(),
    val highlightedRoads: Set<Pair<Int, Int>> = emptySet(),
    val highlightedZoneIds: Set<Int> = emptySet(),
    val selectedZoneId: Int? = null
)
