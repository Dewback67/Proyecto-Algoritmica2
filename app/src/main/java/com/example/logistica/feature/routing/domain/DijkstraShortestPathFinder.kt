package com.example.logistica.feature.routing.domain

import com.example.logistica.core.domain.AlgorithmResult
import com.example.logistica.core.domain.AlgorithmStep
import com.example.logistica.core.domain.CityGraph
import com.example.logistica.core.domain.PathResult
import com.example.logistica.core.domain.ShortestPathFinder
import java.util.Locale
import java.util.PriorityQueue

/**
 * Implementación del algoritmo de Dijkstra para encontrar la ruta más corta entre zonas en el grafo urbano.
 * Utiliza una cola de prioridad ([PriorityQueue]), arreglos/mapas de distancias y predecesores,
 * e ignora las carreteras bloqueadas especificadas.
 */
class DijkstraShortestPathFinder : ShortestPathFinder {

    /**
     * Estructura auxiliar interna para representar un nodo con su distancia acumulada
     * en la cola de prioridad de Dijkstra.
     */
    private data class NodeDistance(
        val zoneId: Int,
        val distance: Double
    ) : Comparable<NodeDistance> {
        override fun compareTo(other: NodeDistance): Int {
            return this.distance.compareTo(other.distance)
        }
    }

    override fun find(
        graph: CityGraph,
        fromId: Int,
        toId: Int,
        blockedRoads: Set<Pair<Int, Int>>
    ): AlgorithmResult<PathResult?> {
        val steps = mutableListOf<AlgorithmStep>()
        val zones = graph.zones
        val zoneMap = zones.associateBy { it.id }

        val fromName = zoneMap[fromId]?.name ?: "Zona $fromId"
        val toName = zoneMap[toId]?.name ?: "Zona $toId"

        // Caso base: El origen y el destino son idénticos
        if (fromId == toId) {
            steps.add(
                AlgorithmStep(
                    description = "El origen y el destino son idénticos ($fromName, ID: $fromId). Distancia total: 0.0 km.",
                    highlightedZoneIds = setOf(fromId),
                    highlightedRoads = emptySet()
                )
            )
            val pathResult = PathResult(zoneIds = listOf(fromId), totalKm = 0.0)
            return AlgorithmResult(result = pathResult, steps = steps)
        }

        // Estructuras de datos para Dijkstra
        val distances = mutableMapOf<Int, Double>()
        val predecessors = mutableMapOf<Int, Int>()
        val visited = mutableSetOf<Int>()
        val pq = PriorityQueue<NodeDistance>()

        // Inicializar todas las distancias en infinito positivo
        for (zone in zones) {
            distances[zone.id] = Double.POSITIVE_INFINITY
        }
        distances[fromId] = 0.0
        pq.add(NodeDistance(fromId, 0.0))

        // Paso inicial del algoritmo
        steps.add(
            AlgorithmStep(
                description = "Inicio de Dijkstra desde '$fromName' (ID: $fromId) hacia '$toName' (ID: $toId).",
                highlightedZoneIds = setOf(fromId),
                highlightedRoads = emptySet()
            )
        )

        var destinationReached = false

        while (pq.isNotEmpty()) {
            val current = pq.poll() ?: break
            val u = current.zoneId

            if (u in visited) continue
            visited.add(u)

            val uName = zoneMap[u]?.name ?: "Zona $u"
            val currentDistStr = String.format(Locale.US, "%.1f", current.distance)

            // Generar AlgorithmStep por cada nodo extraído de la cola de prioridad
            steps.add(
                AlgorithmStep(
                    description = "Extrayendo nodo $uName (ID: $u) con distancia mínima acumulada $currentDistStr km.",
                    highlightedZoneIds = setOf(u),
                    highlightedRoads = emptySet()
                )
            )

            // Si alcanzamos el destino, detenemos la búsqueda (Dijkstra garantiza optimalidad)
            if (u == toId) {
                destinationReached = true
                break
            }

            // Obtener vecinos a través de las aristas adyacentes, ignorando las bloqueadas
            val adjacentRoads = graph.getAdjacentRoads(u, blockedRoads)
            for (road in adjacentRoads) {
                val v = if (road.fromId == u) road.toId else road.fromId
                if (v in visited) continue

                val weight = road.distanceKm
                val currentDist = distances[u] ?: Double.POSITIVE_INFINITY
                val neighborDist = distances[v] ?: Double.POSITIVE_INFINITY
                val newDist = currentDist + weight

                // Relajación de la arista si se encuentra un camino más corto
                if (newDist < neighborDist) {
                    distances[v] = newDist
                    predecessors[v] = u
                    pq.add(NodeDistance(v, newDist))

                    val vName = zoneMap[v]?.name ?: "Zona $v"
                    val newDistStr = String.format(Locale.US, "%.1f", newDist)

                    // Generar AlgorithmStep por cada arista relajada con descripción detallada en español incluyendo distancias
                    steps.add(
                        AlgorithmStep(
                            description = "Relajando arista entre $uName ($u) y $vName ($v) [distancia: $weight km]. Nueva distancia a $vName: $newDistStr km.",
                            highlightedZoneIds = setOf(u, v),
                            highlightedRoads = setOf(u to v)
                        )
                    )
                }
            }
        }

        // Verificar si el destino es alcanzable
        val finalDist = distances[toId] ?: Double.POSITIVE_INFINITY
        if (!destinationReached || finalDist == Double.POSITIVE_INFINITY) {
            steps.add(
                AlgorithmStep(
                    description = "Destino '$toName' (ID: $toId) es inalcanzable desde el origen '$fromName' (ID: $fromId).",
                    highlightedZoneIds = setOf(fromId, toId),
                    highlightedRoads = emptySet()
                )
            )
            return AlgorithmResult(result = null, steps = steps)
        }

        // Reconstrucción del camino óptimo utilizando el mapa de predecesores
        val path = mutableListOf<Int>()
        var curr: Int? = toId
        val pathRoads = mutableSetOf<Pair<Int, Int>>()

        while (curr != null) {
            path.add(0, curr)
            val pred = predecessors[curr]
            if (pred != null) {
                pathRoads.add(pred to curr)
            }
            curr = pred
        }

        val totalKm = finalDist
        val totalKmStr = String.format(Locale.US, "%.1f", totalKm)

        // Paso final con el camino reconstruido
        steps.add(
            AlgorithmStep(
                description = "Camino más corto reconstruido con éxito. Distancia total: $totalKmStr km (${path.size} zonas visitadas).",
                highlightedZoneIds = path.toSet(),
                highlightedRoads = pathRoads
            )
        )

        val pathResult = PathResult(zoneIds = path, totalKm = totalKm)
        return AlgorithmResult(result = pathResult, steps = steps)
    }
}
