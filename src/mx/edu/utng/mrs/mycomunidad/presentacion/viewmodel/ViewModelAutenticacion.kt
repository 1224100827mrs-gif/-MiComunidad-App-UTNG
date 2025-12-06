package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Usuario
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioAutenticacion
import mx.edu.utng.mrs.mycomunidad.utilidades.AlmacenamientoSeguro
import javax.inject.Inject

@HiltViewModel
class ViewModelAutenticacion @Inject constructor(
    private val repositorioAutenticacion: RepositorioAutenticacion,
    private val almacenamientoSeguro: AlmacenamientoSeguro
) : ViewModel() {

    private val _estadoUI = MutableStateFlow<EstadoAutenticacion>(EstadoAutenticacion.Inactivo)
    val estadoUI: StateFlow<EstadoAutenticacion> = _estadoUI.asStateFlow()

    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    private val _haySesionActiva = MutableStateFlow(almacenamientoSeguro.haySesionActiva())
    val haySesionActiva: StateFlow<Boolean> = _haySesionActiva.asStateFlow()

    init {
        cargarUsuarioActual()
    }
    fun registrarUsuario(nombre: String, email: String, contrasena: String) {
        viewModelScope.launch {
            _estadoUI.value = EstadoAutenticacion.Cargando
            try {
                val resultado = repositorioAutenticacion.registrarUsuario(nombre, email, contrasena)
                if (resultado.isSuccess) {
                    val usuario = resultado.getOrThrow()
                    almacenamientoSeguro.guardarSesionUsuario(usuario)
                    _usuarioActual.value = usuario
                    _haySesionActiva.value = true
                    _estadoUI.value = EstadoAutenticacion.Exito(usuario)
                } else {
                    _estadoUI.value = EstadoAutenticacion.Error(
                        resultado.exceptionOrNull()?.message ?: "Error desconocido en el registro"
                    )
                }
            } catch (e: Exception) {
                _estadoUI.value = EstadoAutenticacion.Error(
                    e.message ?: "Error al registrar usuario"
                )
            }
        }
    }
    fun iniciarSesion(email: String, contrasena: String) {
        viewModelScope.launch {
            _estadoUI.value = EstadoAutenticacion.Cargando
            try {
                val resultado = repositorioAutenticacion.iniciarSesion(email, contrasena)
                if (resultado.isSuccess) {
                    val usuario = resultado.getOrThrow()
                    almacenamientoSeguro.guardarSesionUsuario(usuario)
                    _usuarioActual.value = usuario
                    _haySesionActiva.value = true
                    _estadoUI.value = EstadoAutenticacion.Exito(usuario)
                } else {
                    _estadoUI.value = EstadoAutenticacion.Error(
                        resultado.exceptionOrNull()?.message ?: "Error desconocido"
                    )
                }
            } catch (e: Exception) {
                _estadoUI.value = EstadoAutenticacion.Error(e.message ?: "Error al iniciar sesión")
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            _estadoUI.value = EstadoAutenticacion.Cargando
            try {
                repositorioAutenticacion.cerrarSesion()
                almacenamientoSeguro.limpiarSesion()
                _usuarioActual.value = null
                _haySesionActiva.value = false
                _estadoUI.value = EstadoAutenticacion.Inactivo
            } catch (e: Exception) {
                _estadoUI.value = EstadoAutenticacion.Error("Error al cerrar sesión")
            }
        }
    }

     fun cargarUsuarioActual() {
        viewModelScope.launch {
            val usuarioAlmacenado = almacenamientoSeguro.obtenerUsuarioActual()
            if (usuarioAlmacenado != null) {
                _usuarioActual.value = usuarioAlmacenado
                _haySesionActiva.value = true
            } else {
                val usuarioFirebase = repositorioAutenticacion.obtenerUsuarioActual()
                if (usuarioFirebase != null) {
                    almacenamientoSeguro.guardarSesionUsuario(usuarioFirebase)
                    _usuarioActual.value = usuarioFirebase
                    _haySesionActiva.value = true
                }
            }
        }
    }
}

sealed class EstadoAutenticacion {
    object Inactivo : EstadoAutenticacion()
    object Cargando : EstadoAutenticacion()
    data class Exito(val usuario: Usuario) : EstadoAutenticacion()
    data class Error(val mensaje: String) : EstadoAutenticacion()
}