package com.example.logistica.feature.delivery.domain

import com.example.logistica.core.data.ZonesRepositoryImpl
import com.example.logistica.feature.routing.domain.DijkstraShortestPathFinder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias para [NearestNeighborSolver], [DpTspSolver] y [BruteForceSolver] evaluando
 * la resolución del Problema del Viajante (TSP) con 4 a 5 paradas.
 */
class TspSolverTest {

    private val zonesRepository = ZonesRepositoryImpl()
    private val graph = zonesRepository.getGraph()
    private val shortestPathFinder = DijkstraShortestPathFinder()

    @Test
    fun testTspSolversWith4To5Stops() {
        val depotId = 1 // Almacén Central
        val stopIds = listOf(2, 3, 4, 5, 6) // 5 paradas de entrega

        val distanceMatrix = DistanceMatrix.create(graph, listOf(depotId) + stopIds, shortestPathFinder)

        val nnSolver = NearestNeighborSolver()
        val dpSolver = DpTspSolver()
        val bfSolver = BruteForceSolver()

        val nnResult = nnSolver.solve(depotId, stopIds, distanceMatrix)
        val dpResult = dpSolver.solve(depotId, stopIds, distanceMatrix)
        val bfResult = bfSolver.solve(depotId, stopIds, distanceMatrix)

        // 1. Validar que todos devuelven rutas no nulas y con pasos registrados
        assertNotNull(nnResult.result)
        assertNotNull(dpResult.result)
        assertNotNull(bfResult.result)
        assertTrue(nnResult.steps.isNotEmpty())
        assertTrue(dpResult.steps.isNotEmpty())
        assertTrue(bfResult.steps.isNotEmpty())

        // 2. Validar que las rutas empiezan y terminan en el depósito
        val nnRoute = nnResult.result
        val dpRoute = dpResult.result
        val bfRoute = bfResult.result

        assertEquals(depotId, nnRoute.orderedZoneIds.first())
        assertEquals(depotId, nnRoute.orderedZoneIds.last())

        assertEquals(depotId, dpRoute.orderedZoneIds.first())
        assertEquals(depotId, dpRoute.orderedZoneIds.last())

        assertEquals(depotId, bfRoute.orderedZoneIds.first())
        assertEquals(depotId, bfRoute.orderedZoneIds.last())

        // 3. Validar que visitan todas las paradas (número de nodos en ruta = paradas + 2 por el depósito)
        assertEquals(stopIds.size + 2, nnRoute.orderedZoneIds.size)
        assertEquals(stopIds.size + 2, dpRoute.orderedZoneIds.size)
        assertEquals(stopIds.size + 2, bfRoute.orderedZoneIds.size)

        // 4. Validar equivalencia exacta entre Programación Dinámica (Held-Karp) y Fuerza Bruta
        assertEquals(
            "Programación Dinámica y Fuerza Bruta deben obtener exactamente la misma distancia óptima",
            bfRoute.totalKm,
            dpRoute.totalKm,
            0.0001
        )

        // 5. Validar que el solver exacto por DP nunca es peor que el heurístico (totalKm DP <= totalKm NN)
        assertTrue(
            "El solver exacto por DP (${dpRoute.totalKm} km) no debe ser peor que el heurístico (${nnRoute.totalKm} km)",
            dpRoute.totalKm <= nnRoute.totalKm + 0.001
        )
    }
}
