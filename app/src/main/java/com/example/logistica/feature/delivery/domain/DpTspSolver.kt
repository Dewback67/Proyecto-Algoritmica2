package com.example.logistica.feature.delivery.domain

import com.example.logistica.core.domain.AlgorithmResult
import com.example.logistica.core.domain.AlgorithmStep
import java.util.Locale

/**
 * Solucionador exacto para el Problema del Viajante (TSP) utilizando Programación Dinámica (DP)
 * basado en el algoritmo de Held-Karp (Bitmask Dynamic Programming).
 *
 * Complejidad Temporal: O(N^2 * 2^N) donde N es el número total de paradas (depósito + clientes).
 * Soportado para un máximo de 12 paradas.
 */
class DpTspSolver : TspSolver {

    override fun solve(
        depotId: Int,
        stopIds: List<Int>,
        distances: DistanceMatrix
    ): AlgorithmResult<TspRoute> {
        require(stopIds.size <= 12) { "DpTspSolver admite un máximo de 12 paradas (recibidas: ${stopIds.size})." }

        val steps = mutableListOf<AlgorithmStep>()
        if (stopIds.isEmpty()) {
            val route = TspRoute(listOf(depotId, depotId), 0.0)
            steps.add(AlgorithmStep("Sin paradas intermedias. Depósito ida y vuelta.", setOf(depotId), emptySet()))
            return AlgorithmResult(route, steps)
        }

        val nodes = listOf(depotId) + stopIds
        val n = nodes.size // n = total de nodos (depósito en índice 0 + clientes)

        steps.add(
            AlgorithmStep(
                description = "Iniciando búsqueda exacta por Programación Dinámica (Held-Karp) para ${stopIds.size} paradas desde el depósito (ID: $depotId). Estados a evaluar: 2^$n × $n.",
                highlightedZoneIds = setOf(depotId) + stopIds.toSet(),
                highlightedRoads = emptySet()
            )
        )

        val numStates = 1 shl n
        val dp = Array(numStates) { DoubleArray(n) { Double.POSITIVE_INFINITY } }
        val parent = Array(numStates) { IntArray(n) { -1 } }

        // Caso base: Subconjunto {0} (solo depósito en bit 0), distancia 0
        dp[1][0] = 0.0

        // Transiciones de Programación Dinámica por tamaño de subconjunto
        for (subsetSize in 2..n) {
            val maskList = getMasksWithDepot(n, subsetSize)
            var transitionsCount = 0

            for (mask in maskList) {
                for (u in 1 until n) {
                    if ((mask and (1 shl u)) == 0) continue

                    val prevMask = mask xor (1 shl u)
                    for (v in 0 until n) {
                        if ((prevMask and (1 shl v)) == 0) continue
                        val prevDist = dp[prevMask][v]
                        if (prevDist == Double.POSITIVE_INFINITY) continue

                        val d = distances.getDistance(nodes[v], nodes[u])
                        if (d == Double.POSITIVE_INFINITY) continue

                        val candidate = prevDist + d
                        if (candidate < dp[mask][u]) {
                            dp[mask][u] = candidate
                            parent[mask][u] = v
                            transitionsCount++
                        }
                    }
                }
            }

            steps.add(
                AlgorithmStep(
                    description = "DP (Held-Karp): Subconjuntos de tamaño $subsetSize evaluados ($transitionsCount optimizaciones de estado registradas).",
                    highlightedZoneIds = nodes.toSet(),
                    highlightedRoads = emptySet()
                )
            )
        }

        // Retorno al depósito (cerrar el ciclo TSP)
        val fullMask = (1 shl n) - 1
        var minTotalDist = Double.POSITIVE_INFINITY
        var lastNode = -1

        for (u in 1 until n) {
            val dToDepot = distances.getDistance(nodes[u], nodes[0])
            if ((dp[fullMask][u] != Double.POSITIVE_INFINITY) && (dToDepot != Double.POSITIVE_INFINITY)) {
                val total = dp[fullMask][u] + dToDepot
                if (total < minTotalDist) {
                    minTotalDist = total
                    lastNode = u
                }
            }
        }

        if (lastNode == -1) {
            steps.add(
                AlgorithmStep(
                    description = "No se encontró una ruta válida de regreso al depósito.",
                    highlightedZoneIds = setOf(depotId),
                    highlightedRoads = emptySet()
                )
            )
            return AlgorithmResult(TspRoute(listOf(depotId, depotId), 0.0), steps)
        }

        // Reconstrucción de la ruta óptima a partir de las decisiones memorizadas
        val pathIndices = mutableListOf<Int>()
        var currMask = fullMask
        var currNode = lastNode

        while (currNode != -1) {
            pathIndices.add(currNode)
            val prev = parent[currMask][currNode]
            currMask = currMask xor (1 shl currNode)
            currNode = prev
        }

        pathIndices.reverse() // Queda: [0 (depósito), cliente1, cliente2, ..., lastNode]
        pathIndices.add(0)    // Regreso al depósito

        val orderedZoneIds = pathIndices.map { nodes[it] }

        // Construir la trayectoria completa de caminos y aristas para resaltado visual en mapa
        val fullPath = mutableListOf<Int>()
        val fullRoads = mutableSetOf<Pair<Int, Int>>()
        fullPath.add(depotId)

        for (i in 0 until (orderedZoneIds.size - 1)) {
            val from = orderedZoneIds[i]
            val to = orderedZoneIds[i + 1]
            val segmentPath = distances.getPath(from, to) ?: listOf(from, to)
            if (segmentPath.size > 1) {
                fullPath.addAll(segmentPath.drop(1))
            }
            fullRoads.addAll(segmentPath.zipWithNext())
        }

        val finalKmStr = String.format(Locale.US, "%.1f", minTotalDist)
        steps.add(
            AlgorithmStep(
                description = "¡Ruta óptima calculada por Programación Dinámica (DP)! Distancia total: $finalKmStr km [Secuencia: ${orderedZoneIds.joinToString(" -> ")}].",
                highlightedZoneIds = fullPath.toSet(),
                highlightedRoads = fullRoads
            )
        )

        val route = TspRoute(orderedZoneIds = orderedZoneIds, totalKm = minTotalDist)
        return AlgorithmResult(result = route, steps = steps)
    }

    /**
     * Genera todas las máscaras de bits con `size` bits encendidos entre 0 y `n-1`,
     * asegurando que el bit 0 (depósito) esté siempre encendido.
     */
    private fun getMasksWithDepot(n: Int, size: Int): List<Int> {
        val result = mutableListOf<Int>()
        fun generate(mask: Int, index: Int, currentSize: Int) {
            if (currentSize == size) {
                result.add(mask)
                return
            }
            if (index >= n) return
            // Incluir el bit 'index'
            generate(mask or (1 shl index), index + 1, currentSize + 1)
            // No incluir el bit 'index'
            generate(mask, index + 1, currentSize)
        }
        generate(1, 1, 1) // Iniciar con el bit 0 activo (máscara 1), desde el índice 1, tamaño inicial 1
        return result
    }
}
