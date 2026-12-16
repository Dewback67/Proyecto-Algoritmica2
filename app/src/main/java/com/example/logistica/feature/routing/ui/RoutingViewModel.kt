package com.example.logistica.feature.routing.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.logistica.core.domain.CityGraph
import com.example.logistica.core.domain.PathResult
import com.example.logistica.core.domain.ShortestPathFinder
import com.example.logistica.core.domain.ZonesRepository
import com.example.logistica.core.ui.StepPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RoutingViewModel(
    zonesRepository: ZonesRepository,
    private val shortestPathFinder: ShortestPathFinder
) : ViewModel() {

    private val graph: CityGraph = zonesRepository.getGraph()

    val stepPlayer = StepPlayer(coroutineScope = viewModelScope)

    private val _uiState = MutableStateFlow(
        RoutingState(graph = graph)
    )
    val uiState: StateFlow<RoutingState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            stepPlayer.currentStep.collect { step ->
                if (step != null) {
                    _uiState.update {
                        it.copy(
                            highlightedRoads = step.highlightedRoads,
                            highlightedZoneIds = step.highlightedZoneIds
                        )
                    }
                }
            }
        }
    }

    fun setOrigin(zoneId: Int?) {
        _uiState.update { it.copy(originZoneId = zoneId, errorMessage = null) }
    }

    fun setDestination(zoneId: Int?) {
        _uiState.update { it.copy(destinationZoneId = zoneId, errorMessage = null) }
    }

    fun setSelectionMode(mode: SelectionMode) {
        _uiState.update { it.copy(selectionMode = mode) }
    }

    fun onZoneTapped(zoneId: Int) {
        val mode = _uiState.value.selectionMode
        if (mode == SelectionMode.ORIGIN) {
            setOrigin(zoneId)
            setSelectionMode(SelectionMode.DESTINATION)
        } else {
            setDestination(zoneId)
        }
    }

    fun calculateRoute() {
        val state = _uiState.value
        val origin = state.originZoneId
        val destination = state.destinationZoneId

        // Manejar caso: sin selección
        if (origin == null || destination == null) {
            _uiState.update {
                it.copy(
                    isCalculated = false,
                    pathResult = null,
                    totalKm = null,
                    errorMessage = "Por favor seleccione el origen y el destino."
                )
            }
            return
        }

        // Manejar caso: mismo origen y destino
        if (origin == destination) {
            val singlePath = PathResult(listOf(origin), 0.0)
            _uiState.update {
                it.copy(
                    isCalculated = true,
                    pathResult = singlePath,
                    totalKm = 0.0,
                    errorMessage = "El origen y el destino son la misma zona."
                )
            }
            stepPlayer.setSteps(emptyList())
            return
        }

        // Ejecutar algoritmo ShortestPathFinder (Dijkstra)
        val analysis = shortestPathFinder.find(graph, origin, destination, emptySet())
        stepPlayer.setSteps(analysis.steps)
        stepPlayer.reset()

        val pathResult = analysis.result
        // Manejar caso: sin ruta posible (result es null)
        if (pathResult == null) {
            _uiState.update {
                it.copy(
                    isCalculated = true,
                    pathResult = null,
                    totalKm = null,
                    errorMessage = "No existe ruta posible entre las zonas seleccionadas."
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    isCalculated = true,
                    pathResult = pathResult,
                    totalKm = pathResult.totalKm,
                    errorMessage = null,
                    highlightedRoads = analysis.steps.lastOrNull()?.highlightedRoads ?: emptySet(),
                    highlightedZoneIds = pathResult.zoneIds.toSet()
                )
            }
        }
    }
}
