package com.example.vitaltrack.data.repository

import com.example.vitaltrack.data.local.ReporteDao
import com.example.vitaltrack.data.remote.ApiService
import com.example.vitaltrack.model.Reporte
import com.example.vitaltrack.model.ReporteEntity
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException

class ReporteRepository(
    private val reporteDao: ReporteDao,
    private val apiService: ApiService
) {

    // Consultar reportes almacenados en Room.
    fun obtenerReportesLocales(): Flow<List<ReporteEntity>> {
        return reporteDao.obtenerReportes()
    }

    // Guardar reporte localmente.
    suspend fun guardarReporte(reporte: ReporteEntity) {
        reporteDao.insertarReporte(reporte)
    }

    // Eliminar reporte local.
    suspend fun eliminarReporte(reporte: ReporteEntity) {
        reporteDao.eliminarReporte(reporte)
    }

    // GET: consultar reportes del servidor.
    suspend fun obtenerReportesRemotos(): List<Reporte> {
        return apiService.obtenerReportes()
    }

    // POST: enviar reporte al servidor.
    suspend fun enviarReporte(reporte: ReporteEntity): Reporte {

        val reporteApi = Reporte(
            userId = 1,
            id = 0,
            title = reporte.titulo,
            body = reporte.descripcion
        )

        val respuesta = apiService.crearReporte(reporteApi)

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        return respuesta.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía."
            )
    }
}