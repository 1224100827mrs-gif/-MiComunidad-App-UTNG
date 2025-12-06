package mx.edu.utng.mrs.mycomunidad.servicios

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Notificacion
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServicioNotificacionesFirestore @Inject constructor() {

    private val db = FirebaseFirestore.getInstance()
    private val TAG = "NotificacionesFirestore"
    suspend fun enviarNotificacionReporteRechazado(
        usuarioId: String,
        tituloReporte: String,
        motivo: String = ""
    ): Boolean {
        return try {
            Log.d(TAG, "🚀 INICIANDO ENVÍO DE NOTIFICACIÓN DE RECHAZO")
            Log.d(TAG, "👤 Destinatario: $usuarioId")
            Log.d(TAG, "📋 Reporte: $tituloReporte")

            val notificacion = Notificacion(
                id = UUID.randomUUID().toString(),
                titulo = "❌ Reporte Rechazado",
                mensaje = "Tu reporte '$tituloReporte' ha sido rechazado${if (motivo.isNotEmpty()) ". Motivo: $motivo" else ""}",
                tipo = "reporte_rechazado",
                usuarioId = usuarioId,
                datosExtra = mapOf(
                    "reporteTitulo" to tituloReporte,
                    "motivo" to motivo
                ),
                fecha = System.currentTimeMillis(),
                leida = false
            )

            Log.d(TAG, "💾 GUARDANDO NOTIFICACIÓN EN FIRESTORE...")
            // 1. Guardar en Firestore
            val resultado = guardarNotificacionEnFirestore(notificacion)

            if (resultado) {
                Log.d(TAG, "✅ NOTIFICACIÓN DE RECHAZO GUARDADA EN FIRESTORE")
                true
            } else {
                Log.e(TAG, "❌ FALLÓ AL GUARDAR NOTIFICACIÓN DE RECHAZO")
                false
            }

        } catch (e: Exception) {
            Log.e(TAG, "❌ ERROR enviando notificación de rechazo: ${e.message}")
            false
        }
    }
    suspend fun enviarNotificacionReporteAprobado(
        usuarioId: String,
        tituloReporte: String
    ): Boolean {
        return try {
            Log.d(TAG, "🚀 INICIANDO ENVÍO DE NOTIFICACIÓN DE APROBACIÓN")
            Log.d(TAG, "👤 Destinatario: $usuarioId")
            Log.d(TAG, "📋 Reporte: $tituloReporte")

            val notificacion = Notificacion(
                id = UUID.randomUUID().toString(),
                titulo = "✅ Reporte Aprobado",
                mensaje = "¡Felicidades! Tu reporte '$tituloReporte' ha sido aprobado y ahora es visible para la comunidad",
                tipo = "reporte_aprobado",
                usuarioId = usuarioId,
                datosExtra = mapOf(
                    "reporteTitulo" to tituloReporte
                ),
                fecha = System.currentTimeMillis(),
                leida = false
            )

            Log.d(TAG, "💾 GUARDANDO NOTIFICACIÓN EN FIRESTORE...")
            val resultado = guardarNotificacionEnFirestore(notificacion)

            if (resultado) {
                Log.d(TAG, "✅ NOTIFICACIÓN DE APROBACIÓN GUARDADA EN FIRESTORE")
                true
            } else {
                Log.e(TAG, "❌ FALLÓ AL GUARDAR NOTIFICACIÓN DE APROBACIÓN")
                false
            }

        } catch (e: Exception) {
            Log.e(TAG, "❌ ERROR enviando notificación de aprobación: ${e.message}")
            false
        }
    }
    private suspend fun guardarNotificacionEnFirestore(notificacion: Notificacion): Boolean {
        return try {
            Log.d(TAG, "💾 INTENTANDO GUARDAR NOTIFICACIÓN EN FIRESTORE...")
            Log.d(TAG, "   🆔 ID: ${notificacion.id}")
            Log.d(TAG, "   👤 usuarioId: ${notificacion.usuarioId}")
            Log.d(TAG, "   📝 título: ${notificacion.titulo}")

            db.collection("notificaciones")
                .document(notificacion.id)
                .set(notificacion.toMap())
                .await()

            Log.d(TAG, "✅ NOTIFICACIÓN GUARDADA EXITOSAMENTE EN FIRESTORE")
            true

        } catch (e: Exception) {
            Log.e(TAG, "❌ ERROR GUARDANDO NOTIFICACIÓN EN FIRESTORE: ${e.message}")
            false
        }
    }
    suspend fun obtenerNotificacionesUsuario(usuarioId: String): List<Notificacion> {
        return try {
            Log.d(TAG, "🔍 OBTENIENDO NOTIFICACIONES PARA USUARIO: $usuarioId")

            val snapshot = db.collection("notificaciones")
                .whereEqualTo("usuarioId", usuarioId)
                .orderBy("fecha", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()

            val notificaciones = snapshot.documents.mapNotNull { doc ->
                try {
                    Notificacion(
                        id = doc.id,
                        titulo = doc.getString("titulo") ?: "",
                        mensaje = doc.getString("mensaje") ?: "",
                        tipo = doc.getString("tipo") ?: "general",
                        usuarioId = doc.getString("usuarioId") ?: "",
                        datosExtra = (doc.get("datosExtra") as? Map<String, String>) ?: emptyMap(),
                        fecha = doc.getLong("fecha") ?: System.currentTimeMillis(),
                        leida = doc.getBoolean("leida") ?: false
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "❌ Error parseando notificación ${doc.id}: ${e.message}")
                    null
                }
            }

            Log.d(TAG, "📋 NOTIFICACIONES OBTENIDAS: ${notificaciones.size} para usuario: $usuarioId")
            notificaciones

        } catch (e: Exception) {
            Log.e(TAG, "❌ ERROR OBTENIENDO NOTIFICACIONES: ${e.message}")
            emptyList()
        }
    }
    suspend fun marcarNotificacionLeida(notificacionId: String): Boolean {
        return try {
            db.collection("notificaciones")
                .document(notificacionId)
                .update("leida", true)
                .await()

            Log.d(TAG, "✅ Notificación marcada como leída: $notificacionId")
            true
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error marcando notificación como leída: ${e.message}")
            false
        }
    }
    suspend fun diagnosticoNotificaciones(usuarioId: String) {
        try {
            Log.d(TAG, "🎯 ===========================================")
            Log.d(TAG, "🔍 DIAGNÓSTICO DE NOTIFICACIONES")
            Log.d(TAG, "👤 USUARIO: $usuarioId")
            Log.d(TAG, "🎯 ===========================================")

            val snapshot = db.collection("notificaciones")
                .whereEqualTo("usuarioId", usuarioId)
                .get()
                .await()

            Log.d(TAG, "📊 NOTIFICACIONES ENCONTRADAS: ${snapshot.documents.size}")

            if (snapshot.documents.isEmpty()) {
                Log.d(TAG, "📭 NO HAY NOTIFICACIONES PARA ESTE USUARIO")
            } else {
                snapshot.documents.forEachIndexed { index, doc ->
                    Log.d(TAG, "   ${index + 1}. ${doc.getString("titulo")} - ${doc.getString("tipo")} - Leída: ${doc.getBoolean("leida") ?: false}")
                }
            }

            Log.d(TAG, "✅ DIAGNÓSTICO COMPLETADO")
            Log.d(TAG, "🎯 ===========================================")

        } catch (e: Exception) {
            Log.e(TAG, "❌ ERROR en diagnóstico: ${e.message}")
        }
    }
    suspend fun enviarNotificacionNuevoReporte(
        tituloReporte: String,
        tipoReporte: String,
        usuarioNombre: String
    ): Boolean {
        return try {
            Log.d(TAG, "🚀 ENVIANDO NOTIFICACIÓN DE NUEVO REPORTE")

            val notificacion = Notificacion(
                id = UUID.randomUUID().toString(),
                titulo = "📢 Nuevo Reporte",
                mensaje = "$usuarioNombre ha creado un nuevo reporte: $tituloReporte ($tipoReporte)",
                tipo = "nuevo_reporte",
                usuarioId = "administradores", // Para que todos los admins lo vean
                datosExtra = mapOf(
                    "reporteTitulo" to tituloReporte,
                    "tipoReporte" to tipoReporte,
                    "usuarioNombre" to usuarioNombre
                ),
                fecha = System.currentTimeMillis(),
                leida = false
            )

            val resultado = guardarNotificacionEnFirestore(notificacion)

            if (resultado) {
                Log.d(TAG, "✅ NOTIFICACIÓN DE NUEVO REPORTE ENVIADA")
            } else {
                Log.e(TAG, "❌ FALLÓ AL ENVIAR NOTIFICACIÓN DE NUEVO REPORTE")
            }

            resultado

        } catch (e: Exception) {
            Log.e(TAG, "❌ ERROR enviando notificación de nuevo reporte: ${e.message}")
            false
        }
    }
}