package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioReportes
import javax.inject.Inject
import android.util.Log

@HiltViewModel
class ViewModelEditarReporte @Inject constructor(
    private val repositorioReportes: RepositorioReportes
) : ViewModel() {

    private val _reporte = MutableStateFlow<Reporte?>(null)
    val reporte: StateFlow<Reporte?> = _reporte.asStateFlow()

    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _edicionExitosa = MutableStateFlow(false)
    val edicionExitosa: StateFlow<Boolean> = _edicionExitosa.asStateFlow()

    companion object {
        private const val TAG = "ViewModelEditarReporte"
    }

    fun cargarReporte(reporteId: String) {
        viewModelScope.launch {
            _estaCargando.value = true
            _error.value = null

            try {
                val reporte = repositorioReportes.obtenerReportePorId(reporteId)
                if (reporte != null) {
                    _reporte.value = reporte
                    Log.d(TAG, "✅ Reporte cargado: ${reporte.titulo}")
                } else {
                    _error.value = "No se encontró el reporte"
                }
            } catch (e: Exception) {
                _error.value = "Error al cargar reporte: ${e.message}"
                Log.e(TAG, "❌ ERROR cargando reporte: ${e.message}")
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun editarReporte(
        reporteId: String,
        titulo: String,
        descripcion: String,
        tipo: TipoReporte,
        gravedad: String,
        latitud: Double,
        longitud: Double
    ) {
        viewModelScope.launch {
            _estaCargando.value = true
            _error.value = null

            try {
                val resultado = repositorioReportes.editarReporte(
                    reporteId = reporteId,
                    titulo = titulo,
                    descripcion = descripcion,
                    tipo = tipo,
                    gravedad = gravedad,
                    latitud = latitud,
                    longitud = longitud
                )

                if (resultado.isSuccess) {
                    _edicionExitosa.value = true
                    Log.d(TAG, "✅ Reporte editado exitosamente")
                } else {
                    _error.value = "Error al editar reporte: ${resultado.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _error.value = "Error al editar reporte: ${e.message}"
                Log.e(TAG, "❌ ERROR editando reporte: ${e.message}")
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun limpiarError() {
        _error.value = null
    }

    fun reiniciarEstado() {
        _edicionExitosa.value = false
        _error.value = null
    }
}