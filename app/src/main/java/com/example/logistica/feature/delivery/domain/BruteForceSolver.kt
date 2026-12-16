package com.example.logistica.feature.delivery.domain

import com.example.logistica.core.domain.AlgorithmResult
import com.example.logistica.core.domain.AlgorithmStep
import java.util.Locale

/**
 * Solucionador exacto por Fuerza Bruta (Brute Force) para el Problema del Viajante (TSP).
 * Soportado para un máximo de 8 paradas. Registra un [AlgorithmStep] únicamente cuando
 * encuentra una ruta mejor (menor distancia total).
 */
class BruteForceSolver : TspSolver {

    override fun solve(
        depotId: Int,
        stopIds: List<Int>,
        distances: DistanceMatrix
    ): AlgorithmResult<TspRoute> {
        require(stopIds.size <= 8) { "BruteForceSolver admite un máximo de 8 paradas (recibidas: ${stopIds.size})." }

        val steps = mutableListOf<AlgorithmStep>()
        if (stopIds.isEmpty()) {
            val route = TspRoute(listOf(depotId, depotId), 0.0)
            steps.add(AlgorithmStep("Sin paradas intermedias. Depósito ida y vuelta.", setOf(depotId), emptySet()))
            return AlgorithmResult(route, steps)
        }

        steps.add(
            AlgorithmStep(
                description = "Iniciando búsqueda exacta por fuerza bruta para ${stopIds.size} paradas desde el depósito ($depotId).",
                highlightedZoneIds = setOf(depotId) + stopIds.toSet(),
                highlightedRoads = emptySet()
            )
        )

        var bestStopsSequence: List<Int>? = null
        var minKm = Double.POSITIVE_INFINITY

        val permutations = permute(stopIds)

        for (perm in permutations) {
            val currentRouteStops = mutableListOf<Int>()
            currentRouteStops.add(depotId)
            currentRouteStops.addAll(perm)
            currentRouteStops.add(depotId)

            var routeKm = 0.0
            var isValid = true

            for (i in 0 until currentRouteStops.size - 1) {
                val from = currentRouteStops[i]
                val to = currentRouteStops[i + 1]
                val d = distances.getDistance(from, to)
                if (d == Double.POSITIVE_INFINITY) {
                    isValid = false
                    break
                }
                routeKm += d
            }

            if (isValid && routeKm < minKm) {
                minKm = routeKm
                bestStopsSequence = currentRouteStops.toList()

                // Expandir la secuencia para la representación de resaltados en el mapa
                val fullPath = mutableListOf<Int>()
                val fullRoads = mutableSetOf<Pair<Int, Int>>()
                fullPath.add(depotId)

                for (i in 0 until currentRouteStops.size - 1) {
                    val from = currentRouteStops[i]
                    val to = currentRouteStops[i + 1]
                    val segmentPath = distances.getPath(from, to) ?: listOf(from, to)
                    if (segmentPath.size > 1) {
                        fullPath.addAll(segmentPath.drop(1))
                    }
                    fullRoads.addAll(segmentPath.zipWithNext())
                }

                val minStr = String.format(Locale.US, "%.1f", minKm)
                steps.add(
                    AlgorithmStep(
                        description = "¡Nueva mejor ruta encontrada! Distancia total: $minStr km [Secuencia: ${bestStopsSequence.joinToString(" -> ")}].",
                        highlightedZoneIds = fullPath.toSet(),
                        highlightedRoads = fullRoads
                    )
                )
            }
        }

        val finalStops = bestStopsSequence ?: listOf(depotId, depotId)
        val finalKm = if (minKm == Double.POSITIVE_INFINITY) 0.0 else minKm

        return AlgorithmResult(
            result = TspRoute(orderedZoneIds = finalStops, totalKm = finalKm),
            steps = steps
        )
    }

    private fun <T> permute(list: List<T>): List<List<T>> {
        if (list.isEmpty()) return listOf(emptyList())
        val result = mutableListOf<List<T>>()
        val element = list[0]
        val restPermutations = permute(list.drop(1))
        for (p in restPermutations) {
            for (i in 0..p.size) {
                val newP = p.toMutableList()
                newP.add(i, element)
                result.add(newP)
            }
        }
        return result
    }
}
