package com.example.logistica.feature.delivery.domain

import com.example.logistica.core.domain.CityGraph
import com.example.logistica.core.domain.ShortestPathFinder

/**
 * Matriz de distancias que almacena la distancia más corta y el camino entre cada par de zonas
 * utilizando un [ShortestPathFinder].
 */
class DistanceMatrix(
    private val matrix: Map<Pair<Int, Int>, Double>,
    private val paths: Map<Pair<Int, Int>, List<Int>>
) {
    /**
     * Obtiene la distancia más corta entre dos zonas. Si es la misma zona, retorna 0.0.
     */
    fun getDistance(fromId: Int, toId: Int): Double {
        if (fromId == toId) return 0.0
        return matrix[fromId to toId] ?: Double.POSITIVE_INFINITY
    }

    /**
     * Obtiene la secuencia de IDs de zonas que componen el camino más corto entre dos zonas.
     */
    fun getPath(fromId: Int, toId: Int): List<Int>? {
        if (fromId == toId) return listOf(fromId)
        return paths[fromId to toId]
    }

    companion object {
        /**
         * Fábrica para construir la [DistanceMatrix] evaluando todas las parejas de una lista de zonas
         * mediante el algoritmo de caminos mínimos.
         */
        fun create(
            graph: CityGraph,
            zoneIds: List<Int>,
            shortestPathFinder: ShortestPathFinder,
            blockedRoads: Set<Pair<Int, Int>> = emptySet()
        ): DistanceMatrix {
            val matrix = mutableMapOf<Pair<Int, Int>, Double>()
            val paths = mutableMapOf<Pair<Int, Int>, List<Int>>()

            for (i in zoneIds) {
                for (j in zoneIds) {
                    if (i == j) {
                        matrix[i to j] = 0.0
                        paths[i to j] = listOf(i)
                    } else {
                        val result = shortestPathFinder.find(graph, i, j, blockedRoads)
                        if (result.result != null) {
                            matrix[i to j] = result.result.totalKm
                            paths[i to j] = result.result.zoneIds
                        } else {
                            matrix[i to j] = Double.POSITIVE_INFINITY
                        }
                    }
                }
            }
            return DistanceMatrix(matrix, paths)
        }
    }
}
