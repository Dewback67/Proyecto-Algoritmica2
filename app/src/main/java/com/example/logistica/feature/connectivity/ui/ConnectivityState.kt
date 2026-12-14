package com.example.logistica.feature.connectivity.ui

data class ConnectivityState(
    val statusText: String = "",
    val isConnected: Boolean = true,
    val lastSyncTime: String = "Hace 2 min"
)
