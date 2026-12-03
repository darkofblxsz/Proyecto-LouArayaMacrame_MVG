package cl.louaraya.macrame.data.local

import android.content.Context
import android.content.SharedPreferences
import cl.louaraya.macrame.data.remote.RetrofitClient

/**
 * Gestor seguro de sesión y preferencias de sincronización.
 */
class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("lou_araya_session_v2", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_CORREO = "usuario_correo"
        private const val KEY_USUARIO = "usuario_username"
        private const val KEY_NOMBRE = "usuario_nombre"
        private const val KEY_APELLIDO = "usuario_apellido"
        private const val KEY_ROL = "usuario_rol"
        private const val KEY_FOTO = "usuario_foto"
        private const val KEY_BASE_URL = "backend_base_url"
        private const val KEY_MODO_OFFLINE = "modo_offline_activo"
    }

    fun guardarSesion(token: String, correo: String, usuario: String, nombre: String, apellido: String, rol: String, foto: String? = null) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_CORREO, correo)
            .putString(KEY_USUARIO, usuario)
            .putString(KEY_NOMBRE, nombre)
            .putString(KEY_APELLIDO, apellido)
            .putString(KEY_ROL, rol)
            .putString(KEY_FOTO, foto)
            .apply()
    }

    fun cerrarSesion() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_CORREO)
            .remove(KEY_USUARIO)
            .remove(KEY_NOMBRE)
            .remove(KEY_APELLIDO)
            .remove(KEY_ROL)
            .remove(KEY_FOTO)
            .apply()
    }

    fun haySesion(): Boolean = getToken()?.let { it.isNotBlank() && !it.startsWith("local_") } == true

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getCorreo(): String? = prefs.getString(KEY_CORREO, null)

    fun getUsuario(): String? = prefs.getString(KEY_USUARIO, null)

    fun getNombre(): String? = prefs.getString(KEY_NOMBRE, null)

    fun getApellido(): String? = prefs.getString(KEY_APELLIDO, null)

    fun getRol(): String? = prefs.getString(KEY_ROL, null)

    fun esAdmin(): Boolean = getRol().equals("ADMIN", ignoreCase = true)

    fun getFoto(): String? = prefs.getString(KEY_FOTO, null)

    fun setBaseUrl(url: String) {
        prefs.edit().putString(KEY_BASE_URL, url).apply()
    }

    fun getBaseUrl(): String {
        return prefs.getString(KEY_BASE_URL, null) ?: RetrofitClient.defaultForDevice()
    }

    fun setModoOffline(activo: Boolean) {
        prefs.edit().putBoolean(KEY_MODO_OFFLINE, activo).apply()
    }

    fun esModoOffline(): Boolean = prefs.getBoolean(KEY_MODO_OFFLINE, false)
}
