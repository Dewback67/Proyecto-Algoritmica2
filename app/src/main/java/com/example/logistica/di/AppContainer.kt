package com.example.logistica.di

import com.example.logistica.core.data.ZonesRepositoryImpl
import com.example.logistica.core.domain.ShortestPathFinder
import com.example.logistica.core.domain.ZonesRepository
import com.example.logistica.feature.connectivity.data.ConnectivityRepositoryImpl
import com.example.logistica.feature.connectivity.domain.AnalyzeConnectivityUseCase
import com.example.logistica.feature.connectivity.domain.ConnectivityRepository
import com.example.logistica.feature.connectivity.domain.GetConnectivityStatusUseCase
import com.example.logistica.feature.delivery.data.DeliveryRepositoryImpl
import com.example.logistica.feature.delivery.domain.BruteForceSolver
import com.example.logistica.feature.delivery.domain.DeliveryRepository
import com.example.logistica.feature.delivery.domain.DpTspSolver
import com.example.logistica.feature.delivery.domain.GetDeliveriesUseCase
import com.example.logistica.feature.delivery.domain.NearestNeighborSolver
import com.example.logistica.feature.routing.data.RoutingRepositoryImpl
import com.example.logistica.feature.routing.domain.DijkstraShortestPathFinder
import com.example.logistica.feature.routing.domain.RoutingRepository
import com.example.logistica.feature.routing.domain.GetRoutesUseCase

interface AppContainer {
    val zonesRepository: ZonesRepository
    val connectivityRepository: ConnectivityRepository
    val routingRepository: RoutingRepository
    val deliveryRepository: DeliveryRepository

    val getConnectivityStatusUseCase: GetConnectivityStatusUseCase
    val analyzeConnectivityUseCase: AnalyzeConnectivityUseCase
    val getRoutesUseCase: GetRoutesUseCase
    val getDeliveriesUseCase: GetDeliveriesUseCase
    val shortestPathFinder: ShortestPathFinder
    val nearestNeighborSolver: NearestNeighborSolver
    val dpTspSolver: DpTspSolver
    val bruteForceSolver: BruteForceSolver
}

class DefaultAppContainer : AppContainer {
    override val zonesRepository: ZonesRepository by lazy {
        ZonesRepositoryImpl()
    }
    override val connectivityRepository: ConnectivityRepository by lazy {
        ConnectivityRepositoryImpl()
    }
    override val routingRepository: RoutingRepository by lazy {
        RoutingRepositoryImpl()
    }
    override val deliveryRepository: DeliveryRepository by lazy {
        DeliveryRepositoryImpl()
    }

    override val getConnectivityStatusUseCase: GetConnectivityStatusUseCase by lazy {
        GetConnectivityStatusUseCase(connectivityRepository)
    }
    override val analyzeConnectivityUseCase: AnalyzeConnectivityUseCase by lazy {
        AnalyzeConnectivityUseCase()
    }
    override val getRoutesUseCase: GetRoutesUseCase by lazy {
        GetRoutesUseCase(routingRepository)
    }
    override val getDeliveriesUseCase: GetDeliveriesUseCase by lazy {
        GetDeliveriesUseCase(deliveryRepository)
    }
    override val shortestPathFinder: ShortestPathFinder by lazy {
        DijkstraShortestPathFinder()
    }
    override val nearestNeighborSolver: NearestNeighborSolver by lazy {
        NearestNeighborSolver()
    }
    override val dpTspSolver: DpTspSolver by lazy {
        DpTspSolver()
    }
    override val bruteForceSolver: BruteForceSolver by lazy {
        BruteForceSolver()
    }
}
