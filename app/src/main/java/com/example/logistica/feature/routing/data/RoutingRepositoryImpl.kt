package com.example.logistica.feature.routing.data

import com.example.logistica.feature.routing.domain.RoutingRepository

class RoutingRepositoryImpl : RoutingRepository {
    override fun getRoutes(): List<String> {
        return listOf(
            "Ruta A: Centro Logístico Norte -> Zona Industrial",
            "Ruta B: Almacén Sur -> Punto de Entrega Este",
            "Ruta C: Hub Central -> Ruta Exprés Oeste"
        )
    }
}
