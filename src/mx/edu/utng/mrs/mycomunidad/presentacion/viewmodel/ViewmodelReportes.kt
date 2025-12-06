package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioReportes
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioAutenticacion
import javax.inject.Inject

@HiltViewModel
class ViewModelReportes @Inject constructor(
    private val repositorioReportes: RepositorioReportes,
    private val repositorioAutenticacion: RepositorioAutenticacion
) : ViewModel() {

    private val _reportes = MutableStateFlow<List<Reporte>>(emptyList())
    val reportes: StateFlow<List<Reporte>> = _reportes.asStateFlow()

    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun cargarReportes() {
        viewModelScope.launch {
            _estaCargando.value = true
            _error.value = null

            try {
                val listaReportes = repositorioReportes.obtenerTodosLosReportes()
                val reportesFiltrados = listaReportes.filter { reporte ->
                    reporte.estado == EstadoReporte.APROBADO || reporte.estado == EstadoReporte.RESUELTO
                }
                _reportes.value = reportesFiltrados
                println("✅ Reportes comunidad cargados: ${reportesFiltrados.size}")

            } catch (e: Exception) {
                _error.value = "Error al cargar reportes: ${e.message}"
                println("❌ Error en cargarReportes: ${e.message}")
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun obtenerUsuarioActualId(): String {
        return repositorioAutenticacion.obtenerUsuarioActual()?.id ?: ""
    }

    fun alternarMeGusta(reporteId: String) {
        viewModelScope.launch {
            try {
                repositorioReportes.alternarMeGusta(reporteId)
                cargarReportes()
            } catch (e: Exception) {
                _error.value = "Error al dar like: ${e.message}"
            }
        }
    }
    fun limpiarError() {
        _error.value = null
    }
}