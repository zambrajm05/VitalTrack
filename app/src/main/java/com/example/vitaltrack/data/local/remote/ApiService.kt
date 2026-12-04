package com.example.vitaltrack.data.remote

import com.example.vitaltrack.model.Reporte
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @GET("posts")
    suspend fun obtenerReportes(): List<Reporte>

    @POST("posts")
    suspend fun crearReporte(
        @Body reporte: Reporte
    ): Response<Reporte>
}