package com.example.logistica.feature.delivery.domain

interface DeliveryRepository {
    fun getDeliveries(): List<String>
}
