package com.example.logistica.core.ui

import com.example.logistica.core.domain.AlgorithmStep
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/**
 * Pruebas unitarias para [StepPlayer] verificando navegación de pasos (next, previous),
 * límites de bordes y control de velocidad.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class StepPlayerTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    private val sampleSteps = listOf(
        AlgorithmStep(description = "Paso 1: Inicio", highlightedZoneIds = setOf(1), highlightedRoads = emptySet()),
        AlgorithmStep(description = "Paso 2: Exploración", highlightedZoneIds = setOf(1, 2), highlightedRoads = setOf(1 to 2)),
        AlgorithmStep(description = "Paso 3: Fin", highlightedZoneIds = setOf(1, 2, 3), highlightedRoads = setOf(1 to 2, 2 to 3))
    )

    private lateinit var stepPlayer: StepPlayer

    @Before
    fun setUp() {
        stepPlayer = StepPlayer(
            initialSteps = sampleSteps,
            coroutineScope = testScope,
            baseDelayMs = 100L
        )
    }

    @Test
    fun testInitialState() {
        assertEquals(0, stepPlayer.currentIndex.value)
        assertEquals(sampleSteps[0], stepPlayer.currentStep.value)
        assertEquals(3, stepPlayer.totalSteps)
        assertFalse(stepPlayer.isPlaying.value)
        assertEquals(1.0f, stepPlayer.speed.value, 0.01f)
    }

    @Test
    fun testNextIncrementsIndexAndUpdatesCurrentStep() {
        stepPlayer.next()
        assertEquals(1, stepPlayer.currentIndex.value)
        assertEquals(sampleSteps[1], stepPlayer.currentStep.value)

        stepPlayer.next()
        assertEquals(2, stepPlayer.currentIndex.value)
        assertEquals(sampleSteps[2], stepPlayer.currentStep.value)
    }

    @Test
    fun testNextBoundaryLimitDoesNotExceedMaxIndex() {
        stepPlayer.next() // 1
        stepPlayer.next() // 2 (último paso)
        stepPlayer.next() // Intento de avanzar más allá del límite superior

        assertEquals(2, stepPlayer.currentIndex.value)
        assertEquals(sampleSteps[2], stepPlayer.currentStep.value)
    }

    @Test
    fun testPreviousDecrementsIndexAndUpdatesCurrentStep() {
        stepPlayer.next() // 1
        stepPlayer.next() // 2

        stepPlayer.previous()
        assertEquals(1, stepPlayer.currentIndex.value)
        assertEquals(sampleSteps[1], stepPlayer.currentStep.value)

        stepPlayer.previous()
        assertEquals(0, stepPlayer.currentIndex.value)
        assertEquals(sampleSteps[0], stepPlayer.currentStep.value)
    }

    @Test
    fun testPreviousBoundaryLimitDoesNotGoBelowZero() {
        assertEquals(0, stepPlayer.currentIndex.value)
        stepPlayer.previous() // Intento de retroceder por debajo del índice 0

        assertEquals(0, stepPlayer.currentIndex.value)
        assertEquals(sampleSteps[0], stepPlayer.currentStep.value)
    }

    @Test
    fun testResetRestoresIndexToZero() {
        stepPlayer.next()
        stepPlayer.next()
        assertEquals(2, stepPlayer.currentIndex.value)

        stepPlayer.reset()
        assertEquals(0, stepPlayer.currentIndex.value)
        assertEquals(sampleSteps[0], stepPlayer.currentStep.value)
    }

    @Test
    fun testEmptyStepsListHandling() {
        val emptyPlayer = StepPlayer(emptyList(), testScope)
        assertEquals(0, emptyPlayer.currentIndex.value)
        assertNull(emptyPlayer.currentStep.value)

        emptyPlayer.next()
        assertEquals(0, emptyPlayer.currentIndex.value)

        emptyPlayer.previous()
        assertEquals(0, emptyPlayer.currentIndex.value)
    }

    @Test
    fun testSetSpeedClampsValue() {
        stepPlayer.setSpeed(2.0f)
        assertEquals(2.0f, stepPlayer.speed.value, 0.01f)

        stepPlayer.setSpeed(10.0f) // Supera el límite máximo permitible
        assertEquals(4.0f, stepPlayer.speed.value, 0.01f)

        stepPlayer.setSpeed(0.01f) // Inferior al límite mínimo permitible
        assertEquals(0.25f, stepPlayer.speed.value, 0.01f)
    }
}
