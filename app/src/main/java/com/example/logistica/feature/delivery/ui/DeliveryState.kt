package com.example.logistica.feature.delivery.ui

data class DeliveryState(
    val deliveries: List<String> = emptyList(),
    val totalDeliveries: Int = 0
)
