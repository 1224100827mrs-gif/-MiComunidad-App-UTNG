package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.modelo.RolUsuario
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Usuario
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioAutenticacion
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioUsuarios
import mx.edu.utng.mrs.mycomunidad.utilidades.AlmacenamientoSeguro
import javax.inject.Inject

@HiltViewModel
class ViewModelPerfil @Inject constructor(
    private val repositorioUsuarios: RepositorioUsuarios,
    private val repositorioAutenticacion: RepositorioAutenticacion,
    private val almacenamientoSeguro: AlmacenamientoSeguro
) : ViewModel() {

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _estadisticas = MutableStateFlow<Map<String, Int>>(emptyMap())
    val estadisticas: StateFlow<Map<String, Int>> = _estadisticas.asStateFlow()

    private val _mensajeExito = MutableStateFlow<String?>(null)
    val mensajeExito: StateFlow<String?> = _mensajeExito.asStateFlow()

    init {
        cargarPerfil()
    }

    fun cargarPerfil() {
        viewModelScope.launch {
            _estaCargando.value = true
            try {
                var usuarioActual = almacenamientoSeguro.obtenerUsuarioActual()
                if (usuarioActual == null) {
                    usuarioActual = repositorioAutenticacion.obtenerUsuarioActual()
                    usuarioActual?.let {
                        almacenamientoSeguro.guardarSesionUsuario(it)
                    }
                }
                if (usuarioActual != null) {
                    _usuario.value = usuarioActual
                    cargarEstadisticasUsuario(usuarioActual.id)
                    _error.value = null
                } else {
                    _error.value = "No se pudo cargar la información del usuario"
                }
            } catch (e: Exception) {
                _error.value = "Error al cargar perfil: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun actualizarPerfil(nombre: String, email: String) {
        viewModelScope.launch {
            _estaCargando.value = true
            _mensajeExito.value = null
            _error.value = null
            try {
                val usuarioActual = _usuario.value
                if (usuarioActual == null) {
                    _error.value = "No hay información de usuario cargada"
                    return@launch
                }
                if (nombre.isBlank()) {
                    _error.value = "El nombre no puede estar vacío"
                    return@launch
                }
                if (email.isBlank() || !email.contains("@")) {
                    _error.value = "Email no válido"
                    return@launch
                }
                val resultado = repositorioUsuarios.actualizarUsuario(
                    usuarioId = usuarioActual.id,
                    nombre = nombre,
                    email = email
                )
                if (resultado.isSuccess) {
                    val usuarioActualizado = usuarioActual.copy(nombre = nombre, email = email)
                    almacenamientoSeguro.guardarSesionUsuario(usuarioActualizado)
                    _usuario.value = usuarioActualizado
                    _mensajeExito.value = "Perfil actualizado correctamente"
                    _error.value = null
                } else {
                    _error.value = "Error al actualizar perfil: ${resultado.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _error.value = "Error al actualizar perfil: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun actualizarImagenPerfil(imagenUrl: String) {
        viewModelScope.launch {
            _estaCargando.value = true
            _mensajeExito.value = null
            _error.value = null
            try {
                val usuarioActual = _usuario.value
                if (usuarioActual == null) {
                    _error.value = "No hay información de usuario cargada"
                    return@launch
                }
                val resultado = repositorioUsuarios.actualizarImagenPerfil(
                    usuarioId = usuarioActual.id,
                    imagenUrl = imagenUrl
                )
                if (resultado.isSuccess) {
                    val usuarioActualizado = usuarioActual.copy(imagenPerfil = imagenUrl)
                    almacenamientoSeguro.guardarSesionUsuario(usuarioActualizado)
                    _usuario.value = usuarioActualizado
                    _mensajeExito.value = "Imagen de perfil actualizada correctamente"
                    _error.value = null
                } else {
                    _error.value = "Error al actualizar imagen: ${resultado.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _error.value = "Error al actualizar imagen: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun cambiarContrasena(contrasenaActual: String, nuevaContrasena: String) {
        viewModelScope.launch {
            _estaCargando.value = true
            _mensajeExito.value = null
            _error.value = null
            try {
                val usuarioActual = _usuario.value
                if (usuarioActual == null) {
                    _error.value = "No hay información de usuario cargada"
                    return@launch
                }
                if (nuevaContrasena.length < 6) {
                    _error.value = "La nueva contraseña debe tener al menos 6 caracteres"
                    return@launch
                }
                val resultado = repositorioUsuarios.cambiarContrasena(
                    usuarioId = usuarioActual.id,
                    nuevaContrasena = nuevaContrasena
                )
                if (resultado.isSuccess) {
                    _mensajeExito.value = "Contraseña actualizada correctamente"
                    _error.value = null
                } else {
                    _error.value = "Error al cambiar contraseña: ${resultado.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _error.value = "Error al cambiar contraseña: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun actualizarPerfilComoAdmin(usuarioId: String, nombre: String, email: String, rol: RolUsuario) {
        viewModelScope.launch {
            _estaCargando.value = true
            _mensajeExito.value = null
            _error.value = null
            try {
                val adminActual = _usuario.value
                if (adminActual?.rol != RolUsuario.ADMINISTRADOR) {
                    _error.value = "No tienes permisos de administrador"
                    return@launch
                }
                if (nombre.isBlank()) {
                    _error.value = "El nombre no puede estar vacío"
                    return@launch
                }
                if (email.isBlank() || !email.contains("@")) {
                    _error.value = "Email no válido"
                    return@launch
                }
                val resultadoActualizar = repositorioUsuarios.actualizarUsuario(
                    usuarioId = usuarioId,
                    nombre = nombre,
                    email = email
                )
                if (resultadoActualizar.isSuccess) {
                    val resultadoRol = repositorioUsuarios.actualizarRolUsuario(usuarioId, rol)
                    if (resultadoRol.isSuccess) {
                        _mensajeExito.value = "Perfil actualizado correctamente como administrador"
                        _error.value = null
                        if (usuarioId == adminActual.id) {
                            val adminActualizado = adminActual.copy(nombre = nombre, email = email, rol = rol)
                            almacenamientoSeguro.guardarSesionUsuario(adminActualizado)
                            _usuario.value = adminActualizado
                        }
                    } else {
                        _error.value = "Perfil actualizado pero error al cambiar rol: ${resultadoRol.exceptionOrNull()?.message}"
                    }
                } else {
                    _error.value = "Error al actualizar perfil: ${resultadoActualizar.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _error.value = "Error al actualizar perfil: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }

    // ============== FUNCIÓN PARA ELIMINACIÓN POR EMAIL ==============

    fun enviarEmailEliminacion(context: Context): Boolean {
        val usuarioActual = _usuario.value
        val email = usuarioActual?.email

        if (email.isNullOrEmpty()) {
            _error.value = "No se pudo obtener el email para eliminación"
            return false
        }

        try {
            // Correo para solicitar eliminación de cuenta
            val subject = "Solicitud de Eliminación de Cuenta - Mi Comunidad App"
            val body = """
                Hola equipo de soporte,
                
                Solicito la eliminación de mi cuenta en la aplicación Mi Comunidad.
                
                Información de mi cuenta:
                • Email: $email
                • Nombre: ${usuarioActual?.nombre ?: "No disponible"}
                • ID de usuario: ${usuarioActual?.id ?: "No disponible"}
                
                Por favor, procedan con la eliminación de todos mis datos personales 
                de acuerdo con las políticas de privacidad.
                
                Atentamente,
                ${usuarioActual?.nombre ?: "Usuario"}
                
                ---
                Este es un correo automático generado desde la aplicación Mi Comunidad.
            """.trimIndent()

            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:1224100827.mrs@gmail.com")
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
                putExtra(Intent.EXTRA_EMAIL, arrayOf("1224100827.mrs@gmail.com"))
            }

            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                return true
            } else {
                _error.value = "No se encontró una aplicación de email en tu dispositivo. Por favor, envía un correo manualmente a: 1224100827.mrs@gmail.com"
                return false
            }
        } catch (e: Exception) {
            _error.value = "Error al abrir el email: ${e.message}"
            return false
        }
    }

    fun obtenerEmailSoporte(): String {
        return "1224100827.mrs@gmail.com"
    }

    private suspend fun cargarEstadisticasUsuario(usuarioId: String) {
        try {
            val stats = repositorioUsuarios.obtenerEstadisticasUsuario(usuarioId)
            _estadisticas.value = stats
        } catch (e: Exception) {
            _estadisticas.value = emptyMap()
        }
    }

    fun limpiarError() {
        _error.value = null
    }

    fun limpiarMensajeExito() {
        _mensajeExito.value = null
    }

    fun recargarPerfil() {
        cargarPerfil()
    }

    fun esAdministrador(): Boolean {
        return _usuario.value?.rol == RolUsuario.ADMINISTRADOR
    }

    fun obtenerUsuarioId(): String? {
        return _usuario.value?.id
    }
}