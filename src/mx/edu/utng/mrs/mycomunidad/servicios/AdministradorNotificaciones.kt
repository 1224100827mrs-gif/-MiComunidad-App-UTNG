package mx.edu.utng.mrs.mycomunidad.servicios

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessaging
import mx.edu.utng.mrs.mycomunidad.MainActivity
import mx.edu.utng.mrs.mycomunidad.R
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdministradorNotificaciones @Inject constructor() {

    companion object {
        private const val TAG = "AdminNotificaciones"
        const val CANAL_NOTIFICACIONES_ID = "canal_mi_comunidad"
    }

    fun inicializarSistemaNotificaciones(context: Context) {
        Log.d(TAG, "🚀 INICIALIZANDO SISTEMA DE NOTIFICACIONES")
        crearCanalNotificaciones(context)

        obtenerTokenFCM()

        suscribirATemasBasicos()

        android.os.Handler(context.mainLooper).postDelayed({
            probarNotificacionLocal(context)
        }, 5000)
    }

    private fun obtenerTokenFCM() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                Log.d(TAG, "✅ TOKEN FCM OBTENIDO: ${token?.take(15)}...")
            } else {
                Log.e(TAG, "❌ ERROR OBTENIENDO TOKEN: ${task.exception}")
            }
        }
    }

    private fun suscribirATemasBasicos() {
        val temas = listOf("todos", "usuarios")

        temas.forEach { tema ->
            FirebaseMessaging.getInstance().subscribeToTopic(tema)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d(TAG, "✅ Suscrito al tema: $tema")
                    } else {
                        Log.e(TAG, "❌ Error suscribiendo a $tema: ${task.exception}")
                    }
                }
        }
    }

    fun probarNotificacionLocal(context: Context) {
        Log.d(TAG, "🧪 ENVIANDO NOTIFICACIÓN DE PRUEBA...")

        mostrarNotificacion(
            context = context,
            titulo = "¡Notificaciones Funcionando! 🎉",
            mensaje = "El sistema de notificaciones push está configurado correctamente",
            tipo = "prueba",
            reporteId = "test-123"
        )
    }

    fun mostrarNotificacion(
        context: Context,
        titulo: String,
        mensaje: String,
        tipo: String = "general",
        reporteId: String = ""
    ) {
        crearCanalNotificaciones(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("desde_notificacion", true)
            putExtra("tipo_notificacion", tipo)
            putExtra("reporte_id", reporteId)
            putExtra("titulo", titulo)
            putExtra("mensaje", mensaje)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationId = System.currentTimeMillis().toInt()

        val notificationBuilder = NotificationCompat.Builder(context, CANAL_NOTIFICACIONES_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))

        when (tipo) {
            "nuevo_reporte" -> {
                notificationBuilder.setColor(context.getColor(android.R.color.holo_blue_light))
            }
            "reporte_aprobado" -> {
                notificationBuilder.setColor(context.getColor(android.R.color.holo_green_light))
            }
            "reporte_rechazado" -> {
                notificationBuilder.setColor(context.getColor(android.R.color.holo_red_light))
            }
            "nuevo_comentario" -> {
                notificationBuilder.setColor(context.getColor(android.R.color.holo_orange_light))
            }
            "prueba" -> {
                notificationBuilder.setColor(context.getColor(android.R.color.holo_purple))
            }
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notificationBuilder.build())

        Log.d(TAG, "📤 NOTIFICACIÓN MOSTRADA: $titulo")
    }

    private fun crearCanalNotificaciones(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CANAL_NOTIFICACIONES_ID,
                "Notificaciones Mi Comunidad",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones de reportes y actividades de la comunidad"
                enableLights(true)
                enableVibration(true)
                setShowBadge(true)
                lightColor = android.graphics.Color.BLUE
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun enviarNotificacionNuevoReporte(context: Context, tituloReporte: String, usuarioNombre: String) {
        mostrarNotificacion(
            context = context,
            titulo = "📋 Nuevo Reporte",
            mensaje = "$usuarioNombre reportó: $tituloReporte",
            tipo = "nuevo_reporte"
        )
    }

    fun enviarNotificacionReporteAprobado(context: Context, tituloReporte: String) {
        mostrarNotificacion(
            context = context,
            titulo = "✅ Reporte Aprobado",
            mensaje = "Tu reporte '$tituloReporte' ha sido aprobado",
            tipo = "reporte_aprobado"
        )
    }
}