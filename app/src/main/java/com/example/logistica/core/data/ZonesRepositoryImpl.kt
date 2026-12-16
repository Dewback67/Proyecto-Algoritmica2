package com.example.logistica.core.data

import com.example.logistica.core.domain.CityGraph
import com.example.logistica.core.domain.Road
import com.example.logistica.core.domain.Zone
import com.example.logistica.core.domain.ZonesRepository

/**
 * Implementación del repositorio de zonas con datos estáticos de la ciudad de La Paz, Bolivia.
 */
class ZonesRepositoryImpl : ZonesRepository {

    override fun getGraph(): CityGraph {
        val zones = listOf(
            Zone(id = 1, name = "Almacén Central", lat = -16.5000, lon = -68.1200, isWarehouse = true),
            Zone(id = 2, name = "Plaza Murillo / Centro", lat = -16.4955, lon = -68.1336),
            Zone(id = 3, name = "Sopocachi", lat = -16.5120, lon = -68.1290),
            Zone(id = 4, name = "San Jorge", lat = -16.5145, lon = -68.1225),
            Zone(id = 5, name = "Miraflores", lat = -16.5015, lon = -68.1220),
            Zone(id = 6, name = "San Pedro", lat = -16.5020, lon = -68.1350),
            Zone(id = 7, name = "Garita de Lima", lat = -16.4940, lon = -68.1430),
            Zone(id = 8, name = "Max Paredes", lat = -16.4980, lon = -68.1450),
            Zone(id = 9, name = "Villa Fátima", lat = -16.4810, lon = -68.1130),
            Zone(id = 10, name = "Obrajes", lat = -16.5260, lon = -68.1130),
            Zone(id = 11, name = "Calacoto", lat = -16.5410, lon = -68.0890),
            Zone(id = 12, name = "Cota Cota", lat = -16.5440, lon = -68.0690),
            Zone(id = 13, name = "Irpavi", lat = -16.5330, lon = -68.0830),
            Zone(id = 14, name = "San Miguel", lat = -16.5430, lon = -68.0850),
            Zone(id = 15, name = "Achumani", lat = -16.5290, lon = -68.0680),
            Zone(id = 16, name = "Següencoma", lat = -16.5350, lon = -68.1100),
            Zone(id = 17, name = "Alto Obrajes", lat = -16.5170, lon = -68.1110),
            Zone(id = 18, name = "Ceja de El Alto", lat = -16.5070, lon = -68.1600),
            Zone(id = 19, name = "Villa San Antonio", lat = -16.4960, lon = -68.1100)
        )

        val roads = listOf(
            Road(fromId = 1, toId = 2, distanceKm = 3.5),
            Road(fromId = 1, toId = 3, distanceKm = 2.8),
            Road(fromId = 1, toId = 4, distanceKm = 2.2),
            Road(fromId = 1, toId = 10, distanceKm = 3.0),
            Road(fromId = 1, toId = 17, distanceKm = 2.0),
            Road(fromId = 2, toId = 3, distanceKm = 2.1),
            Road(fromId = 2, toId = 5, distanceKm = 1.8),
            Road(fromId = 2, toId = 6, distanceKm = 1.2),
            Road(fromId = 2, toId = 7, distanceKm = 1.5),
            Road(fromId = 3, toId = 4, distanceKm = 1.1),
            Road(fromId = 3, toId = 6, distanceKm = 1.4),
            Road(fromId = 3, toId = 18, distanceKm = 5.2),
            Road(fromId = 4, toId = 5, distanceKm = 1.7),
            Road(fromId = 4, toId = 10, distanceKm = 2.9),
            Road(fromId = 4, toId = 17, distanceKm = 2.1),
            Road(fromId = 5, toId = 9, distanceKm = 3.1),
            Road(fromId = 5, toId = 19, distanceKm = 2.0),
            Road(fromId = 6, toId = 7, distanceKm = 1.3),
            Road(fromId = 6, toId = 8, distanceKm = 1.6),
            Road(fromId = 6, toId = 18, distanceKm = 4.8),
            Road(fromId = 7, toId = 8, distanceKm = 0.9),
            Road(fromId = 7, toId = 18, distanceKm = 4.5),
            Road(fromId = 9, toId = 19, distanceKm = 2.8),
            Road(fromId = 10, toId = 11, distanceKm = 3.2),
            Road(fromId = 10, toId = 16, distanceKm = 1.8),
            Road(fromId = 10, toId = 17, distanceKm = 1.5),
            Road(fromId = 11, toId = 12, distanceKm = 2.4),
            Road(fromId = 11, toId = 13, distanceKm = 1.9),
            Road(fromId = 11, toId = 14, distanceKm = 0.8),
            Road(fromId = 12, toId = 14, distanceKm = 1.8),
            Road(fromId = 12, toId = 15, distanceKm = 2.1),
            Road(fromId = 13, toId = 15, distanceKm = 2.3),
            Road(fromId = 14, toId = 15, distanceKm = 2.0),
            Road(fromId = 16, toId = 17, distanceKm = 2.2),
            Road(fromId = 17, toId = 19, distanceKm = 3.0)
        )

        return CityGraph(zones = zones, roads = roads)
    }
}
