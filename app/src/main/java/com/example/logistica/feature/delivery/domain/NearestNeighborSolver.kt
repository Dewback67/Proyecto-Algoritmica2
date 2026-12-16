package com.example.logistica.feature.delivery.domain

import com.example.logistica.core.domain.AlgorithmResult
import com.example.logistica.core.domain.AlgorithmStep
import java.util.Locale

/**
 * Solucionador heurístico basado en el algoritmo del Vecino Más Cercano (Nearest Neighbor)
 * para el Problema del Viajante (TSP). Selecciona en cada paso la parada no visitada más cercana.
 */
class NearestNeighborSolver : TspSolver {

    override fun solve(
        depotId: Int,
        stopIds: List<Int>,
        distances: DistanceMatrix
    ): AlgorithmResult<TspRoute> {
        val steps = mutableListOf<AlgorithmStep>()
        val unvisited = stopIds.toMutableSet()
        val visitedOrder = mutableListOf<Int>()

        var current = depotId
        visitedOrder.add(current)

        steps.add(
            AlgorithmStep(
                description = "Iniciando ruta heurística (Vecino Más Cercano) desde el depósito (ID: $depotId).",
                highlightedZoneIds = setOf(depotId),
                highlightedRoads = emptySet()
            )
        )

        var totalKm = 0.0

        while (unvisited.isNotEmpty()) {
            var nearest: Int? = null
            var minDist = Double.POSITIVE_INFINITY

            for (stop in unvisited) {
                val dist = distances.getDistance(current, stop)
                if (dist < minDist) {
                    minDist = dist
                    nearest = stop
                }
            }

            if (nearest == null) break

            val segmentKm = minDist
            totalKm += segmentKm
            unvisited.remove(nearest)
            val prev = current
            current = nearest
            visitedOrder.add(current)

            // Obtener camino detallado entre prev y current en el grafo para iluminación en mapa
            val segmentPath = distances.getPath(prev, current) ?: listOf(prev, current)
            val segmentRoads = segmentPath.zipWithNext().toSet()
            val distStr = String.format(Locale.US, "%.1f", segmentKm)
            val totalStr = String.format(Locale.US, "%.1f", totalKm)

            steps.add(
                AlgorithmStep(
                    description = "Moviéndose de Zona $prev a Zona $current (Distancia: $distStr km). Distancia acumulada: $totalStr km.",
                    highlightedZoneIds = segmentPath.toSet(),
                    highlightedRoads = segmentRoads
                )
            )
        }

        // Regreso al depósito
        val returnDist = distances.getDistance(current, depotId)
        totalKm += returnDist
        visitedOrder.add(depotId)

        val returnPath = distances.getPath(current, depotId) ?: listOf(current, depotId)
        val returnRoads = returnPath.zipWithNext().toSet()
        val returnStr = String.format(Locale.US, "%.1f", returnDist)
        val finalStr = String.format(Locale.US, "%.1f", totalKm)

        steps.add(
            AlgorithmStep(
                description = "Regresando de Zona $current al depósito ($depotId) (Distancia: $returnStr km). Ruta finalizada con total de $finalStr km.",
                highlightedZoneIds = returnPath.toSet(),
                highlightedRoads = returnRoads
            )
        )

        val route = TspRoute(orderedZoneIds = visitedOrder, totalKm = totalKm)
        return AlgorithmResult(result = route, steps = steps)
    }
}
