package mx.edu.utng.mrs.mycomunidad.servicios

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import mx.edu.utng.mrs.mycomunidad.MainActivity
import mx.edu.utng.mrs.mycomunidad.R
import javax.inject.Inject

@AndroidEntryPoint
class ServicioNotificaciones : FirebaseMessagingService() {

    @Inject
    lateinit var administradorNotificaciones: AdministradorNotificaciones

    companion object {
        private const val TAG = "ServicioNotificaciones"
        const val CANAL_NOTIFICACIONES_ID = "canal_mi_comunidad"
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "🔥 NUEVO TOKEN FCM: ${token.take(10)}...")

        // Guardar token en SharedPreferences como respaldo
        val sharedPref = getSharedPreferences("notificaciones", Context.MODE_PRIVATE)
        sharedPref.edit().putString("fcm_token", token).apply()

        Log.d(TAG, "✅ Token guardado en SharedPreferences")
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d(TAG, "📨 MENSAJE RECIBIDO de: ${remoteMessage.from}")

        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "📊 Datos del mensaje: ${remoteMessage.data}")
            manejarMensajeDeDatos(remoteMessage.data)
            return
        }

        remoteMessage.notification?.let { notificacion ->
            Log.d(TAG, "📢 Notificación directa")
            mostrarNotificacionSimple(
                titulo = notificacion.title ?: "Mi Comunidad",
                mensaje = notificacion.body ?: "Nueva notificación"
            )
        }
    }

    private fun manejarMensajeDeDatos(datos: Map<String, String>) {
        val tipo = datos["tipo"] ?: "general"
        val titulo = datos["titulo"] ?: "Mi Comunidad"
        val mensaje = datos["mensaje"] ?: "Nueva notificación"
        val reporteId = datos["reporteId"] ?: ""

        Log.d(TAG, "🎯 Tipo: $titulo - $mensaje")

        mostrarNotificacionCompleta(titulo, mensaje, tipo, reporteId)
    }

    private fun mostrarNotificacionSimple(titulo: String, mensaje: String) {
        crearCanalNotificaciones()

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationId = System.currentTimeMillis().toInt()

        val notification = NotificationCompat.Builder(this, CANAL_NOTIFICACIONES_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)

        Log.d(TAG, "✅ Notificación simple mostrada")
    }

    private fun mostrarNotificacionCompleta(titulo: String, mensaje: String, tipo: String, reporteId: String) {
        crearCanalNotificaciones()

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("desde_notificacion", true)
            putExtra("tipo_notificacion", tipo)
            putExtra("reporte_id", reporteId)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationId = System.currentTimeMillis().toInt()

        val notificationBuilder = NotificationCompat.Builder(this, CANAL_NOTIFICACIONES_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))

        when (tipo) {
            "nuevo_reporte" -> notificationBuilder.setColor(getColor(android.R.color.holo_blue_light))
            "reporte_aprobado" -> notificationBuilder.setColor(getColor(android.R.color.holo_green_light))
            "reporte_rechazado" -> notificationBuilder.setColor(getColor(android.R.color.holo_red_light))
            "nuevo_comentario" -> notificationBuilder.setColor(getColor(android.R.color.holo_orange_light))
        }

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notificationBuilder.build())

        Log.d(TAG, "✅ Notificación completa mostrada - ID: $notificationId")
    }

    private fun crearCanalNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CANAL_NOTIFICACIONES_ID,
                "Notificaciones Mi Comunidad",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones de reportes y actividades de la comunidad"
                enableLights(true)
                enableVibration(true)
                lightColor = android.graphics.Color.BLUE
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}