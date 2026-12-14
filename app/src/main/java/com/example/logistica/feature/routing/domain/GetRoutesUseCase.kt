package com.example.logistica.feature.routing.domain

class GetRoutesUseCase(
    private val repository: RoutingRepository
) {
    operator fun invoke(): List<String> = repository.getRoutes()
}
