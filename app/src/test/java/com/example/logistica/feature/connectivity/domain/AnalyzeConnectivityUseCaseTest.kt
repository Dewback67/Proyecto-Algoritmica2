package com.example.logistica.feature.connectivity.domain

import com.example.logistica.core.data.ZonesRepositoryImpl
import com.example.logistica.core.domain.CityGraph
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Pruebas unitarias para [AnalyzeConnectivityUseCase] y la estructura [UnionFind].
 */
class AnalyzeConnectivityUseCaseTest {

    private val repository = ZonesRepositoryImpl()
    private val useCase = AnalyzeConnectivityUseCase()

    private lateinit var graph: CityGraph

    @Before
    fun setUp() {
        graph = repository.getGraph()
    }

    @Test
    fun testFullyConnectedGraphReturnsSingleComponent() {
        // 1. Caso sin bloqueos: el grafo debe formar un único componente conexo completo
        val analysis = useCase(graph, blockedRoads = emptySet())

        assertEquals(1, analysis.result.totalComponents)
        assertEquals(1, analysis.result.components.size)
        assertEquals(graph.zones.size, analysis.result.components.first().size)

        // Verificar la existencia de pasos con actualización de zoneGroups en cada paso
        assertTrue(analysis.steps.isNotEmpty())
        assertTrue(analysis.steps.all { it.zoneGroups.isNotEmpty() })
    }

    @Test
    fun testBlockadeIsolatesSingleZone() {
        // 2. Caso de aislamiento: Bloquear todas las vías de Ceja de El Alto (ID: 18)
        val isolatedZoneId = 18
        val blockedRoads = setOf(
            3 to 18,
            6 to 18,
            7 to 18
        )

        val analysis = useCase(graph, blockedRoads = blockedRoads)

        assertEquals(2, analysis.result.totalComponents)

        // Verificar que existe un componente aislado únicamente con la zona 18
        val isolatedComponent = analysis.result.components.find { it.contains(isolatedZoneId) }
        assertEquals(listOf(isolatedZoneId), isolatedComponent)

        // El componente principal debe contener las 18 zonas restantes
        val mainComponent = analysis.result.components.find { !it.contains(isolatedZoneId) }
        assertEquals(graph.zones.size - 1, mainComponent?.size)
    }

    @Test
    fun testBlockadeSplitsGraphIntoTwoComponents() {
        // 3. Caso de partición: Bloquear la conexión entre Obrajes (10) y Calacoto (11)
        // Separa la zona sur (11, 12, 13, 14, 15) del resto del grafo de La Paz
        val blockedRoads = setOf(
            10 to 11
        )

        val analysis = useCase(graph, blockedRoads = blockedRoads)

        assertEquals(2, analysis.result.totalComponents)

        val southernZoneIds = setOf(11, 12, 13, 14, 15)
        val southernComponent = analysis.result.components.find { it.containsAll(southernZoneIds) }

        assertEquals(5, southernComponent?.size)
        assertEquals(southernZoneIds.toList().sorted(), southernComponent?.sorted())

        val northernComponent = analysis.result.components.find { !it.contains(11) }
        assertEquals(14, northernComponent?.size)
    }
}
