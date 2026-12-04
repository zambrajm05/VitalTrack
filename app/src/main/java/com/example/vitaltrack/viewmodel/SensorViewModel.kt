package com.example.vitaltrack.viewmodel

import androidx.lifecycle.ViewModel
import com.example.vitaltrack.model.SensorData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SensorUiState(
    val currentData: SensorData = SensorData(),
    val history: List<SensorData> = emptyList(),
    val isPaused: Boolean = false,
    val sensorAvailable: Boolean = false,
    val isListening: Boolean = false
)

class SensorViewModel : ViewModel() {

    companion object {
        private const val MAX_SAMPLES = 100
        private const val SAMPLE_INTERVAL_NS = 50_000_000L
    }

    private val _uiState = MutableStateFlow(SensorUiState())
    val uiState = _uiState.asStateFlow()

    private var lastTimestamp = 0L

    fun updateSensorData(
        x: Float,
        y: Float,
        z: Float,
        timestamp: Long
    ) {
        if (_uiState.value.isPaused) return

        if (
            lastTimestamp != 0L &&
            timestamp - lastTimestamp < SAMPLE_INTERVAL_NS
        ) return

        lastTimestamp = timestamp

        val newData = SensorData(
            x = x,
            y = y,
            z = z,
            timestamp = timestamp
        )

        _uiState.update { state ->
            state.copy(
                currentData = newData,
                history = (state.history + newData)
                    .takeLast(MAX_SAMPLES)
            )
        }
    }

    fun setSensorAvailable(available: Boolean) {
        _uiState.update {
            it.copy(sensorAvailable = available)
        }
    }

    fun setListening(listening: Boolean) {
        _uiState.update {
            it.copy(isListening = listening)
        }
    }

    fun togglePause() {
        _uiState.update {
            it.copy(isPaused = !it.isPaused)
        }
    }

    fun clearHistory() {
        lastTimestamp = 0L

        _uiState.update {
            it.copy(history = emptyList())
        }
    }
}
