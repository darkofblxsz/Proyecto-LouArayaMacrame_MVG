package cl.louaraya.macrame.data.remote

import retrofit2.Response
import retrofit2.http.*

interface LouArayaApi {

    // ==========================================
    // AUTENTICACIÓN Y PERFIL
    // ==========================================

    @POST("api/auth/login")
    suspend fun login(@Body req: LoginRequestDto): Response<AuthResponseDto>

    @POST("api/auth/registro")
    suspend fun registro(@Body req: RegistroRequestDto): Response<AuthResponseDto>

    @GET("api/auth/perfil")
    suspend fun obtenerPerfil(): Response<PerfilResponseDto>

    @PUT("api/auth/perfil")
    suspend fun actualizarPerfil(@Body req: ActualizarPerfilRequestDto): Response<PerfilResponseDto>

    // ==========================================
    // PRODUCTOS Y CATÁLOGO
    // ==========================================

    @GET("api/productos")
    suspend fun listarProductos(@Query("q") q: String? = null): Response<List<ProductoDto>>

    @GET("api/productos/{id}")
    suspend fun detalleProducto(@Path("id") id: Int): Response<ProductoDto>

    @POST("api/productos")
    suspend fun crearProducto(@Body req: ProductoRequestDto): Response<ProductoDto>

    @PUT("api/productos/{id}")
    suspend fun actualizarProducto(@Path("id") id: Int, @Body req: ProductoRequestDto): Response<ProductoDto>

    @DELETE("api/productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Int): Response<MensajeGenericoDto>

    // ==========================================
    // FAVORITOS
    // ==========================================

    @GET("api/favoritos")
    suspend fun listarFavoritos(): Response<Set<Int>>

    @POST("api/favoritos/{productoId}")
    suspend fun alternarFavorito(@Path("productoId") productoId: Int): Response<Map<String, Any>>

    // ==========================================
    // SOLICITUDES Y ENCARGOS
    // ==========================================

    @POST("api/solicitudes")
    suspend fun crearSolicitud(@Body req: CrearSolicitudRequestDto): Response<SolicitudDto>

    @GET("api/solicitudes")
    suspend fun listarSolicitudes(@Query("estado") estado: String? = null): Response<List<SolicitudDto>>

    @GET("api/solicitudes/{id}")
    suspend fun detalleSolicitud(@Path("id") id: String): Response<SolicitudDto>

    @PUT("api/solicitudes/{id}/estado")
    suspend fun cambiarEstadoSolicitud(
        @Path("id") id: String,
        @Body req: CambiarEstadoSolicitudRequestDto
    ): Response<SolicitudDto>

    @POST("api/solicitudes/{id}/mensajes")
    suspend fun enviarMensaje(
        @Path("id") id: String,
        @Body req: MensajeRequestDto
    ): Response<MensajeDto>

    @GET("api/solicitudes/{id}/mensajes")
    suspend fun listarMensajes(@Path("id") id: String): Response<List<MensajeDto>>

    // ==========================================
    // PROMOCIONES, FERIAS, NOTIFICACIONES Y DASHBOARD
    // ==========================================

    @GET("api/promociones")
    suspend fun promocionesActivas(): Response<List<PromocionDto>>

    @POST("api/promociones")
    suspend fun crearPromocion(@Body req: PromocionDto): Response<PromocionDto>

    @DELETE("api/promociones/{id}")
    suspend fun eliminarPromocion(@Path("id") id: Long): Response<MensajeGenericoDto>

    @GET("api/ferias")
    suspend fun listarFerias(): Response<List<FeriaDto>>

    @POST("api/ferias/{id}/inscribir")
    suspend fun alternarInscripcionFeria(@Path("id") id: Int): Response<Map<String, Any>>

    @GET("api/notificaciones")
    suspend fun listarNotificaciones(): Response<List<NotificacionDto>>

    @PUT("api/notificaciones/{id}/leida")
    suspend fun marcarNotificacionLeida(@Path("id") id: String): Response<Unit>

    @PUT("api/notificaciones/marcar-todas-leidas")
    suspend fun marcarTodasNotificacionesLeidas(): Response<Unit>

    @GET("api/admin/dashboard")
    suspend fun dashboardStats(): Response<DashboardStatsDto>
}
