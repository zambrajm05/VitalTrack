package com.example.vitaltrack.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.vitaltrack.model.PacienteEntity
import com.example.vitaltrack.viewmodel.PacienteViewModel

@Composable
fun PacienteScreen() {

    val pacienteViewModel: PacienteViewModel = viewModel()

    val pacientes by pacienteViewModel.pacientes.collectAsState()

    // Estados del formulario
    var nombre by rememberSaveable { mutableStateOf("") }
    var edad by rememberSaveable { mutableStateOf("") }
    var documento by rememberSaveable { mutableStateOf("") }

    var errorMensaje by rememberSaveable { mutableStateOf("") }

    // Paciente seleccionado para eliminar
    var pacienteSeleccionado by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Encabezado
        Text(
            text = "Gestión de pacientes",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Registra y administra los pacientes de VitalTrack",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Formulario
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    text = "Registrar paciente",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        errorMensaje = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nombre completo") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = edad,
                    onValueChange = {
                        edad = it.filter { caracter -> caracter.isDigit() }
                        errorMensaje = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Edad") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true
                )

                OutlinedTextField(
                    value = documento,
                    onValueChange = {
                        documento = it.filter { caracter ->
                            caracter.isLetterOrDigit()
                        }
                        errorMensaje = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Número de documento") },
                    singleLine = true
                )

                if (errorMensaje.isNotEmpty()) {
                    Text(
                        text = errorMensaje,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = {

                        val edadNumero = edad.toIntOrNull()

                        when {
                            nombre.isBlank() -> {
                                errorMensaje = "Ingresa el nombre del paciente"
                            }

                            edadNumero == null || edadNumero <= 0 -> {
                                errorMensaje = "Ingresa una edad válida"
                            }

                            documento.isBlank() -> {
                                errorMensaje = "Ingresa el documento"
                            }

                            pacientes.any {
                                it.documento == documento.trim()
                            } -> {
                                errorMensaje = "Este documento ya está registrado"
                            }

                            else -> {
                                pacienteViewModel.insertarPaciente(
                                    nombre = nombre.trim(),
                                    edad = edadNumero,
                                    documento = documento.trim()
                                )

                                nombre = ""
                                edad = ""
                                documento = ""
                                errorMensaje = ""
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Registrar paciente")
                }
            }
        }

        // Título de la lista
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pacientes registrados",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${pacientes.size} registrados",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Lista dinámica
        if (pacientes.isEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No hay pacientes registrados",
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = "Los pacientes que agregues aparecerán aquí.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                items(
                    items = pacientes,
                    key = { paciente -> paciente.id }
                ) { paciente ->

                    PacienteCard(
                        paciente = paciente,
                        onEliminar = {
                            pacienteSeleccionado = paciente.id
                        }
                    )
                }
            }
        }
    }

    // Confirmación de eliminación
    val pacienteAEliminar = pacientes.find {
        it.id == pacienteSeleccionado
    }

    if (pacienteAEliminar != null) {

        AlertDialog(
            onDismissRequest = {
                pacienteSeleccionado = null
            },
            title = {
                Text("Eliminar paciente")
            },
            text = {
                Text(
                    "¿Estás seguro de que deseas eliminar a ${pacienteAEliminar.nombre}?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pacienteViewModel.eliminarPaciente(
                            pacienteAEliminar
                        )
                        pacienteSeleccionado = null
                    }
                ) {
                    Text(
                        "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pacienteSeleccionado = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// Tarjeta individual de cada paciente
@Composable
private fun PacienteCard(
    paciente: PacienteEntity,
    onEliminar: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = paciente.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Documento: ${paciente.documento}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Edad: ${paciente.edad} años",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {

                OutlinedButton(
                    onClick = onEliminar
                ) {
                    Text(
                        text = "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}