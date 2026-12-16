package com.example.logistica.core.ui

import com.example.logistica.core.domain.AlgorithmStep
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Reproductor de animaciones para avanzar paso a paso o automáticamente sobre una lista de [AlgorithmStep].
 *
 * @param initialSteps Lista de pasos del algoritmo a reproducir.
 * @param coroutineScope Scope de corrutinas para gestionar la reproducción automática.
 * @param baseDelayMs Tiempo base de retraso en milisegundos entre pasos.
 */
class StepPlayer(
    initialSteps: List<AlgorithmStep> = emptyList(),
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main),
    private val baseDelayMs: Long = 1000L
) {
    private var steps: List<AlgorithmStep> = initialSteps

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    private val _currentStep = MutableStateFlow<AlgorithmStep?>(initialSteps.firstOrNull())
    val currentStep: StateFlow<AlgorithmStep?> = _currentStep.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _speed = MutableStateFlow(1.0f)
    val speed: StateFlow<Float> = _speed.asStateFlow()

    val totalSteps: Int get() = steps.size

    private var playbackJob: Job? = null

    init {
        updateStepState()
    }

    /**
     * Actualiza la lista de pasos a reproducir y reinicia el índice a cero.
     */
    fun setSteps(newSteps: List<AlgorithmStep>) {
        pause()
        steps = newSteps
        _currentIndex.value = 0
        updateStepState()
    }

    /**
     * Avanza al siguiente paso de la animación si existe.
     */
    fun next() {
        pause()
        if (steps.isNotEmpty() && _currentIndex.value < steps.size - 1) {
            _currentIndex.value += 1
            updateStepState()
        }
    }

    /**
     * Retrocede al paso anterior de la animación si es posible.
     */
    fun previous() {
        pause()
        if (steps.isNotEmpty() && _currentIndex.value > 0) {
            _currentIndex.value -= 1
            updateStepState()
        }
    }

    /**
     * Inicia la reproducción automática de los pasos.
     */
    fun play() {
        if (_isPlaying.value || steps.isEmpty()) return

        if (_currentIndex.value >= steps.size - 1) {
            _currentIndex.value = 0
            updateStepState()
        }

        _isPlaying.value = true
        playbackJob?.cancel()

        playbackJob = coroutineScope.launch {
            while (_isPlaying.value && _currentIndex.value < steps.size - 1) {
                val delayTime = (baseDelayMs / _speed.value).toLong().coerceAtLeast(50L)
                delay(delayTime)
                if (_isPlaying.value) {
                    if (_currentIndex.value < steps.size - 1) {
                        _currentIndex.value += 1
                        updateStepState()
                    } else {
                        break
                    }
                }
            }
            _isPlaying.value = false
        }
    }

    /**
     * Pausa la reproducción automática.
     */
    fun pause() {
        _isPlaying.value = false
        playbackJob?.cancel()
        playbackJob = null
    }

    /**
     * Reinicia la animación al primer paso.
     */
    fun reset() {
        pause()
        _currentIndex.value = 0
        updateStepState()
    }

    /**
     * Establece el multiplicador de velocidad de reproducción (ej. 0.5x, 1x, 2x).
     */
    fun setSpeed(newSpeed: Float) {
        _speed.value = newSpeed.coerceIn(0.25f, 4.0f)
    }

    private fun updateStepState() {
        _currentStep.value = if (steps.isNotEmpty() && _currentIndex.value in steps.indices) {
            steps[_currentIndex.value]
        } else {
            null
        }
    }
}
