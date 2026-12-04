package com.example.vitaltrack.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.vitaltrack.model.ReporteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReporteDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarReporte(reporte: ReporteEntity)

    @Query("SELECT * FROM reportes ORDER BY fecha DESC")
    fun obtenerReportes(): Flow<List<ReporteEntity>>

    @Delete
    suspend fun eliminarReporte(reporte: ReporteEntity)

    @Query("DELETE FROM reportes")
    suspend fun eliminarTodos()
}