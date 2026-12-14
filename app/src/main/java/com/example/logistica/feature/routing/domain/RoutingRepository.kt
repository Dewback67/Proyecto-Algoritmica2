package com.example.logistica.feature.routing.domain

interface RoutingRepository {
    fun getRoutes(): List<String>
}
