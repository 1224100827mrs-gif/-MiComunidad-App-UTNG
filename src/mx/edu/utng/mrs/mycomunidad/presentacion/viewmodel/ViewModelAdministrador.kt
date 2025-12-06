package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Usuario
import mx.edu.utng.mrs.mycomunidad.datos.modelo.RolUsuario
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioReportes
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioUsuarios
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioAutenticacion
import mx.edu.utng.mrs.mycomunidad.servicios.ServicioNotificacionesFirestore
import android.util.Log
import javax.inject.Inject

@HiltViewModel
class ViewModelAdministrador @Inject constructor(
    private val repositorioReportes: RepositorioReportes,
    private val repositorioUsuarios: RepositorioUsuarios,
    private val repositorioAutenticacion: RepositorioAutenticacion,
    private val servicioNotificaciones: ServicioNotificacionesFirestore
) : ViewModel() {

    private val _reportesPendientes = MutableStateFlow<List<Reporte>>(emptyList())
    val reportesPendientes: StateFlow<List<Reporte>> = _reportesPendientes.asStateFlow()

    private val _usuarios = MutableStateFlow<List<Usuario>>(emptyList())
    val usuarios: StateFlow<List<Usuario>> = _usuarios.asStateFlow()

    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando.asStateFlow()

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    private val _totalUsuarios = MutableStateFlow(0)
    val totalUsuarios: StateFlow<Int> = _totalUsuarios.asStateFlow()

    private val _reportesResueltos = MutableStateFlow(0)
    val reportesResueltos: StateFlow<Int> = _reportesResueltos.asStateFlow()

    private val _reportesUrgentes = MutableStateFlow(0)
    val reportesUrgentes: StateFlow<Int> = _reportesUrgentes.asStateFlow()

    private val _conteoPorPrioridad = MutableStateFlow<Map<String, Int>>(emptyMap())
    val conteoPorPrioridad: StateFlow<Map<String, Int>> = _conteoPorPrioridad.asStateFlow()

    private val _reportesAprobados = MutableStateFlow<List<Reporte>>(emptyList())
    val reportesAprobados: StateFlow<List<Reporte>> = _reportesAprobados.asStateFlow()

    private val _usuarioAdministrador = MutableStateFlow<Usuario?>(null)
    val usuarioAdministrador: StateFlow<Usuario?> = _usuarioAdministrador.asStateFlow()

    private val _mensajeExito = MutableStateFlow<String?>(null)
    val mensajeExito: StateFlow<String?> = _mensajeExito.asStateFlow()

    init {
        Log.d("ViewModelAdministrador", "ViewModelAdministrador inicializado")
        cargarDatosCompletos()
    }

    fun cargarDatosCompletos() {
        viewModelScope.launch {
            _estaCargando.value = true
            try {
                cargarYProcesarReportes()
                cargarUsuarios()
                cargarPerfilAdministrador()
            } catch (e: Exception) {
                _mensajeError.value = "Error al cargar datos: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun cargarUsuarios() {
        viewModelScope.launch {
            _estaCargando.value = true
            try {
                repositorioUsuarios.obtenerTodosLosUsuarios().collect { usuariosList ->
                    _usuarios.value = usuariosList
                    _totalUsuarios.value = usuariosList.size
                }
            } catch (e: Exception) {
                _mensajeError.value = "Error al cargar usuarios: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun eliminarUsuario(usuarioId: String) {
        viewModelScope.launch {
            _estaCargando.value = true
            try {
                val resultado = repositorioUsuarios.eliminarUsuario(usuarioId)
                if (resultado.isSuccess) {
                    cargarUsuarios()
                    _mensajeExito.value = "Usuario eliminado correctamente"
                } else {
                    _mensajeError.value = "Error al eliminar usuario"
                }
            } catch (e: Exception) {
                _mensajeError.value = "Error al eliminar usuario: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun actualizarPerfilAdministrador(nombre: String, email: String) {
        viewModelScope.launch {
            _estaCargando.value = true
            try {
                val usuarioActual = repositorioAutenticacion.obtenerUsuarioActual()
                usuarioActual?.let { usuario ->
                    val resultado = repositorioUsuarios.actualizarPerfilUsuario(usuario.id, nombre, email)
                    if (resultado.isSuccess) {
                        cargarPerfilAdministrador()
                        _mensajeExito.value = "Perfil actualizado correctamente"
                    } else {
                        _mensajeError.value = "Error al actualizar perfil"
                    }
                }
            } catch (e: Exception) {
                _mensajeError.value = "Error al actualizar perfil: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun cargarPerfilAdministrador() {
        viewModelScope.launch {
            _estaCargando.value = true
            try {
                val usuarioActual = repositorioAutenticacion.obtenerUsuarioActual()
                usuarioActual?.let { usuario ->
                    val usuarioCompleto = repositorioUsuarios.obtenerUsuarioPorId(usuario.id)
                    _usuarioAdministrador.value = usuarioCompleto
                }
            } catch (e: Exception) {
                _mensajeError.value = "Error al cargar perfil: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }

    private suspend fun cargarYProcesarReportes() {
        try {
            val todosLosReportes = repositorioReportes.obtenerTodosLosReportes()
            _reportesPendientes.value = todosLosReportes.filter { it.estado == EstadoReporte.PENDIENTE }
            _reportesResueltos.value = todosLosReportes.count { it.estado == EstadoReporte.APROBADO }
            _reportesUrgentes.value = todosLosReportes.count { it.gravedad == "Urgente" }

            val conteo = mutableMapOf<String, Int>()
            listOf("Baja", "Media", "Alta", "Urgente").forEach { prioridad ->
                conteo[prioridad] = todosLosReportes.count { it.gravedad == prioridad }
            }
            _conteoPorPrioridad.value = conteo
            _reportesAprobados.value = todosLosReportes.filter { it.estado == EstadoReporte.APROBADO }
        } catch (e: Exception) {
            _mensajeError.value = "Error al cargar reportes: ${e.message}"
        }
    }

    fun aprobarReporte(reporteId: String) {
        viewModelScope.launch {
            _estaCargando.value = true
            try {
                val reporte = obtenerReportePorId(reporteId)
                if (reporte != null) {
                    val resultado = repositorioReportes.actualizarEstadoReporte(reporte.id, EstadoReporte.APROBADO)
                    if (resultado.isSuccess) {
                        val notificacionEnviada = servicioNotificaciones.enviarNotificacionReporteAprobado(
                            usuarioId = reporte.usuarioId,
                            tituloReporte = reporte.titulo
                        )
                        _mensajeExito.value = if (notificacionEnviada) {
                            "Reporte aprobado y notificación enviada"
                        } else {
                            "Reporte aprobado (error en notificación)"
                        }
                        cargarDatosCompletos()
                    }
                }
            } catch (e: Exception) {
                _mensajeError.value = "Error al aprobar reporte: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun rechazarReporte(reporteId: String) {
        viewModelScope.launch {
            _estaCargando.value = true
            try {
                val reporte = obtenerReportePorId(reporteId)
                if (reporte != null) {
                    val resultado = repositorioReportes.actualizarEstadoReporte(reporte.id, EstadoReporte.RECHAZADO)
                    if (resultado.isSuccess) {
                        val notificacionEnviada = servicioNotificaciones.enviarNotificacionReporteRechazado(
                            usuarioId = reporte.usuarioId,
                            tituloReporte = reporte.titulo,
                            motivo = "Reporte no cumple con los requisitos"
                        )
                        _mensajeExito.value = if (notificacionEnviada) {
                            "Reporte rechazado y notificación enviada"
                        } else {
                            "Reporte rechazado (error en notificación)"
                        }
                        cargarDatosCompletos()
                    }
                }
            } catch (e: Exception) {
                _mensajeError.value = "Error al rechazar reporte: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun cargarReportesPendientes() {
        viewModelScope.launch {
            _estaCargando.value = true
            try {
                val todosLosReportes = repositorioReportes.obtenerTodosLosReportes()
                _reportesPendientes.value = todosLosReportes.filter { it.estado == EstadoReporte.PENDIENTE }
            } catch (e: Exception) {
                _mensajeError.value = "Error al cargar reportes pendientes: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun buscarUsuarios(query: String) {
        viewModelScope.launch {
            try {
                val usuariosFiltrados = if (query.isBlank()) {
                    _usuarios.value
                } else {
                    _usuarios.value.filter {
                        it.nombre.contains(query, ignoreCase = true) ||
                                it.email.contains(query, ignoreCase = true)
                    }
                }
                _usuarios.value = usuariosFiltrados
            } catch (e: Exception) {
                _mensajeError.value = "Error al buscar usuarios: ${e.message}"
            }
        }
    }

    fun actualizarRolUsuario(usuarioId: String, nuevoRol: RolUsuario) {
        viewModelScope.launch {
            _estaCargando.value = true
            try {
                val resultado = repositorioUsuarios.actualizarRolUsuario(usuarioId, nuevoRol)
                if (resultado.isSuccess) {
                    cargarUsuarios()
                    _mensajeExito.value = "Rol actualizado correctamente"
                } else {
                    _mensajeError.value = "Error al actualizar rol"
                }
            } catch (e: Exception) {
                _mensajeError.value = "Error al actualizar rol: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun obtenerReportePorId(reporteId: String): Reporte? {
        return _reportesPendientes.value.find { it.id == reporteId }
            ?: _reportesAprobados.value.find { it.id == reporteId }
    }

    fun limpiarError() {
        _mensajeError.value = null
    }

    fun limpiarMensajeExito() {
        _mensajeExito.value = null
    }
    fun probarNotificacionSegura() {
        viewModelScope.launch {
            _estaCargando.value = true
            try {
                // Obtener el usuario actual (administrador)
                val usuarioActual = repositorioAutenticacion.obtenerUsuarioActual()

                if (usuarioActual != null) {
                    // Enviar notificación de prueba al propio administrador
                    val notificacionEnviada = servicioNotificaciones.enviarNotificacionReporteAprobado(
                        usuarioId = usuarioActual.id,
                        tituloReporte = "Notificación de prueba"
                    )

                    if (notificacionEnviada) {
                        _mensajeExito.value = "✅ Notificación de prueba enviada correctamente"
                    } else {
                        _mensajeError.value = "❌ Error al enviar notificación de prueba"
                    }
                } else {
                    _mensajeError.value = "❌ No se pudo obtener el usuario actual"
                }
            } catch (e: Exception) {
                _mensajeError.value = "❌ Error al probar notificación: ${e.message}"
            } finally {
                _estaCargando.value = false
            }
        }
    }
}
