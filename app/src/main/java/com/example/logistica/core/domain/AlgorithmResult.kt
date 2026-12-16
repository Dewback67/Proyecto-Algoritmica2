package com.example.logistica.core.domain

/**
 * Encapsula el resultado final obtenido por un algoritmo junto a su secuencia de pasos de ejecución.
 *
 * @param T Tipo de dato del resultado final devuelto por el algoritmo.
 * @property result Resultado final del algoritmo.
 * @property steps Lista ordenada de pasos intermedios generados durante la ejecución.
 */
data class AlgorithmResult<T>(
    val result: T,
    val steps: List<AlgorithmStep>
)
