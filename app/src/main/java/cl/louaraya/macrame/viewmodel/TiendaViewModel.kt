package cl.louaraya.macrame.viewmodel

import android.app.Application
import cl.louaraya.macrame.data.local.SessionManager
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.json.JSONObject
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.*
import cl.louaraya.macrame.data.repository.SincronizadorRepository
import cl.louaraya.macrame.model.*
import cl.louaraya.macrame.repository.AlmacenLocal
import cl.louaraya.macrame.repository.ImagenesCampanasRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel principal con arquitectura MVVM y sincronización backend + offline-first.
 */
class TiendaViewModel(application: Application, private val savedState: SavedStateHandle) : AndroidViewModel(application) {

    private val repository = AlmacenLocal(application)
    private val session = SessionManager(application)
    var serverUrl by mutableStateOf(session.getBaseUrl())
        private set
    val connectionMessage get() = sincronizador.connectionMessage
    var authBusy by mutableStateOf(false)
        private set
    private val imagenesRepository = ImagenesCampanasRepository(application)
    val sincronizador = SincronizadorRepository.get(application)

    // Flujos reactivos de sincronización y estado de red
    val productosFlow: StateFlow<List<ProductoLocal>> = sincronizador.productosFlow
    val solicitudesFlow: StateFlow<List<SolicitudLocal>> = sincronizador.solicitudesFlow
    val favoritosFlow: StateFlow<Set<Int>> = sincronizador.favoritosFlow
    val isSyncing: StateFlow<Boolean> = sincronizador.isSyncing
    val isOffline: StateFlow<Boolean> = sincronizador.isOffline
    val dashboardStats = sincronizador.dashboardStats

    private var pantallaActualState by mutableStateOf(if (session.haySesion()) (if (session.esAdmin()) "admin" else "inicio") else "bienvenida")
    var pantallaActual: String
        get() = pantallaActualState
        set(value) { pantallaActualState = value; savedState["pantallaActual"] = value }

    private var correoSesionState by mutableStateOf(session.getCorreo()?.takeIf { session.haySesion() })
    var correoSesion: String?
        get() = correoSesionState
        set(value) { correoSesionState = value; savedState["correoSesion"] = value }

    private var correoState by mutableStateOf(savedState.get<String>("correo") ?: "")
    var correo: String
        get() = correoState
        set(value) { correoState = value; savedState["correo"] = value }

    private var confirmarCorreoState by mutableStateOf(savedState.get<String>("confirmarCorreo") ?: "")
    var confirmarCorreo: String
        get() = confirmarCorreoState
        set(value) { confirmarCorreoState = value; savedState["confirmarCorreo"] = value }

    private var contrasenaState by mutableStateOf(savedState.get<String>("contrasena") ?: "")
    var contrasena: String
        get() = contrasenaState
        set(value) { contrasenaState = value; savedState["contrasena"] = value }

    private var confirmarContrasenaState by mutableStateOf(savedState.get<String>("confirmarContrasena") ?: "")
    var confirmarContrasena: String
        get() = confirmarContrasenaState
        set(value) { confirmarContrasenaState = value; savedState["confirmarContrasena"] = value }

    private var nombreState by mutableStateOf(savedState.get<String>("nombre") ?: "")
    var nombre: String
        get() = nombreState
        set(value) { nombreState = value; savedState["nombre"] = value }

    private var apellidoState by mutableStateOf(savedState.get<String>("apellido") ?: "")
    var apellido: String
        get() = apellidoState
        set(value) { apellidoState = value; savedState["apellido"] = value }

    private var fechaNacimientoState by mutableStateOf(savedState.get<String>("fechaNacimiento") ?: "")
    var fechaNacimiento: String
        get() = fechaNacimientoState
        set(value) { fechaNacimientoState = value; savedState["fechaNacimiento"] = value }

    private var usuarioState by mutableStateOf(savedState.get<String>("usuario") ?: "")
    var usuario: String
        get() = usuarioState
        set(value) { usuarioState = value; savedState["usuario"] = value }

    private var codigoPaisState by mutableStateOf(savedState.get<String>("codigoPais") ?: "+56")
    var codigoPais: String
        get() = codigoPaisState
        set(value) { codigoPaisState = value; savedState["codigoPais"] = value }

    private var telefonoState by mutableStateOf(savedState.get<String>("telefono") ?: "")
    var telefono: String
        get() = telefonoState
        set(value) { telefonoState = value; savedState["telefono"] = value }

    private var aceptaTerminosState by mutableStateOf(savedState.get<Boolean>("aceptaTerminos") ?: false)
    var aceptaTerminos: Boolean
        get() = aceptaTerminosState
        set(value) { aceptaTerminosState = value; savedState["aceptaTerminos"] = value }

    var avisoPendiente by mutableStateOf<String?>(null)
    var correoAvisoPendiente by mutableStateOf<String?>(null)
    var avisoDetalle by mutableStateOf<String?>(null)
    var categoriaInicio by mutableStateOf("Todas")

