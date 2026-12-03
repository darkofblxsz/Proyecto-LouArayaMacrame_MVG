package cl.louaraya.macrame.data.repository

import android.content.Context
import cl.louaraya.macrame.data.local.LocalCacheDb
import cl.louaraya.macrame.data.local.SessionManager
import cl.louaraya.macrame.data.remote.*
import cl.louaraya.macrame.model.ProductoLocal
import cl.louaraya.macrame.model.SolicitudLocal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Repositorio central de sincronización offline-first.
 * Conecta Android con el Backend Spring Boot y mantiene caché local en SQLite.
 */
class SincronizadorRepository internal constructor(
    private val context: Context,
    private val apiForTests: LouArayaApi? = null,
    private val autoSync: Boolean = true
) {
    companion object {
        @Volatile private var shared: SincronizadorRepository? = null
        fun get(context: Context): SincronizadorRepository = shared ?: synchronized(this) {
            shared ?: SincronizadorRepository(context.applicationContext).also { shared = it }
        }
    }

    private val sessionManager = SessionManager(context)
    private val localDb = LocalCacheDb(context)
    private val scope = CoroutineScope(Dispatchers.IO)
    private val syncMutex = Mutex()
    private val _connectionMessage = MutableStateFlow("Sin comprobar")
    val connectionMessage = _connectionMessage.asStateFlow()

    private val _productosFlow = MutableStateFlow<List<ProductoLocal>>(emptyList())
    val productosFlow: StateFlow<List<ProductoLocal>> = _productosFlow.asStateFlow()

    private val _solicitudesFlow = MutableStateFlow<List<SolicitudLocal>>(emptyList())
    val solicitudesFlow: StateFlow<List<SolicitudLocal>> = _solicitudesFlow.asStateFlow()

    private val _favoritosFlow = MutableStateFlow<Set<Int>>(emptySet())
    val favoritosFlow: StateFlow<Set<Int>> = _favoritosFlow.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _isOffline = MutableStateFlow(true)
    val isOffline: StateFlow<Boolean> = _isOffline.asStateFlow()

    private val _dashboardStats = MutableStateFlow<DashboardStatsDto?>(null)
    val dashboardStats: StateFlow<DashboardStatsDto?> = _dashboardStats.asStateFlow()

    private fun api(): LouArayaApi {
        return apiForTests ?: RetrofitClient.getApi(
            context = context,
            tokenProvider = { sessionManager.getToken() },
            baseUrl = sessionManager.getBaseUrl()
        )
    }

    init {
        // 1. Cargar caché local de inmediato para que la UI responda instantáneamente
        cargarDesdeCacheLocal()

        // 3. Sincronizar en segundo plano con el servidor
        if (autoSync) sincronizarTodo()
    }

    private fun cargarDesdeCacheLocal() {
        val cachedProductos = localDb.obtenerProductos()
        val cachedSolicitudes = localDb.obtenerSolicitudes()
        val cachedFavoritos = localDb.obtenerFavoritos()

        if (cachedProductos.isNotEmpty()) _productosFlow.value = cachedProductos
        if (sessionManager.haySesion() && cachedSolicitudes.isNotEmpty()) _solicitudesFlow.value = cachedSolicitudes
        if (sessionManager.haySesion() && cachedFavoritos.isNotEmpty()) _favoritosFlow.value = cachedFavoritos
    }

    fun sincronizarTodo() { scope.launch { sincronizarAhora() } }

    suspend fun sincronizarAhora() = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            _isSyncing.value = true
            try {
                sincronizarProductosInternal()
                _isOffline.value = false
                if (sessionManager.haySesion()) {
                    sincronizarSolicitudesInternal()
                    sincronizarFavoritosInternal()
                    if (sessionManager.esAdmin()) sincronizarDashboardInternal()
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                _isOffline.value = true
                _connectionMessage.value = e.message ?: "No se pudo conectar"
            } finally { _isSyncing.value = false }
        }
    }

    private suspend fun sincronizarProductosInternal() {
        val resp = api().listarProductos()
        val body = resp.body()
        if (!resp.isSuccessful || body == null) error("Catálogo: HTTP ${resp.code()}")
        val remotos = body.map { dto ->
            ProductoLocal(dto.id, dto.codigo, dto.nombre, dto.categoria, dto.material,
                dto.dimensiones, dto.precio, dto.stock, dto.imagenKey, dto.fotos)
        }
        localDb.guardarProductos(remotos)
        _productosFlow.value = remotos
        _connectionMessage.value = "Conectado · ${remotos.size} productos"
        _isOffline.value = false
    }

    private suspend fun sincronizarSolicitudesInternal() {
        try {
            val resp = api().listarSolicitudes()
            if (resp.isSuccessful && resp.body() != null) {
                val remotas = resp.body()!!.map { dto ->
                    SolicitudLocal(
                        id = dto.id,
                        correo = dto.correoCliente,
                        productoId = dto.productoId,
                        producto = dto.productoNombre,
                        codigo = dto.productoCodigo,
                        unidades = dto.unidades,
                        fecha = dto.fechaRequerida,
                        comentario = dto.comentario ?: "",
                        estado = when (dto.estado.uppercase()) {
                            "PENDIENTE" -> "Pendiente"
                            "REVISION" -> "Pendiente"
                            "APROBADA" -> "Confirmado"
                            "ELABORACION", "LISTA" -> "En preparación"
                            "ENTREGADA" -> "Entregado"
                            "CANCELADA" -> "Cancelado"
                            else -> dto.estado
                        },
                        creada = dto.creadaEnMillis,
                        personalizada = dto.personalizada,
                        color = dto.color,
                        material = dto.material
                    )
                }
                localDb.guardarSolicitudes(remotas)
                _solicitudesFlow.value = remotas
            }
        } catch (e: CancellationException) { throw e } catch (_: Exception) {
            // El catálogo tiene su propio estado de conexión.
        }
    }

    private suspend fun sincronizarFavoritosInternal() {
        try {
            val resp = api().listarFavoritos()
            if (resp.isSuccessful && resp.body() != null) {
                val favs = resp.body()!!
                localDb.guardarFavoritos(favs)
                _favoritosFlow.value = favs
            }
        } catch (e: CancellationException) { throw e } catch (_: Exception) {
            // El catálogo tiene su propio estado de conexión.
        }
    }

    private suspend fun sincronizarDashboardInternal() {
        try {
            val resp = api().dashboardStats()
            if (resp.isSuccessful && resp.body() != null) {
                _dashboardStats.value = resp.body()
            }
        } catch (e: CancellationException) { throw e } catch (_: Exception) {
            // Ignorar en offline
        }
    }

    // ==========================================
    // OPERACIONES DE USUARIO Y AUTENTICACIÓN
    // ==========================================

    suspend fun iniciarSesion(identificador: String, clave: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val resp = api().login(LoginRequestDto(identificador.trim(), clave))
            val data = resp.body()
            if (!resp.isSuccessful || data == null) {
                Result.failure(Exception("Inicio de sesión rechazado (HTTP ${resp.code()})"))
            } else {
                sessionManager.guardarSesion(data.token, data.correo, data.usuario, data.nombre,
                    data.apellido, data.rol, data.fotoUrl)
                if (autoSync) sincronizarTodo()
                Result.success(if (data.rol == "ADMIN") "Bienvenido administrador" else "Inicio de sesión correcto")
            }
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { Result.failure(Exception("Sin conexión al servidor: ${e.message}")) }
    }

    fun cerrarSesion() {
        sessionManager.cerrarSesion()
        _solicitudesFlow.value = emptyList()
        _favoritosFlow.value = emptySet()
        _dashboardStats.value = null
        localDb.guardarSolicitudes(emptyList())
        localDb.guardarFavoritos(emptySet())
    }

    suspend fun registrar(correo: String, contrasena: String, nombre: String, apellido: String,
        usuario: String, telefono: String, fechaNacimiento: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val resp = api().registro(RegistroRequestDto(correo, contrasena, nombre, apellido, usuario, telefono, fechaNacimiento))
            if (resp.isSuccessful && resp.body() != null) Result.success("Cuenta creada en el servidor. Ahora inicia sesión.")
            else Result.failure(Exception("Registro rechazado (HTTP ${resp.code()})"))
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { Result.failure(Exception("Sin conexión al servidor: ${e.message}")) }
    }

    // ==========================================
    // OPERACIONES DE SOLICITUDES Y ENCARGOS
    // ==========================================

    suspend fun crearSolicitud(productoId: Int, unidades: Int, fecha: String, comentario: String,
        personalizada: Boolean, color: String, material: String): Result<String> = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            if (!sessionManager.haySesion()) return@withLock Result.failure(Exception("Inicia sesión para encargar"))
            try {
                val resp = api().crearSolicitud(CrearSolicitudRequestDto(productoId, unidades, fecha, comentario,
                    personalizada, color, material, "Original"))
                if (!resp.isSuccessful) return@withLock Result.failure(Exception("Solicitud rechazada (HTTP ${resp.code()})"))
                sincronizarSolicitudesInternal()
                Result.success("Solicitud creada en el servidor")
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { Result.failure(Exception("No se pudo confirmar la solicitud: ${e.message}")) }
        }
    }

    suspend fun cambiarEstadoSolicitud(id: String, nuevoEstado: String, nota: String?): Result<String> = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            val estado = when (nuevoEstado) {
                "Confirmado" -> "APROBADA"
                "En preparación" -> "ELABORACION"
                "Entregado" -> "ENTREGADA"
                "Cancelado" -> "CANCELADA"
                else -> nuevoEstado.uppercase()
            }
            try {
                val resp = api().cambiarEstadoSolicitud(id, CambiarEstadoSolicitudRequestDto(estado, nota))
                if (!resp.isSuccessful) return@withLock Result.failure(Exception("Estado rechazado (HTTP ${resp.code()})"))
                sincronizarSolicitudesInternal()
                try { sincronizarProductosInternal() } catch (e: CancellationException) { throw e }
                catch (_: Exception) { _connectionMessage.value = "Actualiza el stock del catálogo" }
                Result.success("Estado actualizado en el servidor")
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { Result.failure(Exception("No se pudo confirmar el estado: ${e.message}")) }
        }
    }

    suspend fun establecerFavoritos(ids: Set<Int>): Result<Unit> = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            try {
                if (!sessionManager.haySesion()) {
                    _favoritosFlow.value = ids
                    return@withLock Result.success(Unit)
                }
                val resp = api().listarFavoritos()
                val actuales = resp.body()
                if (!resp.isSuccessful || actuales == null) error("Favoritos: HTTP ${resp.code()}")
                for (id in (actuales - ids) + (ids - actuales)) {
                    val cambio = api().alternarFavorito(id)
                    if (!cambio.isSuccessful) error("Favoritos: HTTP ${cambio.code()}")
                }
                sincronizarFavoritosInternal()
                Result.success(Unit)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { Result.failure(e) }
        }
    }

    // ==========================================
    // OPERACIONES DE PRODUCTOS (ADMIN)
    // ==========================================

    suspend fun guardarProducto(producto: ProductoLocal): Result<String> = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            try {
                val req = ProductoRequestDto(producto.codigo, producto.nombre, producto.categoria,
                    producto.material, producto.dimensiones, producto.precio, producto.stock,
                    producto.imagenKey, producto.fotos)
                val resp = if (producto.id > 0) api().actualizarProducto(producto.id, req) else api().crearProducto(req)
                if (!resp.isSuccessful) return@withLock Result.failure(Exception("No se guardó el producto (HTTP ${resp.code()})"))
                try { sincronizarProductosInternal() } catch (e: CancellationException) { throw e }
                catch (e: Exception) { _isOffline.value = true; _connectionMessage.value = "Guardado en servidor; actualiza el catálogo" }
                Result.success("Producto guardado en PostgreSQL")
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { Result.failure(Exception("No se pudo confirmar el guardado: ${e.message}")) }
        }
    }

    suspend fun eliminarProducto(id: Int): Result<String> = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            try {
                val resp = api().eliminarProducto(id)
                if (!resp.isSuccessful) return@withLock Result.failure(Exception("No se eliminó el producto (HTTP ${resp.code()})"))
                try { sincronizarProductosInternal() } catch (e: CancellationException) { throw e }
                catch (e: Exception) { _isOffline.value = true; _connectionMessage.value = "Eliminado en servidor; actualiza el catálogo" }
                Result.success("Producto eliminado del servidor")
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { Result.failure(Exception("No se pudo confirmar la eliminación: ${e.message}")) }
        }
    }
}
