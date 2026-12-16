package com.example.logistica.core.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias para [ZonesRepositoryImpl].
 */
class ZonesRepositoryImplTest {

    private val repository = ZonesRepositoryImpl()

    @Test
    fun testGraphIsConnectedAndDistancesArePositive() {
        val graph = repository.getGraph()

        assertTrue("El grafo debe contener zonas", graph.zones.isNotEmpty())
        assertTrue("El grafo debe contener carreteras", graph.roads.isNotEmpty())

        // 1. Verificar que no haya distancias menores o iguales a cero
        for (road in graph.roads) {
            assertTrue(
                "La distancia entre la zona ${road.fromId} y ${road.toId} debe ser estrictamente mayor a 0 km",
                road.distanceKm > 0.0
            )
        }

        // 2. Verificar que existe al menos un almacén principal
        val warehouseCount = graph.zones.count { it.isWarehouse }
        assertTrue("Debe existir al menos un almacén central (isWarehouse = true)", warehouseCount > 0)

        // 3. Verificar que el grafo sea conexo utilizando recorrido en anchura (BFS)
        val allZoneIds = graph.zones.map { it.id }.toSet()
        val startZoneId = graph.zones.first().id

        val visited = mutableSetOf<Int>()
        val queue = ArrayDeque<Int>()

        queue.add(startZoneId)
        visited.add(startZoneId)

        while (queue.isNotEmpty()) {
            val currentId = queue.removeFirst()
            val neighbors = graph.getNeighbors(currentId)

            for (neighbor in neighbors) {
                if (visited.add(neighbor.id)) {
                    queue.add(neighbor.id)
                }
            }
        }

        assertEquals(
            "El grafo debe ser conexo (todas las zonas accesibles desde cualquier punto inicial)",
            allZoneIds,
            visited
        )
    }
}
