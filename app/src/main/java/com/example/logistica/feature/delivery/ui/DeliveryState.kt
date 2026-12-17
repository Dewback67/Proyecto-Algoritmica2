package com.example.logistica.feature.delivery.ui

import com.example.logistica.core.domain.CityGraph
import com.example.logistica.feature.delivery.domain.TspRoute

enum class TspMethod {
    NEAREST_NEIGHBOR, DYNAMIC_PROGRAMMING, BRUTE_FORCE
}

data class DeliveryState(
    val graph: CityGraph,
    val depotId: Int = 1,
    val selectedStopIds: Set<Int> = setOf(3, 11, 15),
    val method: TspMethod = TspMethod.DYNAMIC_PROGRAMMING,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val tspRoute: TspRoute? = null,
    val highlightedRoads: Set<Pair<Int, Int>> = emptySet(),
    val highlightedZoneIds: Set<Int> = emptySet()
)
