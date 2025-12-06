package mx.edu.utng.mrs.mycomunidad.datos.modelo

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Usuario(
    val id: String = "",
    val email: String = "",
    val nombre: String = "",
    val rol: RolUsuario = RolUsuario.USUARIO,
    val imagenPerfil: String? = null,
    val fechaCreacion: Long = System.currentTimeMillis(),
    val estaActivo: Boolean = true,
    val tokenFCM: String? = null
) : Parcelable {

    fun toMap(): Map<String, Any> {
        return mapOf(
            "id" to id,
            "email" to email,
            "nombre" to nombre,
            "rol" to rol.name,
            "imagenPerfil" to (imagenPerfil ?: ""),
            "fechaCreacion" to fechaCreacion,
            "estaActivo" to estaActivo,
            "tokenFCM" to (tokenFCM ?: "")
        )
    }
}

enum class RolUsuario {
    USUARIO, ADMINISTRADOR
}