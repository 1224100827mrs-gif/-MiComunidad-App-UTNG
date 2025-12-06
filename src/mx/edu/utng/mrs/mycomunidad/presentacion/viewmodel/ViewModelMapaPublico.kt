package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioReportes
import javax.inject.Inject

@HiltViewModel
class ViewModelMapaPublico @Inject constructor(
    private val repositorioReportes: RepositorioReportes
) : ViewModel() {

    private val _reportesPublicos = MutableStateFlow<List<Reporte>>(emptyList())
    val reportesPublicos: StateFlow<List<Reporte>> = _reportesPublicos

    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando

    init {
        cargarReportesPublicos()
    }

    fun cargarReportesPublicos() {
        _estaCargando.value = true
        viewModelScope.launch {
            try {
                val todosReportes = repositorioReportes.obtenerTodosLosReportes()

                // Filtrar solo reportes aprobados o resueltos para vista pública
                val reportesPublicos = todosReportes.filter { reporte ->
                    reporte.estado == EstadoReporte.APROBADO ||
                            reporte.estado == EstadoReporte.RESUELTO
                }

                // Ordenar por fecha más reciente primero
                val reportesOrdenados = reportesPublicos.sortedByDescending { it.fechaCreacion }

                _reportesPublicos.value = reportesOrdenados
                println("✅ Reportes públicos cargados: ${reportesOrdenados.size}")
                reportesOrdenados.forEach { reporte ->
                    println("   - ${reporte.titulo} (${reporte.tipo}, ${reporte.estado})")
                }

            } catch (e: Exception) {
                println("❌ Error cargando reportes públicos: ${e.message}")
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun actualizarReportes() {
        cargarReportesPublicos()
    }
}