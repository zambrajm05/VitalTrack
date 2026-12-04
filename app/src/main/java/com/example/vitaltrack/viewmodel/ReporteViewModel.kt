package com.example.vitaltrack.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vitaltrack.data.local.AppDatabase
import com.example.vitaltrack.data.remote.RetrofitClient
import com.example.vitaltrack.data.repository.ReporteRepository
import com.example.vitaltrack.model.Reporte
import com.example.vitaltrack.model.ReporteEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReporteViewModel(application: Application) :
    AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)

    private val repository = ReporteRepository(
        database.reporteDao(),
        RetrofitClient.apiService
    )

    // Reportes locales: Room.
    val reportes: StateFlow<List<ReporteEntity>> =
        repository.obtenerReportesLocales().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Estado de la solicitud POST.
    private val _envioState =
        MutableStateFlow<NetworkState<Reporte>?>(null)

    val envioState = _envioState.asStateFlow()

    // Estado de la solicitud GET.
    private val _consultaState =
        MutableStateFlow<NetworkState<List<Reporte>>?>(null)

    val consultaState = _consultaState.asStateFlow()

    // Indica si el último reporte se guardó localmente.
    private val _guardadoLocal = MutableStateFlow(false)

    val guardadoLocal = _guardadoLocal.asStateFlow()

    // Mensajes de operaciones locales.
    private val _errorLocal = MutableStateFlow<String?>(null)

    val errorLocal = _errorLocal.asStateFlow()

    // GET: consultar reportes remotos.
    fun consultarReportes() {

        if (_consultaState.value is NetworkState.Loading) return

        _consultaState.value = NetworkState.Loading

        viewModelScope.launch {

            try {

                Log.d("VitalTrackAPI", "Iniciando solicitud GET")

                val resultado = repository.obtenerReportesRemotos()

                _consultaState.value =
                    NetworkState.Success(resultado)

                Log.d(
                    "VitalTrackAPI",
                    "GET exitoso: ${resultado.size} reportes"
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _consultaState.value = NetworkState.Error(
                    "No se pudo consultar el servidor. Verifica tu conexión."
                )

                Log.e("VitalTrackAPI", "Error GET", e)
            }
        }
    }

    // Guardar localmente y enviar mediante POST.
    fun crearReporte(titulo: String, descripcion: String) {

        if (titulo.isBlank() || descripcion.isBlank()) return

        if (_envioState.value is NetworkState.Loading) return

        _guardadoLocal.value = false
        _envioState.value = NetworkState.Loading

        viewModelScope.launch {

            val reporteLocal = ReporteEntity(
                titulo = titulo.trim(),
                descripcion = descripcion.trim()
            )

            // Primera etapa: almacenamiento local.
            try {

                repository.guardarReporte(reporteLocal)

                _guardadoLocal.value = true

                Log.d(
                    "VitalTrackAPI",
                    "Reporte guardado en Room"
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _envioState.value = NetworkState.Error(
                    "No se pudo guardar el reporte en el dispositivo."
                )

                Log.e("VitalTrackAPI", "Error Room", e)

                return@launch
            }

            // Segunda etapa: comunicación con el servidor.
            try {

                Log.d("VitalTrackAPI", "Iniciando solicitud POST")

                val respuesta = repository.enviarReporte(reporteLocal)

                _envioState.value =
                    NetworkState.Success(respuesta)

                Log.d(
                    "VitalTrackAPI",
                    "POST exitoso. ID remoto: ${respuesta.id}"
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _envioState.value = NetworkState.Error(
                    "Reporte guardado localmente, pero no se pudo enviar al servidor."
                )

                Log.e("VitalTrackAPI", "Error POST", e)
            }
        }
    }

    // Eliminar reporte local.
    fun eliminarReporte(reporte: ReporteEntity) {

        viewModelScope.launch {

            try {

                repository.eliminarReporte(reporte)

                _errorLocal.value = null

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _errorLocal.value =
                    "No se pudo eliminar el reporte."
            }
        }
    }

    fun limpiarEstadoEnvio() {
        if (_envioState.value !is NetworkState.Loading) {
            _envioState.value = null
            _guardadoLocal.value = false
        }
    }
}