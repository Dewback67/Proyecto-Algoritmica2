package com.example.logistica.core.domain

/**
 * Representa una carretera o conexión bidireccional entre dos zonas.
 *
 * @property fromId Identificador de la zona de origen.
 * @property toId Identificador de la zona de destino.
 * @property distanceKm Distancia de la conexión en kilómetros.
 */
data class Road(
    val fromId: Int,
    val toId: Int,
    val distanceKm: Double
)
