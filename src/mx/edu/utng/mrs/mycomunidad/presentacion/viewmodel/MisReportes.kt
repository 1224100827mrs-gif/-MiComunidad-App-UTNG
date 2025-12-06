package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioReportes
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioAutenticacion
import javax.inject.Inject
import android.util.Log

@HiltViewModel
class ViewModelMisReportes @Inject constructor(
    private val repositorioReportes: RepositorioReportes,
    private val repositorioAutenticacion: RepositorioAutenticacion
) : ViewModel() {

    private val _misReportes = MutableStateFlow<List<Reporte>>(emptyList())
    val misReportes: StateFlow<List<Reporte>> = _misReportes.asStateFlow()

    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    companion object {
        private const val TAG = "ViewModelMisReportes"
    }

    init {
        Log.d(TAG, "ViewModelMisReportes INICIALIZADO")
        cargarMisReportes()
    }

    fun cargarMisReportes() {
        viewModelScope.launch {
            _estaCargando.value = true
            _error.value = null

            try {
                val usuarioActual = repositorioAutenticacion.obtenerUsuarioActual()
                if (usuarioActual == null) {
                    _error.value = "Usuario no autenticado"
                    _misReportes.value = emptyList()
                    return@launch
                }

                val reportes = repositorioReportes.obtenerReportesPorUsuario(usuarioActual.id)
                _misReportes.value = reportes

            } catch (e: Exception) {
                _error.value = "Error al cargar reportes: ${e.message}"
                _misReportes.value = emptyList()
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun obtenerUsuarioActualId(): String {
        val usuarioId = repositorioAutenticacion.obtenerUsuarioActual()?.id ?: ""
        return usuarioId
    }

    fun alternarMeGusta(reporteId: String) {
        viewModelScope.launch {
            try {
                repositorioReportes.alternarMeGusta(reporteId)
                cargarMisReportes()
            } catch (e: Exception) {
                _error.value = "Error al dar like: ${e.message}"
            }
        }
    }

    fun eliminarReporte(reporteId: String) {
        viewModelScope.launch {
            try {
                repositorioReportes.eliminarReporte(reporteId)
                cargarMisReportes()
            } catch (e: Exception) {
                _error.value = "Error al eliminar reporte: ${e.message}"
            }
        }
    }

    fun limpiarError() {
        _error.value = null
    }

    fun recargarReportes() {
        cargarMisReportes()
    }
}
