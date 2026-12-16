package com.example.logistica.core.domain

/**
 * Repositorio encargado de proveer la estructura del grafo urbano.
 */
interface ZonesRepository {
    /**
     * Obtiene el grafo urbano con sus zonas y conexiones.
     *
     * @return Instancia de [CityGraph].
     */
    fun getGraph(): CityGraph
}
