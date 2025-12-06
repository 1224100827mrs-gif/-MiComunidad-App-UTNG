package mx.edu.utng.mrs.mycomunidad.dominio.casos_uso

import mx.edu.utng.mrs.mycomunidad.datos.modelo.Usuario
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioAutenticacion
import javax.inject.Inject

class CasoUsoAutenticacion @Inject constructor(
    private val repositorioAutenticacion: RepositorioAutenticacion
) {

    suspend fun iniciarSesion(email: String, contrasena: String): Result<Usuario> {
        // ✅ Validaciones de negocio
        if (email.isBlank() || contrasena.isBlank()) {
            return Result.failure(Exception("Email y contraseña son requeridos"))
        }

        return repositorioAutenticacion.iniciarSesion(email, contrasena)
    }

    suspend fun registrarUsuario(nombre: String, email: String, contrasena: String): Result<Usuario> {
        // ✅ Validaciones de negocio
        if (nombre.length < 3) {
            return Result.failure(Exception("El nombre debe tener al menos 3 caracteres"))
        }
        if (contrasena.length < 6) {
            return Result.failure(Exception("La contraseña debe tener al menos 6 caracteres"))
        }
        if (!email.contains("@")) {
            return Result.failure(Exception("Email no válido"))
        }

        // ✅ CORREGIDO: Los parámetros en el orden correcto
        return repositorioAutenticacion.registrarUsuario(nombre, email, contrasena)
    }

    suspend fun cerrarSesion(): Result<Boolean> {
        return repositorioAutenticacion.cerrarSesion()
    }

    fun obtenerUsuarioActual(): Usuario? {
        return repositorioAutenticacion.obtenerUsuarioActual()
    }

}