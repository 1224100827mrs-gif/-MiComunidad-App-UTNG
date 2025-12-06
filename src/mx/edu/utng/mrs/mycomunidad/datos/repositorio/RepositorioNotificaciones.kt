package mx.edu.utng.mrs.mycomunidad.datos.repositorio

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Notificacion
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RepositorioNotificaciones @Inject constructor() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val messaging = FirebaseMessaging.getInstance()

    companion object {
        private const val TAG = "RepositorioNotificaciones"
    }

    suspend fun guardarTokenUsuario(token: String): Result<Boolean> {
        return try {
            val usuarioId = auth.currentUser?.uid ?: return Result.failure(Exception("Usuario no autenticado"))

            db.collection("usuarios")
                .document(usuarioId)
                .update("tokenFCM", token)
                .await()

            Log.d(TAG, "✅ Token FCM guardado para usuario: $usuarioId")
            Result.success(true)
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error guardando token FCM: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun obtenerTokenUsuario(): String? {
        return try {
            val usuarioId = auth.currentUser?.uid ?: return null
            val documento = db.collection("usuarios")
                .document(usuarioId)
                .get()
                .await()
            val token = documento.getString("tokenFCM")
            Log.d(TAG, "📱 Token FCM obtenido: ${token?.take(10)}...")
            token
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error obteniendo token FCM: ${e.message}")
            null
        }
    }

    suspend fun obtenerTokensAdministradores(): List<String> {
        return try {
            val snapshot = db.collection("usuarios")
                .whereEqualTo("rol", "ADMINISTRADOR")
                .whereEqualTo("estaActivo", true)
                .get()
                .await()

            val tokens = snapshot.documents.mapNotNull { documento ->
                documento.getString("tokenFCM")
            }.filter { it.isNotBlank() }

            Log.d(TAG, "👥 Tokens de administradores encontrados: ${tokens.size}")
            tokens
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error obteniendo tokens de administradores: ${e.message}")
            emptyList()
        }
    }

    suspend fun obtenerTokenUsuarioPorId(usuarioId: String): String? {
        return try {
            val documento = db.collection("usuarios")
                .document(usuarioId)
                .get()
                .await()
            val token = documento.getString("tokenFCM")
            Log.d(TAG, "🔍 Token FCM para usuario $usuarioId: ${token?.take(10)}...")
            token
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error obteniendo token FCM para usuario $usuarioId: ${e.message}")
            null
        }
    }

    fun suscribirATemas(esAdministrador: Boolean = false) {
        try {
            messaging.subscribeToTopic("todos")
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d(TAG, "✅ Suscrito al tema 'todos'")
                    } else {
                        Log.e(TAG, "❌ Error suscribiendo al tema 'todos': ${task.exception}")
                    }
                }

            if (esAdministrador) {
                messaging.subscribeToTopic("administradores")
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.d(TAG, "✅ Suscrito al tema 'administradores'")
                        } else {
                            Log.e(TAG, "❌ Error suscribiendo al tema 'administradores': ${task.exception}")
                        }
                    }
            }

            messaging.subscribeToTopic("usuarios")
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d(TAG, "✅ Suscrito al tema 'usuarios'")
                    } else {
                        Log.e(TAG, "❌ Error suscribiendo al tema 'usuarios': ${task.exception}")
                    }
                }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error en suscripción a temas: ${e.message}")
        }
    }

    suspend fun guardarNotificacionEnHistorial(notificacion: Notificacion): Result<Boolean> {
        return try {
            db.collection("notificaciones")
                .document(notificacion.id)
                .set(notificacion.toMap())
                .await()
            Log.d(TAG, "📝 Notificación guardada en historial: ${notificacion.id}")
            Result.success(true)
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error guardando notificación en historial: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun obtenerHistorialNotificaciones(usuarioId: String): List<Notificacion> {
        return try {
            val snapshot = db.collection("notificaciones")
                .whereEqualTo("usuarioId", usuarioId)
                .orderBy("fecha", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .await()

            val notificaciones = snapshot.documents.map { documento ->
                Notificacion(
                    id = documento.id,
                    titulo = documento.getString("titulo") ?: "",
                    mensaje = documento.getString("mensaje") ?: "",
                    tipo = documento.getString("tipo") ?: "general",
                    usuarioId = documento.getString("usuarioId") ?: "",
                    datosExtra = (documento.get("datosExtra") as? Map<String, String>) ?: emptyMap(),
                    fecha = documento.getLong("fecha") ?: System.currentTimeMillis(),
                    leida = documento.getBoolean("leida") ?: false
                )
            }

            Log.d(TAG, "📋 Historial de notificaciones obtenido: ${notificaciones.size}")
            notificaciones
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error obteniendo historial de notificaciones: ${e.message}")
            emptyList()
        }
    }

    suspend fun marcarNotificacionLeida(notificacionId: String): Result<Boolean> {
        return try {
            db.collection("notificaciones")
                .document(notificacionId)
                .update("leida", true)
                .await()
            Log.d(TAG, "✅ Notificación marcada como leída: $notificacionId")
            Result.success(true)
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error marcando notificación como leída: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun obtenerCantidadNoLeidas(usuarioId: String): Int {
        return try {
            val snapshot = db.collection("notificaciones")
                .whereEqualTo("usuarioId", usuarioId)
                .whereEqualTo("leida", false)
                .get()
                .await()
            val cantidad = snapshot.size()
            Log.d(TAG, "🔔 Notificaciones no leídas: $cantidad")
            cantidad
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error obteniendo notificaciones no leídas: ${e.message}")
            0
        }
    }
}
