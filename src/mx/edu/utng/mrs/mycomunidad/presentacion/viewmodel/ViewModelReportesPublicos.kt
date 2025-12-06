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
import javax.inject.Inject

@HiltViewModel
class ViewModelReportesPublicos @Inject constructor(
    private val repositorioReportes: RepositorioReportes
) : ViewModel() {

    private val _reportesPublicos = MutableStateFlow<List<Reporte>>(emptyList())
    val reportesPublicos: StateFlow<List<Reporte>> = _reportesPublicos.asStateFlow()

    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun cargarReportesPublicos() {
        viewModelScope.launch {
            _estaCargando.value = true
            _error.value = null

            try {
                val reportesFiltrados = repositorioReportes.obtenerReportesPublicos()
                _reportesPublicos.value = reportesFiltrados
            } catch (e: Exception) {
                _error.value = "Error al cargar reportes públicos: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }
}