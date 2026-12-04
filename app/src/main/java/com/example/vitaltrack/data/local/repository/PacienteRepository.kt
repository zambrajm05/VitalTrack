package com.example.vitaltrack.data.repository

import com.example.vitaltrack.data.local.PacienteDao
import com.example.vitaltrack.model.PacienteEntity
import kotlinx.coroutines.flow.Flow

class PacienteRepository(
    private val pacienteDao: PacienteDao
) {

    // Obtener todos los pacientes
    fun obtenerPacientes(): Flow<List<PacienteEntity>> {
        return pacienteDao.obtenerPacientes()
    }

    // Registrar un paciente
    suspend fun insertarPaciente(paciente: PacienteEntity) {
        pacienteDao.insertarPaciente(paciente)
    }

    // Eliminar un paciente
    suspend fun eliminarPaciente(paciente: PacienteEntity) {
        pacienteDao.eliminarPaciente(paciente)
    }
}

