package com.example.vitaltrack.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.vitaltrack.model.Reporte
import com.example.vitaltrack.model.ReporteEntity
import com.example.vitaltrack.viewmodel.NetworkState
import com.example.vitaltrack.viewmodel.ReporteViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReporteScreen() {

    val reporteViewModel: ReporteViewModel = viewModel()

    val reportes by
    reporteViewModel.reportes.collectAsStateWithLifecycle()

    val estadoEnvio by
    reporteViewModel.envioState.collectAsStateWithLifecycle()

    val estadoConsulta by
    reporteViewModel.consultaState.collectAsStateWithLifecycle()

    val guardadoLocal by
    reporteViewModel.guardadoLocal.collectAsStateWithLifecycle()

    val errorLocal by
    reporteViewModel.errorLocal.collectAsStateWithLifecycle()

    var titulo by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var errorFormulario by rememberSaveable { mutableStateOf("") }

    var pestanaSeleccionada by rememberSaveable {
        mutableIntStateOf(0)
    }

    val enviando = estadoEnvio is NetworkState.Loading

    // Limpiar el formulario cuando Room confirma el guardado,
    // incluso si posteriormente falla la conexión.
    LaunchedEffect(guardadoLocal) {

        if (guardadoLocal) {
            titulo = ""
            descripcion = ""
            errorFormulario = ""
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {

            Text(
                text = "Reportes en red",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Almacenamiento local y comunicación REST.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Formulario de reportes.
        item {

            OutlinedTextField(
                value = titulo,
                onValueChange = {
                    titulo = it
                    errorFormulario = ""
                    reporteViewModel.limpiarEstadoEnvio()
                },
                label = { Text("Título del reporte") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !enviando,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                )
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = descripcion,
                onValueChange = {
                    descripcion = it
                    errorFormulario = ""
                    reporteViewModel.limpiarEstadoEnvio()
                },
                label = { Text("Descripción del reporte") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                enabled = !enviando,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                )
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {

                    if (titulo.isBlank() || descripcion.isBlank()) {

                        errorFormulario =
                            "Completa el título y la descripción."

                    } else {

                        errorFormulario = ""
                        pestanaSeleccionada = 0

                        reporteViewModel.crearReporte(
                            titulo,
                            descripcion
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !enviando
            ) {

                if (enviando) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )

                    Spacer(Modifier.width(10.dp))

                    Text("Guardando y enviando...")

                } else {

                    Text("Guardar y enviar reporte")
                }
            }

            if (errorFormulario.isNotEmpty()) {

                Text(
                    text = errorFormulario,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Estados de la solicitud POST.
            when (val estado = estadoEnvio) {

                is NetworkState.Loading -> {

                    Text(
                        text = "Procesando solicitud POST...",
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                is NetworkState.Success -> {

                    Text(
                        text = "POST exitoso. ID remoto: ${estado.data.id}",
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp),
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = "Reporte guardado localmente y enviado.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                is NetworkState.Error -> {

                    Text(
                        text = estado.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                null -> Unit
            }

            errorLocal?.let {

                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        // Selector de reportes locales y remotos.
        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                FilterChip(
                    selected = pestanaSeleccionada == 0,
                    onClick = { pestanaSeleccionada = 0 },
                    label = {
                        Text("Locales (${reportes.size})")
                    },
                    modifier = Modifier.weight(1f)
                )

                FilterChip(
                    selected = pestanaSeleccionada == 1,
                    onClick = { pestanaSeleccionada = 1 },
                    label = { Text("Servidor") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Botón para ejecutar GET.
        item {

            OutlinedButton(
                onClick = {
                    pestanaSeleccionada = 1
                    reporteViewModel.consultarReportes()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = estadoConsulta !is NetworkState.Loading
            ) {

                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text("Consultar servidor (GET)")
            }
        }

        if (pestanaSeleccionada == 0) {

            // Reportes almacenados en Room.
            item {

                Text(
                    text = "Mis reportes (${reportes.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (reportes.isEmpty()) {

                item {

                    Text(
                        text = "Todavía no tienes reportes guardados.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(
                items = reportes,
                key = { "local_${it.id}" }
            ) { reporte ->

                ReporteCard(
                    reporte = reporte,
                    onEliminar = {
                        reporteViewModel.eliminarReporte(reporte)
                    }
                )
            }

        } else {

            // Reportes obtenidos mediante Retrofit.
            when (val estado = estadoConsulta) {

                null -> {

                    item {

                        Text(
                            text = "Presiona Consultar servidor para obtener los reportes remotos.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is NetworkState.Loading -> {

                    item {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(26.dp),
                                strokeWidth = 3.dp
                            )

                            Spacer(Modifier.width(12.dp))

                            Text("Consultando servidor...")
                        }
                    }
                }

                is NetworkState.Success -> {

                    item {

                        Text(
                            text = "GET exitoso: ${estado.data.size} reportes",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = "Datos remotos de JSONPlaceholder",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    items(
                        items = estado.data,
                        key = { "remoto_${it.id}" }
                    ) { reporte ->

                        ReporteRemotoCard(reporte)
                    }
                }

                is NetworkState.Error -> {

                    item {

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.errorContainer
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    text = "Error de conexión",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    text = estado.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )

                                TextButton(
                                    onClick = {
                                        reporteViewModel.consultarReportes()
                                    }
                                ) {
                                    Text("Reintentar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Tarjeta de reporte almacenado localmente.
@Composable
private fun ReporteCard(
    reporte: ReporteEntity,
    onEliminar: () -> Unit
) {

    var mostrarConfirmacion by rememberSaveable(reporte.id) {
        mutableStateOf(false)
    }

    val fecha = remember(reporte.fecha) {

        SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.getDefault()
        ).format(Date(reporte.fecha))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = reporte.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = reporte.descripcion,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Registrado: $fecha",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )

            TextButton(
                onClick = { mostrarConfirmacion = true }
            ) {

                Text(
                    text = "Eliminar reporte",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    if (mostrarConfirmacion) {

        AlertDialog(
            onDismissRequest = {
                mostrarConfirmacion = false
            },
            title = { Text("Eliminar reporte") },
            text = {
                Text("¿Estás seguro de eliminar este reporte?")
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        onEliminar()
                        mostrarConfirmacion = false
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        mostrarConfirmacion = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// Tarjeta de reporte obtenido desde la API.
@Composable
private fun ReporteRemotoCard(reporte: Reporte) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = "Reporte remoto #${reporte.id}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = reporte.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = reporte.body,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Usuario remoto: ${reporte.userId}",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}