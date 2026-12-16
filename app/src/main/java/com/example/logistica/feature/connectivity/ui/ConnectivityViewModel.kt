package com.example.logistica.feature.connectivity.ui

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.logistica.core.domain.CityGraph
import com.example.logistica.core.domain.ZonesRepository
import com.example.logistica.core.ui.StepPlayer
import com.example.logistica.feature.connectivity.domain.AnalyzeConnectivityUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ConnectivityViewModel(
    zonesRepository: ZonesRepository,
    private val analyzeConnectivityUseCase: AnalyzeConnectivityUseCase
) : ViewModel() {

    private val graph: CityGraph = zonesRepository.getGraph()

    val stepPlayer = StepPlayer(coroutineScope = viewModelScope)

    private val _uiState = MutableStateFlow(
        ConnectivityState(
            graph = graph
        )
    )
    val uiState: StateFlow<ConnectivityState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            stepPlayer.currentStep.collect { step ->
                if (step != null) {
                    val zoneColors = assignColorsToGroups(step.zoneGroups, graph)
                    _uiState.update {
                        it.copy(
                            highlightedRoads = step.highlightedRoads,
                            highlightedZoneIds = step.highlightedZoneIds,
                            zoneColors = zoneColors
                        )
                    }
                }
            }
        }
        analyzeConnectivity()
    }

    fun toggleRoadBlock(fromId: Int, toId: Int) {
        val currentBlocked = _uiState.value.blockedRoads.toMutableSet()
        val roadPair = fromId to toId
        val revPair = toId to fromId
        if (currentBlocked.contains(roadPair) || currentBlocked.contains(revPair)) {
            currentBlocked.remove(roadPair)
            currentBlocked.remove(revPair)
        } else {
            currentBlocked.add(roadPair)
        }
        _uiState.update { it.copy(blockedRoads = currentBlocked) }
        analyzeConnectivity()
    }

    fun analyzeConnectivity() {
        val blocked = _uiState.value.blockedRoads
        val analysis = analyzeConnectivityUseCase(graph, blocked)
        stepPlayer.setSteps(analysis.steps)
        stepPlayer.reset()

        val result = analysis.result
        val isolated = result.components.filter { it.size == 1 }.flatten()
        val isolatedNames = isolated.mapNotNull { id -> graph.getZone(id)?.name }

        _uiState.update {
            it.copy(
                isAnalyzed = true,
                totalGroups = result.totalComponents,
                isolatedZones = isolatedNames
            )
        }
    }

    fun selectZone(zoneId: Int) {
        _uiState.update { it.copy(selectedZoneId = zoneId) }
    }

    private fun assignColorsToGroups(zoneGroups: Map<Int, Int>, graph: CityGraph): Map<Int, Color> {
        if (zoneGroups.isEmpty()) return emptyMap()
        val distinctRoots = zoneGroups.values.distinct()
        val rootColorMap = mutableMapOf<Int, Color>()
        distinctRoots.forEachIndexed { index, rootId ->
            rootColorMap[rootId] = COLOR_PALETTE[index % COLOR_PALETTE.size]
        }
        return zoneGroups.mapValues { (_, rootId) ->
            rootColorMap[rootId] ?: Color.Gray
        }
    }

    companion object {
        private val COLOR_PALETTE = listOf(
            Color(0xFFE53935), // Red
            Color(0xFF1E88E5), // Blue
            Color(0xFF43A047), // Green
            Color(0xFFFB8C00), // Orange
            Color(0xFF8E24AA), // Purple
            Color(0xFF00ACC1), // Cyan
            Color(0xFFD81B60), // Pink
            Color(0xFF7CB342), // Light Green
            Color(0xFFF4511E), // Deep Orange
            Color(0xFF3949AB), // Indigo
            Color(0xFF00897B), // Teal
            Color(0xFF6D4C41)  // Brown
        )
    }
}
