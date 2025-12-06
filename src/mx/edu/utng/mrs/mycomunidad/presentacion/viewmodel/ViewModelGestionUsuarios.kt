package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.modelo.RolUsuario
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Usuario
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioUsuarios
import javax.inject.Inject

@HiltViewModel
class ViewModelGestionUsuarios @Inject constructor(
    private val repositorioUsuarios: RepositorioUsuarios
) : ViewModel() {

    private val _todosLosUsuarios = MutableStateFlow<List<Usuario>>(emptyList())
    val todosLosUsuarios: StateFlow<List<Usuario>> = _todosLosUsuarios

    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    init {
        cargarTodosLosUsuarios()
    }

    fun cargarTodosLosUsuarios() {
        _estaCargando.value = true
        viewModelScope.launch {
            try {
                // ✅ CORREGIDO: Usar .collect() en el Flow
                repositorioUsuarios.obtenerTodosLosUsuarios().collect { usuarios ->
                    _todosLosUsuarios.value = usuarios
                    _estaCargando.value = false
                }
            } catch (e: Exception) {
                _mensaje.value = "Error al cargar usuarios: ${e.message}"
                _estaCargando.value = false
            }
        }
    }

    fun actualizarRolUsuario(usuarioId: String, nuevoRol: RolUsuario) {
        viewModelScope.launch {
            try {
                val resultado = repositorioUsuarios.actualizarRolUsuario(usuarioId, nuevoRol)
                if (resultado.isSuccess) {
                    _mensaje.value = "Rol actualizado exitosamente"
                    // No necesitas recargar manualmente porque el Flow se actualizará automáticamente
                } else {
                    _mensaje.value = "Error al actualizar el rol"
                }
            } catch (e: Exception) {
                _mensaje.value = "Error: ${e.message}"
            }
        }
    }

    fun eliminarUsuario(usuarioId: String) {
        viewModelScope.launch {
            try {
                val resultado = repositorioUsuarios.eliminarUsuario(usuarioId)
                if (resultado.isSuccess) {
                    _mensaje.value = "Usuario eliminado exitosamente"
                    // No necesitas recargar manualmente porque el Flow se actualizará automáticamente
                } else {
                    _mensaje.value = "Error al eliminar usuario"
                }
            } catch (e: Exception) {
                _mensaje.value = "Error: ${e.message}"
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}