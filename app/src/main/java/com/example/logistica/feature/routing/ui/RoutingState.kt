package com.example.logistica.feature.routing.ui

data class RoutingState(
    val routes: List<String> = emptyList(),
    val activeRouteCount: Int = 0
)
