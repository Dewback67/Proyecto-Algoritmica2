package com.example.logistica.core.domain

/**
 * Representa una zona geográfica o punto de interés en la ciudad.
 *
 * @property id Identificador único de la zona.
 * @property name Nombre descriptivo de la zona.
 * @property lat Latitud de la ubicación.
 * @property lon Longitud de la ubicación.
 * @property isWarehouse Indica si la zona funciona como almacén principal.
 */
data class Zone(
    val id: Int,
    val name: String,
    val lat: Double,
    val lon: Double,
    val isWarehouse: Boolean = false
)
