package com.example.logistica.feature.connectivity.data

import com.example.logistica.feature.connectivity.domain.ConnectivityRepository

class ConnectivityRepositoryImpl : ConnectivityRepository {
    override fun getStatus(): String {
        return "Conexión estable - Servidor central activo"
    }
}
