package com.example.logistica.core.domain

/**
 * Representa el grafo urbano compuesto por zonas y conexiones viales bidireccionales.
 *
 * @property zones Lista de zonas que integran el grafo.
 * @property roads Lista de vías bidireccionales entre las zonas.
 */
class CityGraph(
    val zones: List<Zone>,
    val roads: List<Road>
) {
    private val zoneMap: Map<Int, Zone> = zones.associateBy { it.id }

    /**
     * Obtiene la zona correspondiente al identificador proporcionado.
     *
     * @param id Identificador de la zona.
     * @return La [Zone] correspondiente o null si no existe.
     */
    fun getZone(id: Int): Zone? = zoneMap[id]

    /**
     * Obtiene las zonas vecinas a la zona especificada excluyendo vías bloqueadas.
     *
     * @param zoneId Identificador de la zona origen.
     * @param blockedRoads Conjunto de pares de IDs de zonas que representan carreteras bloqueadas.
     * @return Lista de zonas adyacentes conectadas por vías no bloqueadas.
     */
    fun getNeighbors(zoneId: Int, blockedRoads: Set<Pair<Int, Int>> = emptySet()): List<Zone> {
        return getAdjacentRoads(zoneId, blockedRoads).mapNotNull { road ->
            val neighborId = if (road.fromId == zoneId) road.toId else road.fromId
            zoneMap[neighborId]
        }
    }

    /**
     * Obtiene las vías adyacentes a la zona especificada excluyendo las bloqueadas.
     *
     * @param zoneId Identificador de la zona origen.
     * @param blockedRoads Conjunto de carreteras bloqueadas.
     * @return Lista de carreteras no bloqueadas conectadas a la zona.
     */
    fun getAdjacentRoads(zoneId: Int, blockedRoads: Set<Pair<Int, Int>> = emptySet()): List<Road> {
        return roads.filter { road ->
            (road.fromId == zoneId || road.toId == zoneId) && !isRoadBlocked(road.fromId, road.toId, blockedRoads)
        }
    }

    /**
     * Obtiene las vías o aristas del grafo excluyendo las bloqueadas.
     *
     * @param blockedRoads Conjunto de carreteras bloqueadas.
     * @return Lista de carreteras disponibles.
     */
    fun getRoads(blockedRoads: Set<Pair<Int, Int>> = emptySet()): List<Road> {
        if (blockedRoads.isEmpty()) return roads
        return roads.filterNot { isRoadBlocked(it.fromId, it.toId, blockedRoads) }
    }

    /**
     * Comprueba si una carretera entre dos zonas está en el conjunto de bloqueos.
     *
     * @param fromId Identificador de la primera zona.
     * @param toId Identificador de la segunda zona.
     * @param blockedRoads Conjunto de carreteras bloqueadas.
     * @return Verdadero si la conexión entre ambas zonas está bloqueada.
     */
    fun isRoadBlocked(fromId: Int, toId: Int, blockedRoads: Set<Pair<Int, Int>>): Boolean {
        return (fromId to toId) in blockedRoads || (toId to fromId) in blockedRoads
    }
}
