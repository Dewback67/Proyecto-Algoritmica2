package com.example.logistica.feature.routing.domain

import com.example.logistica.core.domain.CityGraph
import com.example.logistica.core.domain.Road
import com.example.logistica.core.domain.Zone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias para [DijkstraShortestPathFinder] que validan:
 * 1. Ruta simple.
 * 2. Ruta alternativa más corta.
 * 3. Destino inalcanzable.
 * 4. Origen igual a destino.
 */
class DijkstraShortestPathFinderTest {

    private val finder = DijkstraShortestPathFinder()

    @Test
    fun testOriginEqualsDestination() {
        val zones = listOf(
            Zone(1, "Zona 1", 0.0, 0.0),
            Zone(2, "Zona 2", 1.0, 1.0)
        )
        val roads = listOf(Road(1, 2, 5.0))
        val graph = CityGraph(zones, roads)

        val result = finder.find(graph, fromId = 1, toId = 1, blockedRoads = emptySet())

        assertNotNull(result.result)
        assertEquals(listOf(1), result.result?.zoneIds)
        assertEquals(0.0, result.result?.totalKm ?: -1.0, 0.001)
        assertTrue(result.steps.isNotEmpty())
    }

    @Test
    fun testSimplePath() {
        // 1 --(2.0)-- 2 --(3.0)-- 3
        val zones = listOf(
            Zone(1, "Origen", 0.0, 0.0),
            Zone(2, "Intermedio", 1.0, 1.0),
            Zone(3, "Destino", 2.0, 2.0)
        )
        val roads = listOf(
            Road(1, 2, 2.0),
            Road(2, 3, 3.0)
        )
        val graph = CityGraph(zones, roads)

        val result = finder.find(graph, fromId = 1, toId = 3, blockedRoads = emptySet())

        assertNotNull(result.result)
        assertEquals(listOf(1, 2, 3), result.result?.zoneIds)
        assertEquals(5.0, result.result?.totalKm ?: -1.0, 0.001)
        assertTrue(result.steps.isNotEmpty())
        // Verificar que hay pasos de extracción y relajación
        assertTrue(result.steps.any { it.description.contains("Extrayendo") })
        assertTrue(result.steps.any { it.description.contains("Relajando") })
    }

    @Test
    fun testShorterAlternativePath() {
        // Camino 1: 1 -> 2 -> 3 (distancia: 2 + 10 = 12)
        // Camino 2 (más corto): 1 -> 4 -> 3 (distancia: 3 + 4 = 7)
        val zones = listOf(
            Zone(1, "Origen", 0.0, 0.0),
            Zone(2, "Largo A", 1.0, 1.0),
            Zone(3, "Destino", 2.0, 2.0),
            Zone(4, "Corto B", 1.5, 1.5)
        )
        val roads = listOf(
            Road(1, 2, 2.0),
            Road(2, 3, 10.0),
            Road(1, 4, 3.0),
            Road(4, 3, 4.0)
        )
        val graph = CityGraph(zones, roads)

        val result = finder.find(graph, fromId = 1, toId = 3, blockedRoads = emptySet())

        assertNotNull(result.result)
        assertEquals(listOf(1, 4, 3), result.result?.zoneIds)
        assertEquals(7.0, result.result?.totalKm ?: -1.0, 0.001)
    }

    @Test
    fun testUnreachableDestinationDueToBlockade() {
        // 1 --(2.0)-- 2 --(3.0)-- 3, pero carretera (2,3) bloqueada
        val zones = listOf(
            Zone(1, "Origen", 0.0, 0.0),
            Zone(2, "Intermedio", 1.0, 1.0),
            Zone(3, "Destino", 2.0, 2.0)
        )
        val roads = listOf(
            Road(1, 2, 2.0),
            Road(2, 3, 3.0)
        )
        val graph = CityGraph(zones, roads)
        val blockedRoads = setOf(2 to 3)

        val result = finder.find(graph, fromId = 1, toId = 3, blockedRoads = blockedRoads)

        assertNull(result.result)
        assertTrue(result.steps.any { it.description.contains("inalcanzable") })
    }
}
