package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioComentarios
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioReportes
import javax.inject.Inject

@HiltViewModel
class ViewModelDetalleReporte @Inject constructor(
    private val repositorioReportes: RepositorioReportes,
    private val repositorioComentarios: RepositorioComentarios
) : ViewModel() {

    private val _estadoUI = MutableStateFlow<EstadoUI>(EstadoUI.Inicial)
    val estadoUI: StateFlow<EstadoUI> = _estadoUI

    private val _cantidadComentarios = MutableStateFlow(0)
    val cantidadComentarios: StateFlow<Int> = _cantidadComentarios

    fun cargarReporte(reporteId: String) {
        _estadoUI.value = EstadoUI.Cargando
        viewModelScope.launch {
            try {
                val reporte = repositorioReportes.obtenerReportePorId(reporteId)
                if (reporte != null) {
                    // ✅ DIAGNÓSTICO: Verificar qué datos llegan
                    android.util.Log.d("DETALLE_REPORTE_DEBUG", "📋 REPORTE CARGADO:")
                    android.util.Log.d("DETALLE_REPORTE_DEBUG", "   ID: ${reporte.id}")
                    android.util.Log.d("DETALLE_REPORTE_DEBUG", "   Título: ${reporte.titulo}")
                    android.util.Log.d("DETALLE_REPORTE_DEBUG", "   Usuario Nombre: ${reporte.usuarioNombre}")
                    android.util.Log.d("DETALLE_REPORTE_DEBUG", "   Usuario Email: ${reporte.usuarioEmail}")
                    android.util.Log.d("DETALLE_REPORTE_DEBUG", "   Usuario ID: ${reporte.usuarioId}")

                    _estadoUI.value = EstadoUI.Exito(reporte)
                    cargarCantidadComentarios(reporteId)
                } else {
                    _estadoUI.value = EstadoUI.Error("Reporte no encontrado")
                }
            } catch (e: Exception) {
                _estadoUI.value = EstadoUI.Error("Error al cargar el reporte: ${e.message}")
            }
        }
    }

    private fun cargarCantidadComentarios(reporteId: String) {
        viewModelScope.launch {
            try {
                val cantidad = repositorioComentarios.obtenerCantidadComentarios(reporteId)
                _cantidadComentarios.value = cantidad
            } catch (e: Exception) {
                // Ignorar error de cantidad de comentarios
            }
        }
    }

    fun actualizarCantidadComentarios(reporteId: String) {
        cargarCantidadComentarios(reporteId)
    }

    fun diagnosticarImagenes(reporteId: String) {
        viewModelScope.launch {
            try {
                android.util.Log.d("IMAGEN_DEBUG", "🔍 DIAGNÓSTICO DE IMÁGENES PARA: $reporteId")

                val documento = FirebaseFirestore.getInstance()
                    .collection("reportes")
                    .document(reporteId)
                    .get()
                    .await()

                if (documento.exists()) {
                    val datos = documento.data
                    android.util.Log.d("IMAGEN_DEBUG", "📄 DATOS COMPLETOS DEL DOCUMENTO:")
                    datos?.forEach { (key, value) ->
                        android.util.Log.d("IMAGEN_DEBUG", "   $key: $value (${value?.javaClass?.simpleName})")
                    }
                } else {
                    android.util.Log.e("IMAGEN_DEBUG", "❌ Documento no existe")
                }
            } catch (e: Exception) {
                android.util.Log.e("IMAGEN_DEBUG", "❌ Error en diagnóstico: ${e.message}")
            }
        }
    }

    sealed class EstadoUI {
        object Inicial : EstadoUI()
        object Cargando : EstadoUI()
        data class Exito(val reporte: Reporte) : EstadoUI()
        data class Error(val mensaje: String) : EstadoUI()
    }
}