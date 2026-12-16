package com.example.logistica.feature.connectivity.domain

/**
 * Resultado del análisis de conectividad del grafo urbano.
 *
 * @property components Lista de componentes conexos (cada componente contiene los IDs de sus zonas).
 * @property totalComponents Cantidad total de componentes disjuntos.
 */
data class ConnectivityResult(
    val components: List<List<Int>>,
    val totalComponents: Int = components.size
)
