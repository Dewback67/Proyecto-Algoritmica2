package com.example.logistica.core.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import com.example.logistica.core.domain.Road
import com.example.logistica.core.domain.Zone
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

/**
 * Componente de mapa interactivo de OpenStreetMap para visualizar zonas, vías y rutas en La Paz.
 *
 * @param zones Lista de zonas del grafo urbano.
 * @param roads Lista de vías bidireccionales entre zonas.
 * @param modifier Modificador de UI de Compose.
 * @param zoneColors Mapa opcional de ID de zona a Color de Compose para personalización.
 * @param highlightedRoads Conjunto de pares de IDs de zonas que representan carreteras a resaltar.
 * @param routeZoneIds Lista ordenada de IDs de zonas para trazar una polílinea continua de ruta.
 * @param selectedZoneIds Conjunto de IDs de zonas seleccionadas.
 * @param onZoneTap Callback invocado al pulsar sobre un marcador de zona.
 */
@Composable
fun CityMap(
    zones: List<Zone>,
    roads: List<Road>,
    modifier: Modifier = Modifier,
    zoneColors: Map<Int, Color> = emptyMap(),
    highlightedRoads: Set<Pair<Int, Int>> = emptySet(),
    routeZoneIds: List<Int> = emptyList(),
    selectedZoneIds: Set<Int> = emptySet(),
    onZoneTap: (Int) -> Unit = {}
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(12.5)
                controller.setCenter(GeoPoint(-16.5000, -68.1300))
            }
        },
        update = { mapView ->
            mapView.overlays.clear()
            val zoneMap = zones.associateBy { it.id }

            // 1. Dibujar carreteras (líneas grises o destacadas)
            roads.forEach { road ->
                val fromZone = zoneMap[road.fromId]
                val toZone = zoneMap[road.toId]

                if (fromZone != null && toZone != null) {
                    val isHighlighted = (road.fromId to road.toId) in highlightedRoads ||
                            (road.toId to road.fromId) in highlightedRoads

                    val polyline = Polyline(mapView).apply {
                        setPoints(
                            listOf(
                                GeoPoint(fromZone.lat, fromZone.lon),
                                GeoPoint(toZone.lat, toZone.lon)
                            )
                        )
                        if (isHighlighted) {
                            outlinePaint.color = android.graphics.Color.parseColor("#FF6D00") // Naranja destacado
                            outlinePaint.strokeWidth = 10f
                        } else {
                            outlinePaint.color = android.graphics.Color.parseColor("#808080") // Gris
                            outlinePaint.strokeWidth = 4f
                        }
                    }
                    mapView.overlays.add(polyline)
                }
            }

            // 2. Dibujar la ruta principal como polílinea continua
            if (routeZoneIds.size >= 2) {
                val routePoints = routeZoneIds.mapNotNull { zoneMap[it] }.map { GeoPoint(it.lat, it.lon) }
                if (routePoints.size >= 2) {
                    val routePolyline = Polyline(mapView).apply {
                        setPoints(routePoints)
                        outlinePaint.color = android.graphics.Color.parseColor("#2962FF") // Azul de ruta
                        outlinePaint.strokeWidth = 14f
                    }
                    mapView.overlays.add(routePolyline)
                }
            }

            // 3. Dibujar marcadores por cada zona
            zones.forEach { zone ->
                val customColor = zoneColors[zone.id]
                val isSelected = zone.id in selectedZoneIds

                val defaultColorInt = when {
                    customColor != null -> customColor.toArgb()
                    isSelected -> android.graphics.Color.parseColor("#FFD600") // Amarillo Selección
                    zone.isWarehouse -> android.graphics.Color.parseColor("#D50000") // Rojo Almacén
                    else -> android.graphics.Color.parseColor("#00C853") // Verde Zona Normal
                }

                val marker = Marker(mapView).apply {
                    position = GeoPoint(zone.lat, zone.lon)
                    title = zone.name
                    snippet = if (zone.isWarehouse) "Almacén Central" else "Zona ID: ${zone.id}"
                    subDescription = if (zone.isWarehouse) "Punto Principal de Distribución" else null
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)

                    icon = createMarkerIcon(
                        context = mapView.context,
                        colorInt = defaultColorInt,
                        isWarehouse = zone.isWarehouse,
                        isSelected = isSelected
                    )

                    setOnMarkerClickListener { m, _ ->
                        m.showInfoWindow()
                        onZoneTap(zone.id)
                        true
                    }
                }

                mapView.overlays.add(marker)

                if (isSelected) {
                    marker.showInfoWindow()
                }
            }

            mapView.invalidate()
        }
    )
}

/**
 * Genera un icono circular personalizado para los marcadores.
 */
private fun createMarkerIcon(
    context: Context,
    colorInt: Int,
    isWarehouse: Boolean,
    isSelected: Boolean
): Drawable {
    val sizePx = if (isSelected) 52 else if (isWarehouse) 46 else 36
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorInt
        style = Paint.Style.FILL
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) android.graphics.Color.BLACK else android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = if (isSelected) 6f else 4f
    }

    val radius = sizePx / 2f - 4f
    canvas.drawCircle(sizePx / 2f, sizePx / 2f, radius, paint)
    canvas.drawCircle(sizePx / 2f, sizePx / 2f, radius, strokePaint)

    if (isWarehouse) {
        val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            style = Paint.Style.FILL
        }
        canvas.drawCircle(sizePx / 2f, sizePx / 2f, radius / 2.2f, innerPaint)
    }

    return BitmapDrawable(context.resources, bitmap)
}
