package com.example.logistica.feature.routing.ui

import com.example.logistica.core.domain.CityGraph
import com.example.logistica.core.domain.PathResult

enum class SelectionMode {
    ORIGIN, DESTINATION
}

data class RoutingState(
    val graph: CityGraph,
    val originZoneId: Int? = null,
    val destinationZoneId: Int? = null,
    val selectionMode: SelectionMode = SelectionMode.ORIGIN,
    val isCalculated: Boolean = false,
    val pathResult: PathResult? = null,
    val totalKm: Double? = null,
    val errorMessage: String? = null,
    val highlightedRoads: Set<Pair<Int, Int>> = emptySet(),
    val highlightedZoneIds: Set<Int> = emptySet()
)
