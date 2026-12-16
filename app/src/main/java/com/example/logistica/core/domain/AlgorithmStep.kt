package com.example.logistica.core.domain

/**
 * Representa un paso individual dentro del proceso de ejecución de un algoritmo para su animación o depuración.
 *
 * @property description Explicación textual del estado actual en el algoritmo.
 * @property highlightedZoneIds Identificadores de las zonas destacadas en este paso.
 * @property highlightedRoads Conjunto de vías destacadas representadas por pares de IDs de zonas.
 * @property zoneGroups Mapa opcional de ID de zona a ID de grupo para representación de conjuntos o componentes.
 */
data class AlgorithmStep(
    val description: String,
    val highlightedZoneIds: Set<Int>,
    val highlightedRoads: Set<Pair<Int, Int>>,
    val zoneGroups: Map<Int, Int> = emptyMap()
)
