package mx.edu.utng.mrs.mycomunidad.datos.repositorio

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Comentario
import java.util.*
import javax.inject.Inject

class RepositorioComentarios @Inject constructor() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    suspend fun agregarComentario(
        reporteId: String,
        texto: String
    ): Result<Comentario> {
        return try {
            val usuario = auth.currentUser
            if (usuario == null) {
                return Result.failure(Exception("Usuario no autenticado"))
            }

            val comentario = Comentario(
                id = UUID.randomUUID().toString(),
                texto = texto.trim(),
                usuarioId = usuario.uid,
                usuarioNombre = usuario.displayName ?: "Usuario",
                fecha = System.currentTimeMillis()
            )

            db.collection("reportes")
                .document(reporteId)
                .update("comentarios", FieldValue.arrayUnion(comentario.toMap()))
                .await()

            Result.success(comentario)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun obtenerComentariosPorReporte(reporteId: String): Flow<List<Comentario>> = callbackFlow {
        val listener = db.collection("reportes")
            .document(reporteId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val comentarios = if (snapshot != null && snapshot.exists()) {
                    val comentariosFirestore = snapshot.get("comentarios") as? List<Map<String, Any>> ?: emptyList()
                    comentariosFirestore.map { mapaComentario ->
                        Comentario(
                            id = mapaComentario["id"] as? String ?: "",
                            texto = mapaComentario["texto"] as? String ?: "",
                            usuarioId = mapaComentario["usuarioId"] as? String ?: "",
                            usuarioNombre = mapaComentario["usuarioNombre"] as? String ?: "Usuario",
                            fecha = mapaComentario["fecha"] as? Long ?: System.currentTimeMillis(),
                            editado = mapaComentario["editado"] as? Boolean ?: false,
                            fechaEdicion = mapaComentario["fechaEdicion"] as? Long
                        )
                    }.sortedByDescending { it.fecha }
                } else {
                    emptyList()
                }

                trySend(comentarios)
            }

        awaitClose { listener.remove() }
    }

    suspend fun eliminarComentario(
        reporteId: String,
        comentarioId: String,
        usuarioId: String,
        esAdmin: Boolean = false
    ): Result<Boolean> {
        return try {
            val reporte = db.collection("reportes")
                .document(reporteId)
                .get()
                .await()

            if (!reporte.exists()) {
                return Result.failure(Exception("Reporte no encontrado"))
            }

            val comentariosFirestore = reporte.get("comentarios") as? List<Map<String, Any>> ?: emptyList()
            val comentarioAEliminar = comentariosFirestore.find { it["id"] == comentarioId }

            if (comentarioAEliminar == null) {
                return Result.failure(Exception("Comentario no encontrado"))
            }

            val comentarioUsuarioId = comentarioAEliminar["usuarioId"] as? String ?: ""

            if (comentarioUsuarioId != usuarioId && !esAdmin) {
                return Result.failure(Exception("No tienes permisos para eliminar este comentario"))
            }

            db.collection("reportes")
                .document(reporteId)
                .update("comentarios", FieldValue.arrayRemove(comentarioAEliminar))
                .await()

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun editarComentario(
        reporteId: String,
        comentarioId: String,
        nuevoTexto: String,
        usuarioId: String
    ): Result<Boolean> {
        return try {
            val reporte = db.collection("reportes")
                .document(reporteId)
                .get()
                .await()

            if (!reporte.exists()) {
                return Result.failure(Exception("Reporte no encontrado"))
            }

            val comentariosFirestore = reporte.get("comentarios") as? List<Map<String, Any>> ?: emptyList()
            val comentarioIndex = comentariosFirestore.indexOfFirst { it["id"] == comentarioId }

            if (comentarioIndex == -1) {
                return Result.failure(Exception("Comentario no encontrado"))
            }

            val comentario = comentariosFirestore[comentarioIndex]
            val comentarioUsuarioId = comentario["usuarioId"] as? String ?: ""
            if (comentarioUsuarioId != usuarioId) {
                return Result.failure(Exception("No tienes permisos para editar este comentario"))
            }

            val comentarioEditado = comentario.toMutableMap().apply {
                put("texto", nuevoTexto.trim())
                put("editado", true)
                put("fechaEdicion", System.currentTimeMillis())
            }

            val nuevosComentarios = comentariosFirestore.toMutableList().apply {
                set(comentarioIndex, comentarioEditado)
            }

            db.collection("reportes")
                .document(reporteId)
                .update("comentarios", nuevosComentarios)
                .await()

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerCantidadComentarios(reporteId: String): Int {
        return try {
            val reporte = db.collection("reportes")
                .document(reporteId)
                .get()
                .await()

            if (reporte.exists()) {
                val comentarios = reporte.get("comentarios") as? List<Map<String, Any>> ?: emptyList()
                comentarios.size
            } else {
                0
            }
        } catch (e: Exception) {
            0
        }
    }
}
