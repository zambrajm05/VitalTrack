package com.example.vitaltrack.view

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.vitaltrack.ui.theme.*
import com.example.vitaltrack.view.components.SensorChart
import com.example.vitaltrack.viewmodel.SensorViewModel
import android.util.Log

@Composable
fun SensorScreen(
    sensorViewModel: SensorViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val state by sensorViewModel.uiState
        .collectAsStateWithLifecycle()

    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE)
                as SensorManager
    }

    val accelerometer = remember(sensorManager) {
        sensorManager.getDefaultSensor(
            Sensor.TYPE_ACCELEROMETER
        )
    }

    DisposableEffect(
        lifecycleOwner,
        sensorManager,
        accelerometer,
        state.isPaused,
        sensorViewModel
    ) {
        sensorViewModel.setSensorAvailable(
            accelerometer != null
        )

        var registered = false

        val listener = object : SensorEventListener {

            override fun onSensorChanged(event: SensorEvent?) {
                if (
                    event?.sensor?.type ==
                    Sensor.TYPE_ACCELEROMETER
                ) {
                    sensorViewModel.updateSensorData(
                        x = event.values[0],
                        y = event.values[1],
                        z = event.values[2],
                        timestamp = event.timestamp
                    )
                }
            }

            override fun onAccuracyChanged(
                sensor: Sensor?,
                accuracy: Int
            ) {
                // No se requiere calibracion adicional.
            }
        }

        fun startSensor() {
            if (
                !registered &&
                !state.isPaused &&
                accelerometer != null
            ) {
                registered = sensorManager.registerListener(
                    listener,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_GAME
                )

                sensorViewModel.setListening(registered)
                Log.d("VitalTrackSensor", "Sensor registrado: $registered")
            }
        }

        fun stopSensor() {
            if (registered) {
                sensorManager.unregisterListener(listener)
                Log.d("VitalTrackSensor", "Sensor liberado correctamente")
                registered = false
            }

            sensorViewModel.setListening(false)
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> startSensor()
                Lifecycle.Event.ON_PAUSE -> stopSensor()
                Lifecycle.Event.ON_STOP -> stopSensor()
                Lifecycle.Event.ON_DESTROY -> stopSensor()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        if (
            lifecycleOwner.lifecycle.currentState
                .isAtLeast(Lifecycle.State.RESUMED)
        ) {
            startSensor()
        }

        onDispose {
            stopSensor()
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Monitoreo físico",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Acelerómetro del dispositivo",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val statusColor = when {
            !state.sensorAvailable -> ErrorRed
            state.isPaused -> AccentYellow
            state.isListening -> PrimaryGreen
            else -> TextSecondary
        }

        val statusText = when {
            !state.sensorAvailable -> "Sensor no disponible"
            state.isPaused -> "Medición pausada"
            state.isListening -> "Sensor activo"
            else -> "Sensor inactivo"
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Sensors,
                        contentDescription = null,
                        tint = statusColor
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = statusText,
                        color = statusColor,
                        fontWeight = FontWeight.Medium
                    )
                }

                HorizontalDivider()

                Text(
                    text = "Magnitud de aceleración",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = if (state.currentData.timestamp != 0L)
                            "%.2f".format(state.currentData.magnitude)
                        else "--",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = "m/s²",
                        modifier = Modifier.padding(bottom = 6.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AxisCard(
                label = "Eje X",
                value = state.currentData.x,
                color = AxisX,
                modifier = Modifier.weight(1f)
            )

            AxisCard(
                label = "Eje Y",
                value = state.currentData.y,
                color = AxisY,
                modifier = Modifier.weight(1f)
            )

            AxisCard(
                label = "Eje Z",
                value = state.currentData.z,
                color = AxisZ,
                modifier = Modifier.weight(1f)
            )
        }

        SensorChart(
            history = state.history
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    sensorViewModel.togglePause()
                },
                enabled = state.sensorAvailable,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (state.isPaused)
                        Icons.Default.PlayArrow
                    else
                        Icons.Default.Pause,
                    contentDescription = null
                )

                Spacer(Modifier.width(6.dp))

                Text(
                    if (state.isPaused) "Reanudar"
                    else "Pausar"
                )
            }

            OutlinedButton(
                onClick = {
                    sensorViewModel.clearHistory()
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null
                )

                Spacer(Modifier.width(6.dp))

                Text("Limpiar")
            }
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    text = "El sensor se desactiva automáticamente " +
                            "al cambiar de pestaña o minimizar la aplicación.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Text(
            text = "El acelerómetro incluye la influencia de la gravedad.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AxisCard(
    label: String,
    value: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                color = color,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "%.2f".format(value),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "m/s²",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
