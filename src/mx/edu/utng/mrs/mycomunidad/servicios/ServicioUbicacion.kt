package mx.edu.utng.mrs.mycomunidad.servicios

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import mx.edu.utng.mrs.mycomunidad.R
import javax.inject.Inject

@AndroidEntryPoint
class ServicioUbicacion : Service() {

    @Inject
    lateinit var administradorNotificaciones: AdministradorNotificaciones

    private val binder = LocalBinder()
    private lateinit var clienteUbicacion: FusedLocationProviderClient
    private lateinit var solicitudUbicacion: LocationRequest
    private lateinit var callbackUbicacion: LocationCallback

    private val _ubicacionActual = MutableStateFlow<Location?>(null)
    val ubicacionActual: StateFlow<Location?> = _ubicacionActual

    private val _estaMonitoreando = MutableStateFlow(false)
    val estaMonitoreando: StateFlow<Boolean> = _estaMonitoreando

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    inner class LocalBinder : Binder() {
        fun getService(): ServicioUbicacion = this@ServicioUbicacion
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        inicializarServicioUbicacion()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACCION_INICIAR -> iniciarMonitoreoUbicacion()
            ACCION_DETENER -> detenerMonitoreoUbicacion()
        }
        return START_STICKY
    }

    private fun inicializarServicioUbicacion() {
        clienteUbicacion = LocationServices.getFusedLocationProviderClient(this)

        solicitudUbicacion = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                10000L // Intervalo de 10 segundos
            ).apply {
                setMinUpdateIntervalMillis(5000L) // Intervalo mínimo de 5 segundos
                setMaxUpdateDelayMillis(15000L) // Máximo retraso de 15 segundos
                setWaitForAccurateLocation(true)
            }.build()
        } else {
            LocationRequest.create().apply {
                priority = LocationRequest.PRIORITY_HIGH_ACCURACY
                interval = 10000L
                fastestInterval = 5000L
                maxWaitTime = 15000L
            }
        }

        callbackUbicacion = object : LocationCallback() {
            override fun onLocationResult(resultadoUbicacion: LocationResult) {
                super.onLocationResult(resultadoUbicacion)
                resultadoUbicacion.lastLocation?.let { ubicacion ->
                    _ubicacionActual.value = ubicacion
                    // Aquí puedes guardar la ubicación o enviarla a tu backend
                    manejarNuevaUbicacion(ubicacion)
                }
            }

            override fun onLocationAvailability(disponibilidadUbicacion: LocationAvailability) {
                super.onLocationAvailability(disponibilidadUbicacion)
                if (!disponibilidadUbicacion.isLocationAvailable) {
                    _error.value = "La ubicación no está disponible"
                } else {
                    _error.value = null
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun iniciarMonitoreoUbicacion() {
        if (tienePermisosUbicacion()) {
            try {
                clienteUbicacion.requestLocationUpdates(
                    solicitudUbicacion,
                    callbackUbicacion,
                    Looper.getMainLooper()
                )
                _estaMonitoreando.value = true
                _error.value = null
                iniciarNotificacionPrimerPlano()
            } catch (e: SecurityException) {
                _error.value = "Error de permisos: ${e.message}"
            } catch (e: Exception) {
                _error.value = "Error al iniciar monitoreo: ${e.message}"
            }
        } else {
            _error.value = "Permisos de ubicación no concedidos"
        }
    }

    fun detenerMonitoreoUbicacion() {
        try {
            clienteUbicacion.removeLocationUpdates(callbackUbicacion)
            _estaMonitoreando.value = false
            _ubicacionActual.value = null
            _error.value = null
            detenerNotificacionPrimerPlano()
            stopSelf()
        } catch (e: Exception) {
            _error.value = "Error al detener monitoreo: ${e.message}"
        }
    }

    private fun tienePermisosUbicacion(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun obtenerUbicacionActualUnaVez(): Task<Location> {
        return if (tienePermisosUbicacion()) {
            clienteUbicacion.lastLocation
        } else {
            Tasks.forException(SecurityException("Permisos de ubicación no concedidos"))
        }
    }

    private fun manejarNuevaUbicacion(ubicacion: Location) {
        // Aquí puedes implementar la lógica para:
        // - Guardar la ubicación en local
        // - Enviar a tu backend
        // - Actualizar la UI si es necesario
        // - Verificar geocercas, etc.

        // Ejemplo: Guardar última ubicación conocida
        // sharedPreferences.edit().putString("ultima_ubicacion", "${ubicacion.latitude},${ubicacion.longitude}").apply()
    }

    @SuppressLint("ForegroundServiceType")
    private fun iniciarNotificacionPrimerPlano() {
        crearCanalNotificacionServicio()

        val notification = NotificationCompat.Builder(this, CANAL_SERVICIO_UBICACION_ID)
            .setContentTitle("Mi Comunidad")
            .setContentText("Monitoreando ubicación para reportes...")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setSilent(true)
            .build()

        startForeground(NOTIFICACION_UBICACION_ID, notification)
    }

    private fun crearCanalNotificacionServicio() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_SERVICIO_UBICACION_ID,
                CANAL_SERVICIO_UBICACION_NOMBRE,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notificación del servicio de ubicación en primer plano"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(canal)
        }
    }

    private fun detenerNotificacionPrimerPlano() {
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    override fun onDestroy() {
        super.onDestroy()
        detenerMonitoreoUbicacion()
    }

    companion object {
        const val ACCION_INICIAR = "ACCION_INICIAR_MONITOREO"
        const val ACCION_DETENER = "ACCION_DETENER_MONITOREO"
        const val NOTIFICACION_UBICACION_ID = 1001
        const val CANAL_SERVICIO_UBICACION_ID = "canal_servicio_ubicacion"
        const val CANAL_SERVICIO_UBICACION_NOMBRE = "Servicio de Ubicación"

        fun iniciarServicio(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(
                    Intent(context, ServicioUbicacion::class.java).apply {
                        action = ACCION_INICIAR
                    }
                )
            } else {
                context.startService(
                    Intent(context, ServicioUbicacion::class.java).apply {
                        action = ACCION_INICIAR
                    }
                )
            }
        }

        fun detenerServicio(context: Context) {
            val intent = Intent(context, ServicioUbicacion::class.java).apply {
                action = ACCION_DETENER
            }
            context.startService(intent)
        }
    }
}