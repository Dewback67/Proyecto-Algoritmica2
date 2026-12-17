package com.example.logistica.feature.delivery.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.logistica.core.domain.CityGraph
import com.example.logistica.core.domain.ShortestPathFinder
import com.example.logistica.core.domain.ZonesRepository
import com.example.logistica.core.ui.StepPlayer
import com.example.logistica.feature.delivery.domain.BruteForceSolver
import com.example.logistica.feature.delivery.domain.DistanceMatrix
import com.example.logistica.feature.delivery.domain.DpTspSolver
import com.example.logistica.feature.delivery.domain.NearestNeighborSolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DeliveryViewModel(
    zonesRepository: ZonesRepository,
    private val shortestPathFinder: ShortestPathFinder,
    private val nearestNeighborSolver: NearestNeighborSolver,
    private val dpTspSolver: DpTspSolver,
    private val bruteForceSolver: BruteForceSolver
) : ViewModel() {

    private val graph: CityGraph = zonesRepository.getGraph()

    val stepPlayer = StepPlayer(coroutineScope = viewModelScope)

    private val _uiState = MutableStateFlow(
        DeliveryState(graph = graph)
    )
    val uiState: StateFlow<DeliveryState> = _uiState.asStateFlow()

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

    fun toggleStopSelection(zoneId: Int) {
        if (zoneId == _uiState.value.depotId) return // El depósito no se marca como cliente

        val current = _uiState.value.selectedStopIds.toMutableSet()
        if (current.contains(zoneId)) {
            current.remove(zoneId)
        } else {
            if (current.size >= 8) {
                _uiState.update { it.copy(errorMessage = "Máximo 8 clientes permitidos.") }
                return
            }
            current.add(zoneId)
        }
        _uiState.update { it.copy(selectedStopIds = current, errorMessage = null) }
    }

    fun setMethod(method: TspMethod) {
        _uiState.update { it.copy(method = method) }
    }

    fun calculateDeliveryRoute() {
        val state = _uiState.value
        val stopIds = state.selectedStopIds.toList()

        // Validar mínimos y máximos (entre 2 y 8 clientes)
        if (stopIds.size < 2) {
            _uiState.update { it.copy(errorMessage = "Debe seleccionar entre 2 y 8 clientes para el reparto.") }
            return
        }
        if (stopIds.size > 8) {
            _uiState.update { it.copy(errorMessage = "El número máximo de clientes es 8.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                // Calcular DistanceMatrix en Dispatchers.Default
                val distanceMatrix = withContext(Dispatchers.Default) {
                    DistanceMatrix.create(graph, listOf(state.depotId) + stopIds, shortestPathFinder)
                }

                val solver = when (state.method) {
                    TspMethod.NEAREST_NEIGHBOR -> nearestNeighborSolver
                    TspMethod.DYNAMIC_PROGRAMMING -> dpTspSolver
                    TspMethod.BRUTE_FORCE -> bruteForceSolver
                }

                val analysis = solver.solve(state.depotId, stopIds, distanceMatrix)
                stepPlayer.setSteps(analysis.steps)
                stepPlayer.reset()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        tspRoute = analysis.result,
                        highlightedRoads = analysis.steps.lastOrNull()?.highlightedRoads ?: emptySet(),
                        highlightedZoneIds = analysis.result.orderedZoneIds.toSet()
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error al calcular ruta de reparto: ${e.localizedMessage}"
                    )
                }
            }
        }
    }
}
