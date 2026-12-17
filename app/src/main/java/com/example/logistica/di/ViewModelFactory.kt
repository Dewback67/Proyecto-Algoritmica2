package com.example.logistica.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.logistica.feature.connectivity.ui.ConnectivityViewModel
import com.example.logistica.feature.delivery.ui.DeliveryViewModel
import com.example.logistica.feature.routing.ui.RoutingViewModel

class ViewModelFactory(
    private val appContainer: AppContainer
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(ConnectivityViewModel::class.java) -> {
                ConnectivityViewModel(
                    appContainer.zonesRepository,
                    appContainer.analyzeConnectivityUseCase
                ) as T
            }
            modelClass.isAssignableFrom(RoutingViewModel::class.java) -> {
                RoutingViewModel(
                    appContainer.zonesRepository,
                    appContainer.shortestPathFinder
                ) as T
            }
            modelClass.isAssignableFrom(DeliveryViewModel::class.java) -> {
                DeliveryViewModel(
                    appContainer.zonesRepository,
                    appContainer.shortestPathFinder,
                    appContainer.nearestNeighborSolver,
                    appContainer.dpTspSolver,
                    appContainer.bruteForceSolver
                ) as T
            }
            else -> throw IllegalArgumentException("Clase ViewModel desconocida: ${modelClass.name}")
        }
    }
}
