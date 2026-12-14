package com.example.logistica.feature.delivery.domain

class GetDeliveriesUseCase(
    private val repository: DeliveryRepository
) {
    operator fun invoke(): List<String> = repository.getDeliveries()
}
