package com.example.logistica.feature.delivery.data

import com.example.logistica.feature.delivery.domain.DeliveryRepository

class DeliveryRepositoryImpl : DeliveryRepository {
    override fun getDeliveries(): List<String> {
        return listOf(
            "Envío #LOG-8801 - En Camino",
            "Envío #LOG-8802 - Pendiente de Carga",
            "Envío #LOG-8803 - Entregado con Éxito"
        )
    }
}
