package com.example.logistica.core.domain

/**
 * Interfaz para algoritmos de cálculo de la ruta más corta entre dos zonas en el grafo.
 */
interface ShortestPathFinder {
    /**
     * Determina la ruta más corta entre la zona origen y destino, evitando carreteras bloqueadas.
     *
     * @param graph Grafo urbano donde se efectúa la búsqueda.
     * @param fromId Identificador de la zona origen.
     * @param toId Identificador de la zona destino.
     * @param blockedRoads Conjunto de carreteras bloqueadas.
     * @return Un [AlgorithmResult] con el [PathResult] resultante y la lista de pasos para visualización.
     */
    fun find(
        graph: CityGraph,
        fromId: Int,
        toId: Int,
        blockedRoads: Set<Pair<Int, Int>>
    ): AlgorithmResult<PathResult?>
}
