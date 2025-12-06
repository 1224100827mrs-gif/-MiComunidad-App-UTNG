package mx.edu.utng.mrs.mycomunidad.datos.repositorio

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import mx.edu.utng.mrs.mycomunidad.datos.modelo.RolUsuario
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Usuario
import javax.inject.Inject

class RepositorioAutenticacion @Inject constructor() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    suspend fun registrarUsuario(nombre: String, email: String, contrasena: String): Result<Usuario> {
        return try {
            val resultado = auth.createUserWithEmailAndPassword(email, contrasena).await()

            resultado.user?.let { usuarioFirebase ->
                val usuario = Usuario(
                    id = usuarioFirebase.uid,
                    email = email,
                    nombre = nombre,
                    rol = RolUsuario.USUARIO,
                    fechaCreacion = System.currentTimeMillis(),
                    estaActivo = true
                )

                db.collection("usuarios")
                    .document(usuarioFirebase.uid)
                    .set(usuario.toMap())
                    .await()

                Result.success(usuario)
            } ?: Result.failure(Exception("No se pudo crear el usuario en Firebase Auth"))

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun iniciarSesion(email: String, contrasena: String): Result<Usuario> {
        return try {
            val resultado = auth.signInWithEmailAndPassword(email, contrasena).await()
            val usuarioFirebase = resultado.user
            if (usuarioFirebase != null) {
                val usuario = obtenerUsuarioDesdeFirestore(usuarioFirebase.uid)
                Result.success(usuario)
            } else {
                Result.failure(Exception("Error al iniciar sesión"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cerrarSesion(): Result<Boolean> {
        return try {
            auth.signOut()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun obtenerUsuarioDesdeFirestore(usuarioId: String): Usuario {
        return try {
            val documento = db.collection("usuarios")
                .document(usuarioId)
                .get()
                .await()

            if (documento.exists()) {
                Usuario(
                    id = documento.getString("id") ?: usuarioId,
                    email = documento.getString("email") ?: "",
                    nombre = documento.getString("nombre") ?: "Usuario",
                    rol = documento.getString("rol")?.let {
                        try { RolUsuario.valueOf(it) } catch (e: Exception) { RolUsuario.USUARIO }
                    } ?: RolUsuario.USUARIO,
                    imagenPerfil = documento.getString("imagenPerfil"),
                    fechaCreacion = documento.getLong("fechaCreacion") ?: System.currentTimeMillis(),
                    estaActivo = documento.getBoolean("estaActivo") ?: true
                )
            } else {
                Usuario(
                    id = usuarioId,
                    email = auth.currentUser?.email ?: "",
                    nombre = auth.currentUser?.displayName ?: "Usuario",
                    fechaCreacion = System.currentTimeMillis()
                )
            }
        } catch (e: Exception) {
            Usuario(
                id = usuarioId,
                email = auth.currentUser?.email ?: "",
                nombre = auth.currentUser?.displayName ?: "Usuario",
                fechaCreacion = System.currentTimeMillis()
            )
        }
    }

    fun obtenerUsuarioActual(): Usuario? {
        val usuarioFirebase = auth.currentUser
        println("🔄 [RepositorioAutenticacion] Verificando usuario actual...")
        println("   🔥 UID: ${usuarioFirebase?.uid ?: "NULL"}")
        println("   📧 Email: ${usuarioFirebase?.email ?: "NULL"}")
        println("   👤 Nombre: ${usuarioFirebase?.displayName ?: "NULL"}")

        return if (usuarioFirebase != null) {
            Usuario(
                id = usuarioFirebase.uid,
                email = usuarioFirebase.email ?: "",
                nombre = usuarioFirebase.displayName ?: "Usuario"
            ).also {
                println("✅ [RepositorioAutenticacion] Usuario básico creado: ${it.id}")
            }
        } else {
            println("❌ [RepositorioAutenticacion] No hay usuario autenticado")
            null
        }
    }
}
