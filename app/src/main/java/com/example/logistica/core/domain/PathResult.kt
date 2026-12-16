package com.example.logistica.core.domain

/**
 * Representa el resultado de una búsqueda de camino entre zonas.
 *
 * @property zoneIds Secuencia ordenada de IDs de zonas que forman el camino encontrado.
 * @property totalKm Distancia total acumulada de la ruta en kilómetros.
 */
data class PathResult(
    val zoneIds: List<Int>,
    val totalKm: Double
)
