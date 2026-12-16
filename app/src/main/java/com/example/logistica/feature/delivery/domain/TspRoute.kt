package com.example.logistica.feature.delivery.domain

/**
 * Representa la ruta de reparto del Problema del Viajante (TSP) que comienza y termina en el depósito.
 *
 * @property orderedZoneIds Secuencia ordenada de IDs de zonas visitadas, comenzando y terminando en el depósito.
 * @property totalKm Distancia total acumulada de la ruta de reparto en kilómetros.
 */
data class TspRoute(
    val orderedZoneIds: List<Int>,
    val totalKm: Double
)
