package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Notificacion
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioAutenticacion
import mx.edu.utng.mrs.mycomunidad.servicios.ServicioNotificacionesFirestore
import javax.inject.Inject

@HiltViewModel
class ViewModelNotificaciones @Inject constructor(
    private val servicioNotificaciones: ServicioNotificacionesFirestore,
    private val repositorioAutenticacion: RepositorioAutenticacion
) : ViewModel() {

    private val _notificaciones = MutableStateFlow<List<Notificacion>>(emptyList())
    val notificaciones: StateFlow<List<Notificacion>> = _notificaciones.asStateFlow()

    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando.asStateFlow()

    fun cargarNotificaciones() {
        viewModelScope.launch {
            _estaCargando.value = true
            try {
                val usuarioActual = repositorioAutenticacion.obtenerUsuarioActual()
                usuarioActual?.let { usuario ->
                    val notifs = servicioNotificaciones.obtenerNotificacionesUsuario(usuario.id)
                    _notificaciones.value = notifs
                }
            } catch (e: Exception) {
                // Manejar error silenciosamente
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun marcarComoLeida(notificacionId: String) {
        viewModelScope.launch {
            try {
                servicioNotificaciones.marcarNotificacionLeida(notificacionId)
                cargarNotificaciones()
            } catch (e: Exception) {
                // Manejar error
            }
        }
    }
}