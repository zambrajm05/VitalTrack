package com.example.vitaltrack.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vitaltrack.data.local.AppDatabase
import com.example.vitaltrack.data.repository.PacienteRepository
import com.example.vitaltrack.model.PacienteEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PacienteViewModel(application: Application) :
    AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)

    private val repository = PacienteRepository(
        database.pacienteDao()
    )

    // Lista reactiva de pacientes
    val pacientes: StateFlow<List<PacienteEntity>> =
        repository.obtenerPacientes().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Registrar paciente
    fun insertarPaciente(
        nombre: String,
        edad: Int,
        documento: String
    ) {
        val paciente = PacienteEntity(
            nombre = nombre.trim(),
            edad = edad,
            documento = documento.trim()
        )

        viewModelScope.launch {
            repository.insertarPaciente(paciente)
        }
    }

    // Eliminar paciente
    fun eliminarPaciente(paciente: PacienteEntity) {
        viewModelScope.launch {
            repository.eliminarPaciente(paciente)
        }
    }
}