    fun limpiarRegistro() {
        correo = ""
        confirmarCorreo = ""
        contrasena = ""
        confirmarContrasena = ""
        nombre = ""
        apellido = ""
        fechaNacimiento = ""
        usuario = ""
        codigoPais = "+56"
        telefono = ""
        aceptaTerminos = false
    }

    fun refrescarSincronizacion() {
        sincronizador.sincronizarTodo()
    }

    suspend fun sincronizarAhora() = sincronizador.sincronizarAhora()

    fun configurarServidor(valor: String): String? {
        val url = valor.trim().toHttpUrlOrNull() ?: return "Ingresa una URL válida (http://IP:8080/)"
        if (url.encodedPath != "/" || url.query != null || url.fragment != null || url.username.isNotEmpty() || url.password.isNotEmpty())
            return "Usa únicamente la dirección base del servidor"
        val nueva = url.toString()
        if (nueva != serverUrl) {
            cerrarSesion()
            session.setBaseUrl(nueva)
            serverUrl = nueva
        }
        refrescarSincronizacion()
        return null
    }

    fun iniciarSesion(identificador: String, clave: String, alTerminar: (String) -> Unit) {
        if (authBusy) return
        authBusy = true
        viewModelScope.launch {
            try {
                val resultado = sincronizador.iniciarSesion(identificador, clave)
                if (resultado.isSuccess) {
                    correoSesion = session.getCorreo()
                    pantallaActual = if (session.esAdmin()) "admin" else "inicio"
                }
                alTerminar(resultado.getOrElse { it.message ?: "Error de autenticación" })
            } finally { authBusy = false }
        }
    }

    fun cerrarSesion() {
        correoSesion = null
        sincronizador.cerrarSesion()
        pantallaActual = "login"
    }

    fun crearCuenta(alTerminar: (String) -> Unit) {
        if (authBusy) return
        val errores = erroresRegistro(correo, confirmarCorreo, contrasena, confirmarContrasena,
            nombre, apellido, fechaNacimiento, usuario, codigoPais, telefono, aceptaTerminos)
        if (errores.isNotEmpty()) { alTerminar(errores.values.first()); return }
        authBusy = true
        viewModelScope.launch {
            try {
                val resultado = sincronizador.registrar(correo.trim().lowercase(), contrasena,
                    nombre.trim(), apellido.trim(), usuario.trim(), codigoPais + telefono.trim(), fechaNacimiento.trim())
                if (resultado.isSuccess) { limpiarRegistro(); pantallaActual = "login" }
                alTerminar(resultado.getOrElse { it.message ?: "Error de registro" })
            } finally { authBusy = false }
        }
    }

    fun favoritos(): Set<Int> = favoritosFlow.value

    fun guardarFavoritos(ids: Set<Int>) {
        viewModelScope.launch { sincronizador.establecerFavoritos(ids) }
    }

    fun cuentasAdmin() = repository.cuentasAdmin(correoSesion ?: "")
    fun guardarCuentaAdmin(original: String?, correo: String, usuario: String, nombre: String, apellido: String, telefono: String, clave: String) =
        repository.guardarCuentaAdmin(correoSesion ?: "", original, correo, usuario, nombre, apellido, telefono, clave)
    fun eliminarCuentaAdmin(correo: String) = repository.eliminarCuentaAdmin(correoSesion ?: "", correo)
    fun perfil(): JSONObject? = correoSesion?.let { correo ->
        (repository.perfil(correo) ?: JSONObject()).apply {
            put("correo", correo); put("usuario", session.getUsuario())
            put("nombre", session.getNombre()); put("apellido", session.getApellido())
            put("rol", session.getRol()); put("foto", session.getFoto() ?: "")
        }
    }
    fun actualizarPerfil(nombre: String, apellido: String, telefono: String, foto: String, actual: String, nueva: String) =
        correoSesion?.let { repository.actualizarPerfil(it, nombre, apellido, telefono, foto, actual, nueva) } ?: "Inicia sesión."

    fun productos(): List<ProductoLocal> = productosFlow.value

    fun guardarProducto(producto: ProductoLocal, alTerminar: (Result<String>) -> Unit) {
        viewModelScope.launch { alTerminar(sincronizador.guardarProducto(producto)) }
    }

    fun eliminarProducto(id: Int, alTerminar: (Result<String>) -> Unit) {
        viewModelScope.launch { alTerminar(sincronizador.eliminarProducto(id)) }
    }

    fun siguienteIdProducto() = (productosFlow.value.maxOfOrNull { it.id } ?: 0) + 1
    fun campanas() = repository.campanas()
    fun guardarCampanas(campanas: List<Campana>) = repository.guardarCampanas(campanas)
    fun autenticar(identificador: String, password: String) = repository.autenticar(identificador, password)
    fun correoDeIdentificador(identificador: String) = repository.correoDeIdentificador(identificador)
    fun registrar(email: String, password: String, nombre: String, usuario: String, apellido: String, fechaNacimiento: String, telefono: String) =
        repository.registrar(email, password, nombre, usuario, apellido, fechaNacimiento, telefono)
    fun imagenesCampanas() = imagenesRepository.leer()
    fun guardarImagenesCampanas(json: String) = imagenesRepository.guardar(json)
}
