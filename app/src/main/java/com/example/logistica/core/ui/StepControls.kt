package com.example.logistica.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Control visual composable para manejar la reproducción paso a paso de animaciones de algoritmos.
 *
 * @param stepPlayer Instancia de [StepPlayer] encargada del estado y la lógica de reproducción.
 * @param modifier Modificador de UI.
 */
@Composable
fun StepControls(
    stepPlayer: StepPlayer,
    modifier: Modifier = Modifier
) {
    val currentIndex by stepPlayer.currentIndex.collectAsState()
    val currentStep by stepPlayer.currentStep.collectAsState()
    val isPlaying by stepPlayer.isPlaying.collectAsState()
    val speed by stepPlayer.speed.collectAsState()
    val totalSteps = stepPlayer.totalSteps

    val stepDisplayIndex = if (totalSteps == 0) 0 else currentIndex + 1

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Contador de Pasos y Descripción del paso actual
            Text(
                text = "Paso $stepDisplayIndex de $totalSteps",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = currentStep?.description ?: "Sin pasos disponibles",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Botones de Control: Anterior, Play/Pausa, Siguiente, Reiniciar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { stepPlayer.previous() },
                    enabled = currentIndex > 0
                ) {
                    Text("Anterior")
                }

                OutlinedButton(
                    onClick = {
                        if (isPlaying) stepPlayer.pause() else stepPlayer.play()
                    },
                    enabled = totalSteps > 0
                ) {
                    Text(if (isPlaying) "Pausa" else "Play")
                }

                OutlinedButton(
                    onClick = { stepPlayer.next() },
                    enabled = currentIndex < totalSteps - 1
                ) {
                    Text("Siguiente")
                }

                OutlinedButton(
                    onClick = { stepPlayer.reset() }
                ) {
                    Text("Reiniciar")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Slider de Velocidad
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Velocidad: ${"%.2f".format(speed)}x",
                    style = MaterialTheme.typography.labelMedium
                )
                Slider(
                    value = speed,
                    onValueChange = { stepPlayer.setSpeed(it) },
                    valueRange = 0.25f..3.0f,
                    steps = 11
                )
            }
        }
    }
}
