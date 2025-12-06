package mx.edu.utng.mrs.mycomunidad.utilidades

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Usuario
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlmacenamientoSeguro @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val sharedPreferences: SharedPreferences by lazy {
        context.getSharedPreferences("mi_comunidad_prefs", Context.MODE_PRIVATE)
    }
    private val gson = Gson()

    companion object {
        private const val KEY_USUARIO_ACTUAL = "usuario_actual"
        private const val KEY_SESION_ACTIVA = "sesion_activa"
        private const val KEY_TOKEN_NOTIFICACIONES = "token_notificaciones"
    }

    fun guardarSesionUsuario(usuario: Usuario) {
        val usuarioJson = gson.toJson(usuario)
        sharedPreferences.edit()
            .putString(KEY_USUARIO_ACTUAL, usuarioJson)
            .putBoolean(KEY_SESION_ACTIVA, true)
            .apply()
    }

    fun obtenerUsuarioActual(): Usuario? {
        val usuarioJson = sharedPreferences.getString(KEY_USUARIO_ACTUAL, null)
        return try {
            gson.fromJson(usuarioJson, Usuario::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun limpiarSesion() {
        sharedPreferences.edit()
            .remove(KEY_USUARIO_ACTUAL)
            .putBoolean(KEY_SESION_ACTIVA, false)
            .apply()
    }

    fun haySesionActiva(): Boolean {
        return sharedPreferences.getBoolean(KEY_SESION_ACTIVA, false)
    }

    fun guardarTokenNotificaciones(token: String) {
        sharedPreferences.edit()
            .putString(KEY_TOKEN_NOTIFICACIONES, token)
            .apply()
    }

    fun obtenerTokenNotificaciones(): String? {
        return sharedPreferences.getString(KEY_TOKEN_NOTIFICACIONES, null)
    }
}