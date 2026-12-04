package com.example.vitaltrack.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.vitaltrack.model.PacienteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PacienteDao {

    // Registrar un paciente
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarPaciente(paciente: PacienteEntity)

    // Consultar pacientes de forma reactiva
    @Query("SELECT * FROM pacientes ORDER BY id DESC")
    fun obtenerPacientes(): Flow<List<PacienteEntity>>

    // Eliminar un paciente
    @Delete
    suspend fun eliminarPaciente(paciente: PacienteEntity)
}