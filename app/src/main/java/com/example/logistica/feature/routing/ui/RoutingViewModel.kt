package com.example.logistica.feature.routing.ui

import androidx.lifecycle.ViewModel
import com.example.logistica.feature.routing.domain.GetRoutesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RoutingViewModel(
    private val getRoutesUseCase: GetRoutesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoutingState())
    val uiState: StateFlow<RoutingState> = _uiState.asStateFlow()

    init {
        loadRoutes()
    }

    fun loadRoutes() {
        val routeList = getRoutesUseCase()
        _uiState.update {
            it.copy(
                routes = routeList,
                activeRouteCount = routeList.size
            )
        }
    }
}
