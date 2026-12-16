package com.example.logistica.feature.delivery.domain

import com.example.logistica.core.domain.AlgorithmResult

/**
 * Interfaz para algoritmos de resolución del Problema del Viajante (TSP) para la planificación de repartos.
 */
interface TspSolver {
    /**
     * Resuelve el TSP visitando todas las paradas especificadas partiendo y regresando al depósito.
     *
     * @param depotId Identificador del almacén central o depósito.
     * @param stopIds Lista de identificadores de las zonas de parada/entrega.
     * @param distances Matriz de distancias precalculada entre las zonas.
     * @return [AlgorithmResult] con la [TspRoute] óptima/heurística y los pasos de ejecución.
     */
    fun solve(
        depotId: Int,
        stopIds: List<Int>,
        distances: DistanceMatrix
    ): AlgorithmResult<TspRoute>
}
