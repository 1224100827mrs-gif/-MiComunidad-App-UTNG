package mx.edu.utng.mrs.mycomunidad.datos.repositorio

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Usuario
import mx.edu.utng.mrs.mycomunidad.datos.modelo.RolUsuario
import javax.inject.Inject
import android.util.Log

class RepositorioUsuarios @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    init {
        Log.d("FIREBASE_DEBUG", "✅ RepositorioUsuarios inicializado")
    }

    fun obtenerTodosLosUsuarios(): Flow<List<Usuario>> = callbackFlow {
        Log.d("FIREBASE_DEBUG", "🔥 INICIANDO CONSULTA: collection('usuarios')")

        val listener = firestore.collection("usuarios")
            .addSnapshotListener { snapshot, error ->
                Log.d("FIREBASE_DEBUG", "📡 SNAPSHOT LISTENER ACTIVADO")

                if (error != null) {
                    Log.e("FIREBASE_DEBUG", "❌ ERROR Firestore: ${error.message}")
                    Log.e("FIREBASE_DEBUG", "❌ ERROR Code: ${error.code}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                Log.d("FIREBASE_DEBUG", "📄 Snapshot recibido, documentos: ${snapshot?.documents?.size}")

                val usuarios = snapshot?.documents?.mapNotNull { documento ->
                    Log.d("FIREBASE_DEBUG", "📋 Procesando documento: ${documento.id}")
                    val usuario = documento.toUsuario()
                    if (usuario == null) {
                        Log.e("FIREBASE_DEBUG", "❌ Documento ${documento.id} no pudo convertirse a Usuario")
                    } else {
                        Log.d("FIREBASE_DEBUG", "👤 Usuario convertido: ${usuario.nombre} (${usuario.email})")
                    }
                    usuario
                } ?: emptyList()

                Log.d("FIREBASE_DEBUG", "👥 TOTAL usuarios finales: ${usuarios.size}")
                trySend(usuarios)
            }

        Log.d("FIREBASE_DEBUG", "🎯 Listener de Firestore registrado")

        awaitClose {
            Log.d("FIREBASE_DEBUG", "🔚 Listener removido")
            listener.remove()
        }
    }

    suspend fun obtenerUsuariosDebug(): List<Usuario> {
        return try {
            Log.d("FIREBASE_DEBUG", "🔍 EJECUTANDO CONSULTA DIRECTA A FIRESTORE")
            val snapshot = firestore.collection("usuarios").get().await()
            Log.d("FIREBASE_DEBUG", "📊 Documentos obtenidos: ${snapshot.documents.size}")

            val usuarios = snapshot.documents.mapNotNull { documento ->
                val usuario = documento.toUsuario()
                if (usuario == null) {
                    Log.e("FIREBASE_DEBUG", "❌ Falló conversión del documento: ${documento.id}")
                    Log.e("FIREBASE_DEBUG", "📝 Datos del documento: ${documento.data}")
                }
                usuario
            }

            Log.d("FIREBASE_DEBUG", "✅ Usuarios convertidos: ${usuarios.size}")
            usuarios
        } catch (e: Exception) {
            Log.e("FIREBASE_DEBUG", "❌ Error en obtenerUsuariosDebug: ${e.message}")
            emptyList()
        }
    }

    suspend fun obtenerUsuarioPorId(usuarioId: String): Usuario? {
        return try {
            val documento = firestore.collection("usuarios")
                .document(usuarioId)
                .get()
                .await()
            documento.toUsuario()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun actualizarRolUsuario(usuarioId: String, nuevoRol: RolUsuario): Result<Boolean> {
        return try {
            firestore.collection("usuarios")
                .document(usuarioId)
                .update("rol", nuevoRol.name)
                .await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun desactivarUsuario(usuarioId: String): Result<Boolean> {
        return try {
            firestore.collection("usuarios")
                .document(usuarioId)
                .update("estaActivo", false)
                .await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun eliminarUsuario(usuarioId: String): Result<Boolean> {
        return try {
            firestore.collection("usuarios")
                .document(usuarioId)
                .delete()
                .await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun buscarUsuariosPorNombre(nombre: String): Flow<List<Usuario>> = callbackFlow {
        val listener = firestore.collection("usuarios")
            .whereGreaterThanOrEqualTo("nombre", nombre)
            .whereLessThanOrEqualTo("nombre", nombre + "\uf8ff")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val usuarios = snapshot?.documents?.mapNotNull { documento ->
                    documento.toUsuario()
                } ?: emptyList()
                trySend(usuarios)
            }

        awaitClose { listener.remove() }
    }

    suspend fun actualizarPerfilUsuario(usuarioId: String, nombre: String, imagenUrl: String?): Result<Boolean> {
        return try {
            val updates = mutableMapOf<String, Any>()
            updates["nombre"] = nombre
            if (imagenUrl != null) {
                updates["imagenPerfil"] = imagenUrl
            }

            firestore.collection("usuarios")
                .document(usuarioId)
                .update(updates)
                .await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun obtenerUsuariosPorRol(rol: RolUsuario): Flow<List<Usuario>> = callbackFlow {
        val listener = firestore.collection("usuarios")
            .whereEqualTo("rol", rol.name)
            .whereEqualTo("estaActivo", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val usuarios = snapshot?.documents?.mapNotNull { documento ->
                    documento.toUsuario()
                } ?: emptyList()
                trySend(usuarios)
            }

        awaitClose { listener.remove() }
    }

    suspend fun obtenerEstadisticasUsuarios(): Map<String, Int> {
        return try {
            val todosUsuarios = firestore.collection("usuarios").get().await()

            val total = todosUsuarios.size()
            val activos = todosUsuarios.count { it.getBoolean("estaActivo") ?: true }
            val administradores = todosUsuarios.count {
                it.getString("rol") == RolUsuario.ADMINISTRADOR.name
            }

            mapOf(
                "total" to total,
                "activos" to activos,
                "administradores" to administradores
            )
        } catch (e: Exception) {
            emptyMap()
        }
    }

    suspend fun activarUsuario(usuarioId: String): Result<Boolean> {
        return try {
            firestore.collection("usuarios")
                .document(usuarioId)
                .update("estaActivo", true)
                .await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verificarEmailExistente(email: String): Boolean {
        return try {
            val snapshot = firestore.collection("usuarios")
                .whereEqualTo("email", email)
                .get()
                .await()
            !snapshot.isEmpty
        } catch (e: Exception) {
            false
        }
    }

    suspend fun actualizarUsuario(usuarioId: String, nombre: String, email: String): Result<Unit> {
        return try {
            val usuariosConEmail = firestore.collection("usuarios")
                .whereEqualTo("email", email)
                .get()
                .await()

            val emailExisteEnOtroUsuario = usuariosConEmail.documents.any { doc ->
                doc.id != usuarioId && doc.getString("email") == email
            }

            if (emailExisteEnOtroUsuario) {
                return Result.failure(Exception("El email ya está en uso por otro usuario"))
            }

            firestore.collection("usuarios")
                .document(usuarioId)
                .update(
                    mapOf(
                        "nombre" to nombre,
                        "email" to email
                    )
                )
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun actualizarNombreUsuario(usuarioId: String, nuevoNombre: String): Result<Unit> {
        return try {
            firestore.collection("usuarios")
                .document(usuarioId)
                .update("nombre", nuevoNombre)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun actualizarEmailUsuario(usuarioId: String, nuevoEmail: String): Result<Unit> {
        return try {
            if (verificarEmailExistente(nuevoEmail)) {
                return Result.failure(Exception("El email ya está en uso"))
            }

            firestore.collection("usuarios")
                .document(usuarioId)
                .update("email", nuevoEmail)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun actualizarImagenPerfil(usuarioId: String, imagenUrl: String): Result<Unit> {
        return try {
            firestore.collection("usuarios")
                .document(usuarioId)
                .update("imagenPerfil", imagenUrl)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerEstadisticasUsuario(usuarioId: String): Map<String, Int> {
        return try {
            val reportesUsuario = firestore.collection("reportes")
                .whereEqualTo("usuarioId", usuarioId)
                .get()
                .await()

            val todosReportes = firestore.collection("reportes").get().await()
            var totalComentarios = 0

            todosReportes.documents.forEach { reporteDoc ->
                val comentarios = reporteDoc.get("comentarios") as? List<Map<String, Any>> ?: emptyList()
                totalComentarios += comentarios.count { comentario ->
                    comentario["usuarioId"] == usuarioId
                }
            }

            mapOf(
                "totalReportes" to reportesUsuario.size(),
                "totalComentarios" to totalComentarios,
                "reportesResueltos" to reportesUsuario.count {
                    it.getString("estado") == "RESUELTO"
                }
            )
        } catch (e: Exception) {
            mapOf(
                "totalReportes" to 0,
                "totalComentarios" to 0,
                "reportesResueltos" to 0
            )
        }
    }

    suspend fun cambiarContrasena(usuarioId: String, nuevaContrasena: String): Result<Unit> {
        return try {
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun crearUsuario(usuario: Usuario): Result<Unit> {
        return try {
            if (verificarEmailExistente(usuario.email)) {
                return Result.failure(Exception("El email ya está registrado"))
            }

            firestore.collection("usuarios")
                .document(usuario.id)
                .set(
                    mapOf(
                        "id" to usuario.id,
                        "email" to usuario.email,
                        "nombre" to usuario.nombre,
                        "rol" to usuario.rol.name,
                        "imagenPerfil" to (usuario.imagenPerfil ?: ""),
                        "fechaCreacion" to usuario.fechaCreacion,
                        "estaActivo" to usuario.estaActivo
                    )
                )
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ============== FUNCIÓN PARA OBTENER EMAIL (ELIMINACIÓN POR EMAIL) ==============

    suspend fun obtenerEmailParaEliminacion(usuarioId: String): Result<String> {
        return try {
            val documento = firestore.collection("usuarios")
                .document(usuarioId)
                .get()
                .await()

            if (!documento.exists()) {
                return Result.failure(Exception("Usuario no encontrado"))
            }

            val email = documento.getString("email")
            if (email.isNullOrEmpty()) {
                return Result.failure(Exception("No se encontró email del usuario"))
            }

            Result.success(email)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ============== FUNCIÓN ELIMINACIÓN DIRECTA (OPCIONAL) ==============

    suspend fun eliminarCuentaUsuario(usuarioId: String): Result<Unit> {
        return try {
            Log.d("ELIMINAR_CUENTA", "Iniciando eliminación para usuario: $usuarioId")

            // 1. Obtener el usuario primero
            val usuarioDoc = firestore.collection("usuarios")
                .document(usuarioId)
                .get()
                .await()

            if (!usuarioDoc.exists()) {
                return Result.failure(Exception("Usuario no encontrado"))
            }

            val emailUsuario = usuarioDoc.getString("email") ?: ""

            // 2. Eliminar reportes del usuario (opcional pero recomendado)
            try {
                val reportesSnapshot = firestore.collection("reportes")
                    .whereEqualTo("usuarioId", usuarioId)
                    .get()
                    .await()

                val batch = firestore.batch()
                reportesSnapshot.documents.forEach { documento ->
                    batch.delete(documento.reference)
                    Log.d("ELIMINAR_CUENTA", "Marcado para eliminar reporte: ${documento.id}")
                }
                batch.commit().await()
                Log.d("ELIMINAR_CUENTA", "Reportes del usuario eliminados")
            } catch (e: Exception) {
                Log.w("ELIMINAR_CUENTA", "No se pudieron eliminar reportes: ${e.message}")
                // Continuamos aunque falle
            }

            // 3. Eliminar notificaciones del usuario
            try {
                val notificacionesSnapshot = firestore.collection("notificaciones")
                    .whereEqualTo("usuarioId", usuarioId)
                    .get()
                    .await()

                val batch = firestore.batch()
                notificacionesSnapshot.documents.forEach { documento ->
                    batch.delete(documento.reference)
                }
                batch.commit().await()
                Log.d("ELIMINAR_CUENTA", "Notificaciones del usuario eliminadas")
            } catch (e: Exception) {
                Log.w("ELIMINAR_CUENTA", "No se pudieron eliminar notificaciones: ${e.message}")
            }

            // 4. Eliminar el usuario
            firestore.collection("usuarios")
                .document(usuarioId)
                .delete()
                .await()

            Log.d("ELIMINAR_CUENTA", "Usuario eliminado exitosamente")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("ELIMINAR_CUENTA", "Error al eliminar cuenta: ${e.message}")
            Result.failure(e)
        }
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toUsuario(): Usuario? {
        return try {
            val id = getString("id") ?: this.id
            val email = getString("email") ?: ""
            val nombre = getString("nombre") ?: ""
            val rolString = getString("rol") ?: RolUsuario.USUARIO.name
            val rol = try {
                RolUsuario.valueOf(rolString)
            } catch (e: Exception) {
                RolUsuario.USUARIO
            }
            val imagenPerfil = getString("imagenPerfil")
            val fechaCreacion = getLong("fechaCreacion") ?: System.currentTimeMillis()
            val estaActivo = getBoolean("estaActivo") ?: true

            Log.d("FIREBASE_DEBUG", "🔄 Convirtiendo documento: $id")
            Log.d("FIREBASE_DEBUG", "   📧 Email: $email")
            Log.d("FIREBASE_DEBUG", "   👤 Nombre: $nombre")
            Log.d("FIREBASE_DEBUG", "   🎯 Rol: $rol")
            Log.d("FIREBASE_DEBUG", "   📅 Fecha: $fechaCreacion")
            Log.d("FIREBASE_DEBUG", "   ✅ Activo: $estaActivo")

            Usuario(
                id = id,
                email = email,
                nombre = nombre,
                rol = rol,
                imagenPerfil = imagenPerfil,
                fechaCreacion = fechaCreacion,
                estaActivo = estaActivo
            )
        } catch (e: Exception) {
            Log.e("FIREBASE_DEBUG", "❌ ERROR en toUsuario(): ${e.message}")
            Log.e("FIREBASE_DEBUG", "📝 Datos del documento: ${this.data}")
            null
        }
    }
}