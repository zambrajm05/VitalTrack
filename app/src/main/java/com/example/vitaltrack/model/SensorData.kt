package com.example.vitaltrack.model

import kotlin.math.sqrt

data class SensorData(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val timestamp: Long = 0L
) {
    val magnitude: Float
        get() = sqrt(x * x + y * y + z * z)
}
