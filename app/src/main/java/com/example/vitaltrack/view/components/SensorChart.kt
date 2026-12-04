package com.example.vitaltrack.view.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import com.example.vitaltrack.model.SensorData
import com.example.vitaltrack.ui.theme.AxisX
import com.example.vitaltrack.ui.theme.AxisY
import com.example.vitaltrack.ui.theme.AxisZ
import kotlin.math.abs

@Composable
fun SensorChart(
    history: List<SensorData>,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outline

    val maxValue = maxOf(
        12f,
        history.maxOfOrNull {
            maxOf(abs(it.x), abs(it.y), abs(it.z))
        } ?: 12f
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Aceleración en tiempo real",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Últimas ${history.size} muestras",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                Column(
                    modifier = Modifier
                        .width(48.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    for (i in 0..4) {
                        val value =
                            maxValue - (maxValue * 2f / 4f) * i

                        Text(
                            text = "%.1f".format(value),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    val width = size.width
                    val height = size.height

                    for (i in 0..4) {
                        val y = height * i / 4f

                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    for (i in 0..5) {
                        val x = width * i / 5f

                        drawLine(
                            color = gridColor.copy(alpha = 0.4f),
                            start = Offset(x, 0f),
                            end = Offset(x, height),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    fun drawAxis(
                        color: Color,
                        selector: (SensorData) -> Float
                    ) {
                        if (history.size < 2) return

                        val path = Path()

                        history.forEachIndexed { index, sample ->

                            val x = width * index /
                                    (history.size - 1).toFloat()

                            val value = selector(sample)

                            val y = height / 2f -
                                    (value / maxValue) * height / 2f

                            if (index == 0) {
                                path.moveTo(x, y)
                            } else {
                                path.lineTo(x, y)
                            }
                        }

                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    clipRect {
                        drawAxis(AxisX) { it.x }
                        drawAxis(AxisY) { it.y }
                        drawAxis(AxisZ) { it.z }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Aceleración (m/s²) · Historial de muestras",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ChartLegend("Eje X", AxisX)
                ChartLegend("Eje Y", AxisY)
                ChartLegend("Eje Z", AxisZ)
            }
        }
    }
}

@Composable
private fun ChartLegend(
    label: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(
            modifier = Modifier.size(10.dp)
        ) {
            drawCircle(color = color)
        }

        Spacer(Modifier.width(6.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium
        )
    }
}
