package com.example.logistica.feature.connectivity.domain

interface ConnectivityRepository {
    fun getStatus(): String
}
