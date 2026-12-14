package com.example.logistica.feature.connectivity.domain

class GetConnectivityStatusUseCase(
    private val repository: ConnectivityRepository
) {
    operator fun invoke(): String = repository.getStatus()
}
