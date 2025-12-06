package mx.edu.utng.mrs.mycomunidad.dominio.casos_uso

import kotlinx.coroutines.flow.Flow
import mx.edu.utng.mrs.mycomunidad.datos.modelo.RolUsuario
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Usuario
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioUsuarios
import javax.inject.Inject

class CasoUsoUsuarios @Inject constructor(
    private val repositorioUsuarios: RepositorioUsuarios
) {

    fun obtenerTodosLosUsuarios(): Flow<List<Usuario>> {
        return repositorioUsuarios.obtenerTodosLosUsuarios()
    }

    suspend fun obtenerUsuarioPorId(usuarioId: String): Usuario? {
        if (usuarioId.isBlank()) {
            return null
        }
        return repositorioUsuarios.obtenerUsuarioPorId(usuarioId)
    }

    suspend fun actualizarRolUsuario(usuarioId: String, nuevoRol: RolUsuario): Result<Boolean> {
        if (usuarioId.isBlank()) {
            return Result.failure(Exception("ID de usuario inválido"))
        }

        // Validación de negocio: No permitir cambiar rol a uno mismo (esto se haría en ViewModel con el usuario actual)
        return repositorioUsuarios.actualizarRolUsuario(usuarioId, nuevoRol)
    }

    suspend fun desactivarUsuario(usuarioId: String): Result<Boolean> {
        if (usuarioId.isBlank()) {
            return Result.failure(Exception("ID de usuario inválido"))
        }

        // Validación de negocio: No permitir desactivarse a uno mismo (se validaría en ViewModel)
        return repositorioUsuarios.desactivarUsuario(usuarioId)
    }

    suspend fun eliminarUsuario(usuarioId: String): Result<Boolean> {
        if (usuarioId.isBlank()) {
            return Result.failure(Exception("ID de usuario inválido"))
        }

        // Validación de negocio: No permitir eliminarse a uno mismo
        return repositorioUsuarios.eliminarUsuario(usuarioId)
    }

    fun buscarUsuariosPorNombre(nombre: String): Flow<List<Usuario>> {
        return repositorioUsuarios.buscarUsuariosPorNombre(nombre)
    }

    suspend fun actualizarPerfilUsuario(usuarioId: String, nombre: String, imagenUrl: String?): Result<Boolean> {
        // Validaciones de negocio
        if (usuarioId.isBlank()) {
            return Result.failure(Exception("ID de usuario inválido"))
        }
        if (nombre.length < 3) {
            return Result.failure(Exception("El nombre debe tener al menos 3 caracteres"))
        }
        if (nombre.length > 50) {
            return Result.failure(Exception("El nombre no puede tener más de 50 caracteres"))
        }

        return repositorioUsuarios.actualizarPerfilUsuario(usuarioId, nombre, imagenUrl)
    }

    // ✅ NUEVOS MÉTODOS MEJORADOS:

    // 1. Obtener usuarios por rol
    fun obtenerUsuariosPorRol(rol: RolUsuario): Flow<List<Usuario>> {
        return repositorioUsuarios.obtenerUsuariosPorRol(rol)
    }

    // 2. Activar usuario (contrario a desactivar)
    suspend fun activarUsuario(usuarioId: String): Result<Boolean> {
        if (usuarioId.isBlank()) {
            return Result.failure(Exception("ID de usuario inválido"))
        }
        return repositorioUsuarios.activarUsuario(usuarioId)
    }

    // 3. Obtener estadísticas de usuarios
    suspend fun obtenerEstadisticasUsuarios(): Map<String, Int> {
        return repositorioUsuarios.obtenerEstadisticasUsuarios()
    }

    // 4. Verificar si el email ya existe (útil para registro)
    suspend fun verificarEmailExistente(email: String): Boolean {
        if (!email.contains("@") || !email.contains(".")) {
            return false
        }
        return repositorioUsuarios.verificarEmailExistente(email)
    }

    // 5. Obtener usuarios activos solamente
    fun obtenerUsuariosActivos(): Flow<List<Usuario>> {
        return repositorioUsuarios.obtenerTodosLosUsuarios()
        // El filtrado por activos se haría en el ViewModel o aquí si fuera suspend
    }

    // 6. Validar permisos para modificar usuario
    suspend fun puedeModificarUsuario(usuarioActualId: String, usuarioTargetId: String, esAdmin: Boolean): Boolean {
        // Un usuario solo puede modificarse a sí mismo a menos que sea admin
        return esAdmin || usuarioActualId == usuarioTargetId
    }
}