package mx.edu.utng.mrs.mycomunidad

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.fuente_datos.ServicioFirebase
import mx.edu.utng.mrs.mycomunidad.presentacion.navegacion.NavegacionPrincipal
import mx.edu.utng.mrs.mycomunidad.presentacion.tema.MyComunidadTheme
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelAutenticacion
import mx.edu.utng.mrs.mycomunidad.servicios.AdministradorNotificaciones
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModelAutenticacion: ViewModelAutenticacion by viewModels()

    @Inject
    lateinit var servicioFirebase: ServicioFirebase

    @Inject
    lateinit var administradorNotificaciones: AdministradorNotificaciones

    companion object {
        private const val TAG = "MainActivity"
        const val PERMISO_UBICACION_OTORGADO = "permiso_ubicacion_otorgado"
        const val PERMISO_NOTIFICACION_OTORGADO = "permiso_notificacion_otorgado"
    }

    // Permisos de ubicación
    private val permisosUbicacion = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_BACKGROUND_LOCATION
        )
    } else {
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }

    // Permisos de notificaciones (Android 13+)
    private val permisoNotificacion = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.POST_NOTIFICATIONS
    } else {
        null
    }

    // Launcher para permisos de ubicación
    private val requestLocationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        val todosConcedidos = permisos.values.all { it }
        if (todosConcedidos) {
            Log.d(TAG, "✅ Todos los permisos de ubicación concedidos")
            // Guardar en preferencias que los permisos fueron otorgados
            getSharedPreferences("permisos", MODE_PRIVATE)
                .edit()
                .putBoolean(PERMISO_UBICACION_OTORGADO, true)
                .apply()

            // Inicializar servicios que requieren ubicación
            inicializarServiciosUbicacion()
        } else {
            Log.w(TAG, "⚠️ Algunos permisos de ubicación fueron denegados: $permisos")
            mostrarDialogoPermisosUbicacion()
        }
    }

    // Launcher para permisos de notificaciones
    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Log.d(TAG, "✅ Permiso de notificaciones concedido")
            getSharedPreferences("permisos", MODE_PRIVATE)
                .edit()
                .putBoolean(PERMISO_NOTIFICACION_OTORGADO, true)
                .apply()

            // Inicializar notificaciones ahora que tenemos permisos
            inicializarSistemaNotificacionesCompleto()
        } else {
            Log.w(TAG, "⚠️ Permiso de notificaciones denegado")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        configurarFirebaseLogs()

        setContent {
            MyComunidadTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val coroutineScope = rememberCoroutineScope()

                    LaunchedEffect(Unit) {
                        // Inicializar servicios
                        servicioFirebase.probarConexionFirebase()
                        servicioFirebase.logEstadoFirebase()
                        viewModelAutenticacion.cargarUsuarioActual()
                        manejarNotificacionAlAbrir(intent)

                        // Verificar y solicitar permisos
                        coroutineScope.launch {
                            verificarYSolicitarPermisos()
                        }
                    }

                    NavegacionPrincipal(
                        navController = navController,
                        viewModelAutenticacion = viewModelAutenticacion
                    )
                }
            }
        }
    }

    private fun verificarYSolicitarPermisos() {
        Log.d(TAG, "🔍 Verificando permisos...")

        // 1. Verificar y solicitar permisos de notificaciones primero
        if (permisoNotificacion != null && !tienePermisoNotificaciones()) {
            Log.d(TAG, "📱 Permisos de notificación necesarios")
            solicitarPermisosNotificaciones()
        } else {
            Log.d(TAG, "📱 Permisos de notificación ya concedidos o no requeridos")
            // Inicializar notificaciones si ya tenemos permisos
            inicializarSistemaNotificacionesCompleto()
        }

        // 2. Verificar permisos de ubicación
        if (necesitaPermisosUbicacion()) {
            Log.d(TAG, "📍 Permisos de ubicación necesarios")
            solicitarPermisosUbicacion()
        } else {
            Log.d(TAG, "✅ Permisos de ubicación ya concedidos")
            inicializarServiciosUbicacion()
        }
    }

    private fun necesitaPermisosUbicacion(): Boolean {
        return permisosUbicacion.any { permiso ->
            ContextCompat.checkSelfPermission(this, permiso) != PackageManager.PERMISSION_GRANTED
        }
    }

    private fun tienePermisoNotificaciones(): Boolean {
        return permisoNotificacion?.let { permiso ->
            ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED
        } ?: true // Para Android <13, siempre retorna true
    }

    private fun solicitarPermisosUbicacion() {
        Log.d(TAG, "📍 Solicitando permisos de ubicación...")

        // Verificar si debemos mostrar una explicación
        val deberiaMostrarExplicacion = permisosUbicacion.any { permiso ->
            shouldShowRequestPermissionRationale(permiso)
        }

        if (deberiaMostrarExplicacion) {
            Log.d(TAG, "ℹ️ Mostrando explicación de permisos de ubicación")
            mostrarDialogoExplicacionUbicacion()
        } else {
            // Solicitar permisos directamente
            requestLocationPermissionLauncher.launch(permisosUbicacion)
        }
    }

    private fun solicitarPermisosNotificaciones() {
        Log.d(TAG, "🔔 Solicitando permisos de notificación...")

        if (permisoNotificacion != null) {
            val deberiaMostrarExplicacion = shouldShowRequestPermissionRationale(permisoNotificacion!!)

            if (deberiaMostrarExplicacion) {
                Log.d(TAG, "ℹ️ Mostrando explicación de permisos de notificación")
                mostrarDialogoExplicacionNotificacion()
            } else {
                requestNotificationPermissionLauncher.launch(permisoNotificacion!!)
            }
        }
    }

    private fun inicializarServiciosUbicacion() {
        Log.d(TAG, "🚀 Inicializando servicios de ubicación...")
        // Aquí puedes inicializar servicios que requieren ubicación
        // Por ejemplo: ServicioUbicacion.iniciarServicio(this)

        // Puedes agregar más servicios de ubicación aquí
        // Ejemplo: Geocoder inicialization, Location services, etc.
    }

    private fun inicializarSistemaNotificacionesCompleto() {
        Log.d(TAG, "🔔 Iniciando sistema de notificaciones")

        // Llamar al método existente en AdministradorNotificaciones
        administradorNotificaciones.inicializarSistemaNotificaciones(this)

        // Mostrar mensaje de éxito
        Log.d(TAG, "✅ Sistema de notificaciones inicializado correctamente")
    }

    private fun configurarFirebaseLogs() {
        try {
            FirebaseFirestore.setLoggingEnabled(true)
            val db = FirebaseFirestore.getInstance()
            db.collection("usuarios").limit(1).get()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d("FIREBASE_DEBUG", "Conexión Firestore exitosa")
                        Log.d("FIREBASE_DEBUG", "Documentos en 'usuarios': ${task.result?.size()}")
                    } else {
                        Log.e("FIREBASE_DEBUG", "Error Firestore: ${task.exception?.message}")
                    }
                }
            Log.d("FIREBASE_DEBUG", "Logs de Firestore habilitados")
        } catch (e: Exception) {
            Log.e("FIREBASE_DEBUG", "Error configurando Firebase: ${e.message}")
        }
    }

    private fun mostrarDialogoExplicacionUbicacion() {
        // Aquí puedes mostrar un diálogo o snackbar explicando por qué necesitas ubicación
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Permisos de Ubicación Necesarios")
            .setMessage("La aplicación necesita acceso a tu ubicación para:\n\n• Mostrar reportes cercanos\n• Permitirte crear reportes en tu ubicación actual\n• Filtrar reportes por proximidad\n• Mejorar la precisión de los reportes")
            .setPositiveButton("Entendido") { _, _ ->
                requestLocationPermissionLauncher.launch(permisosUbicacion)
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun mostrarDialogoExplicacionNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Permisos de Notificación")
                .setMessage("Permite las notificaciones para recibir:\n\n• Actualizaciones sobre tus reportes\n• Alertas importantes de la comunidad\n• Notificaciones de nuevos comentarios\n• Estado de tus reportes enviados")
                .setPositiveButton("Permitir") { _, _ ->
                    requestNotificationPermissionLauncher.launch(permisoNotificacion!!)
                }
                .setNegativeButton("Ahora no") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }
    }

    private fun mostrarDialogoPermisosUbicacion() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Permisos de Ubicación Requeridos")
            .setMessage("Para usar todas las funciones de la app, necesitas conceder permisos de ubicación.\n\nPuedes activarlos en:\nConfiguración > Aplicaciones > MyComunidad > Permisos > Ubicación")
            .setPositiveButton("Ir a Configuración") { _, _ ->
                val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                intent.data = android.net.Uri.fromParts("package", packageName, null)
                startActivity(intent)
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .setNeutralButton("Usar sin ubicación") { dialog, _ ->
                dialog.dismiss()
                // El usuario puede continuar sin permisos de ubicación
                Log.d(TAG, "Usuario eligió continuar sin permisos de ubicación")
            }
            .show()
    }

    private fun manejarNotificacionAlAbrir(intent: Intent) {
        val desdeNotificacion = intent.getBooleanExtra("desde_notificacion", false)
        val tipoNotificacion = intent.getStringExtra("tipo_notificacion")
        val reporteId = intent.getStringExtra("reporte_id")
        val titulo = intent.getStringExtra("titulo")
        val mensaje = intent.getStringExtra("mensaje")

        if (desdeNotificacion) {
            Log.d(TAG, "📱 App abierta desde notificación: tipo=$tipoNotificacion, reporteId=$reporteId, titulo=$titulo, mensaje=$mensaje")
            if (!reporteId.isNullOrEmpty()) {
                Log.d(TAG, "🚀 Intentando navegar al reporte: $reporteId")
                // Aquí puedes navegar a la pantalla de detalles del reporte
                // navController.navigate("detalle_reporte/$reporteId")
            }
        } else {
            intent.extras?.let { extras ->
                if (extras.containsKey("google.message_id") || extras.containsKey("gcm.message_id")) {
                    val tipo = extras.getString("tipo")
                    val tituloFcm = extras.getString("titulo")
                    val mensajeFcm = extras.getString("mensaje")
                    val reporteIdFcm = extras.getString("reporteId")
                    Log.d(TAG, "📨 Datos FCM: tipo=$tipo, titulo=$tituloFcm, mensaje=$mensajeFcm, reporteId=$reporteIdFcm")
                }
            }
        }

        intent.action?.let { action -> Log.d(TAG, "Action del intent: $action") }
    }

    // Métodos públicos para uso desde otras partes de la app
    fun probarNotificacionManual() {
        administradorNotificaciones.probarNotificacionLocal(this)
    }

    fun verificarPermisosUbicacionEnTiempoReal(): Boolean {
        return !necesitaPermisosUbicacion()
    }

    fun solicitarPermisosUbicacionManual() {
        solicitarPermisosUbicacion()
    }

    fun verificarPermisosNotificacionesEnTiempoReal(): Boolean {
        return tienePermisoNotificaciones()
    }

    fun solicitarPermisosNotificacionesManual() {
        solicitarPermisosNotificaciones()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let { manejarNotificacionAlAbrir(it) }
    }

    override fun onResume() {
        super.onResume()
        servicioFirebase.verificarEstadoFirebase()

        // Re-verificar permisos cuando la app vuelve al frente
        if (necesitaPermisosUbicacion()) {
            Log.d(TAG, "📍 Re-verificando permisos de ubicación en onResume")
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "🚀 MainActivity iniciada")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "⏸️ MainActivity en segundo plano")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "❌ MainActivity destruida")
    }

    // Función para mostrar notificación desde cualquier lugar
    fun mostrarNotificacion(
        titulo: String,
        mensaje: String,
        tipo: String = "general",
        reporteId: String = ""
    ) {
        administradorNotificaciones.mostrarNotificacion(
            context = this,
            titulo = titulo,
            mensaje = mensaje,
            tipo = tipo,
            reporteId = reporteId
        )
    }
}