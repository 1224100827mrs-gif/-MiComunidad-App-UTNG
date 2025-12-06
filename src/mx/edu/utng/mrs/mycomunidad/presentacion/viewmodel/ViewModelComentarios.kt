package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Comentario
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioComentarios
import javax.inject.Inject

@HiltViewModel
class ViewModelComentarios @Inject constructor(
    private val repositorioComentarios: RepositorioComentarios
) : ViewModel() {

    private val _comentarios = MutableStateFlow<List<Comentario>>(emptyList())
    val comentarios: StateFlow<List<Comentario>> = _comentarios

    private val _estadoUI = MutableStateFlow<EstadoUI>(EstadoUI.Inicial)
    val estadoUI: StateFlow<EstadoUI> = _estadoUI

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError

    fun cargarComentarios(reporteId: String) {
        viewModelScope.launch {
            _estadoUI.value = EstadoUI.Cargando
            try {
                repositorioComentarios.obtenerComentariosPorReporte(reporteId).collect { listaComentarios ->
                    _comentarios.value = listaComentarios
                    _estadoUI.value = EstadoUI.Exito
                    _mensajeError.value = null
                }
            } catch (e: Exception) {
                _estadoUI.value = EstadoUI.Error
                _mensajeError.value = "Error al cargar comentarios: ${e.message}"
            }
        }
    }
    fun agregarComentario(reporteId: String, texto: String) {
        if (texto.isBlank()) {
            _mensajeError.value = "El comentario no puede estar vacío"
            return
        }

        viewModelScope.launch {
            _estadoUI.value = EstadoUI.Cargando
            try {
                val resultado = repositorioComentarios.agregarComentario(reporteId, texto)
                if (resultado.isSuccess) {
                    _mensajeError.value = null
                    // Los comentarios se actualizarán automáticamente por el flow
                } else {
                    _mensajeError.value = resultado.exceptionOrNull()?.message ?: "Error al agregar comentario"
                }
            } catch (e: Exception) {
                _mensajeError.value = "Error al agregar comentario: ${e.message}"
            } finally {
                _estadoUI.value = EstadoUI.Exito
            }
        }
    }
    fun eliminarComentario(
        reporteId: String,
        comentarioId: String,
        usuarioId: String,
        esAdmin: Boolean = false  // ✅ NUEVO PARÁMETRO PARA ADMIN
    ) {
        viewModelScope.launch {
            _estadoUI.value = EstadoUI.Cargando
            try {
                val resultado = repositorioComentarios.eliminarComentario(
                    reporteId,
                    comentarioId,
                    usuarioId,
                    esAdmin  // ✅ PASAR PARÁMETRO AL REPOSITORIO
                )
                if (resultado.isSuccess) {
                    _mensajeError.value = null
                } else {
                    _mensajeError.value = resultado.exceptionOrNull()?.message ?: "Error al eliminar comentario"
                }
            } catch (e: Exception) {
                _mensajeError.value = "Error al eliminar comentario: ${e.message}"
            } finally {
                _estadoUI.value = EstadoUI.Exito
            }
        }
    }
    fun editarComentario(reporteId: String, comentarioId: String, nuevoTexto: String, usuarioId: String) {
        if (nuevoTexto.isBlank()) {
            _mensajeError.value = "El comentario no puede estar vacío"
            return
        }

        viewModelScope.launch {
            _estadoUI.value = EstadoUI.Cargando
            try {
                val resultado = repositorioComentarios.editarComentario(reporteId, comentarioId, nuevoTexto, usuarioId)
                if (resultado.isSuccess) {
                    _mensajeError.value = null
                } else {
                    _mensajeError.value = resultado.exceptionOrNull()?.message ?: "Error al editar comentario"
                }
            } catch (e: Exception) {
                _mensajeError.value = "Error al editar comentario: ${e.message}"
            } finally {
                _estadoUI.value = EstadoUI.Exito
            }
        }
    }
    fun limpiarError() {
        _mensajeError.value = null
    }

    sealed class EstadoUI {
        object Inicial : EstadoUI()
        object Cargando : EstadoUI()
        object Exito : EstadoUI()
        object Error : EstadoUI()
    }
}