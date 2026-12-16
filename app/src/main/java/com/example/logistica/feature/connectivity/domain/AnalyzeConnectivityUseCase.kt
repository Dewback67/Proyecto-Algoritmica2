package com.example.logistica.feature.connectivity.domain

import com.example.logistica.core.domain.AlgorithmResult
import com.example.logistica.core.domain.AlgorithmStep
import com.example.logistica.core.domain.CityGraph

/**
 * Caso de uso que analiza los componentes conexos de la red vial procesando carreteras activas con Union-Find.
 */
class AnalyzeConnectivityUseCase {

    /**
     * Ejecuta el algoritmo Union-Find sobre el grafo excluyendo las aristas bloqueadas.
     *
     * @param graph Grafo de la ciudad.
     * @param blockedRoads Conjunto de carreteras bloqueadas.
     * @return [AlgorithmResult] con los componentes conexos y los pasos detallados de la animación.
     */
    operator fun invoke(
        graph: CityGraph,
        blockedRoads: Set<Pair<Int, Int>> = emptySet()
    ): AlgorithmResult<ConnectivityResult> {
        val zoneIds = graph.zones.map { it.id }
        val uf = UnionFind(zoneIds)
        val steps = mutableListOf<AlgorithmStep>()

        // Paso inicial de la simulación
        steps.add(
            AlgorithmStep(
                description = "Inicio de análisis de conectividad con ${zoneIds.size} zonas disjuntas.",
                highlightedZoneIds = emptySet(),
                highlightedRoads = emptySet(),
                zoneGroups = uf.getGroupsMap()
            )
        )

        // Obtener únicamente las carreteras NO bloqueadas
        val activeRoads = graph.getRoads(blockedRoads)

        // Procesar cada arista disponible con la estructura Union-Find
        for (road in activeRoads) {
            val u = road.fromId
            val v = road.toId
            val nameU = graph.getZone(u)?.name ?: "Zona $u"
            val nameV = graph.getZone(v)?.name ?: "Zona $v"

            // Intentar unir los conjuntos contiguos
            val isUnited = uf.union(u, v)

            if (isUnited) {
                // Paso generado cuando la arista une dos componentes previamente disjuntos
                steps.add(
                    AlgorithmStep(
                        description = "Unión exitosa: $nameU (ID: $u) con $nameV (ID: $v).",
                        highlightedZoneIds = setOf(u, v),
                        highlightedRoads = setOf(u to v),
                        zoneGroups = uf.getGroupsMap() // zoneGroups actualizado para coloreado en UI
                    )
                )
            } else {
                // Paso generado cuando los nodos ya pertenecen al mismo grupo y la arista se omite
                steps.add(
                    AlgorithmStep(
                        description = "Arista omitida: $nameU (ID: $u) y $nameV (ID: $v) ya están en la misma componente.",
                        highlightedZoneIds = setOf(u, v),
                        highlightedRoads = setOf(u to v),
                        zoneGroups = uf.getGroupsMap() // zoneGroups actualizado
                    )
                )
            }
        }

        // Recuperar la lista final de componentes conexos
        val components = uf.getConnectedComponents()
        val result = ConnectivityResult(components = components)

        // Paso final del algoritmo
        steps.add(
            AlgorithmStep(
                description = "Análisis finalizado: Se identificaron ${components.size} componentes conexos.",
                highlightedZoneIds = emptySet(),
                highlightedRoads = emptySet(),
                zoneGroups = uf.getGroupsMap()
            )
        )

        return AlgorithmResult(result = result, steps = steps)
    }
}
