package cl.louaraya.macrame.data.remote

import com.google.gson.annotations.SerializedName

// =========================================================================
// MODELOS DE TRANSFERENCIA REMOTA (DTOs) — ANDROID <-> SPRING BOOT
// =========================================================================

data class LoginRequestDto(
    @SerializedName("identificador") val identificador: String,
    @SerializedName("contrasena") val contrasena: String
)

data class RegistroRequestDto(
    @SerializedName("correo") val correo: String,
    @SerializedName("contrasena") val contrasena: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("apellido") val apellido: String,
    @SerializedName("usuario") val usuario: String,
    @SerializedName("telefono") val telefono: String?,
    @SerializedName("fechaNacimiento") val fechaNacimiento: String?
)

data class AuthResponseDto(
    @SerializedName("token") val token: String,
    @SerializedName("tipo") val tipo: String,
    @SerializedName("id") val id: Long,
    @SerializedName("correo") val correo: String,
    @SerializedName("usuario") val usuario: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("apellido") val apellido: String,
    @SerializedName("rol") val rol: String,
    @SerializedName("fotoUrl") val fotoUrl: String?
)

data class PerfilResponseDto(
    @SerializedName("id") val id: Long,
    @SerializedName("correo") val correo: String,
    @SerializedName("usuario") val usuario: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("apellido") val apellido: String,
    @SerializedName("telefono") val telefono: String?,
    @SerializedName("fechaNacimiento") val fechaNacimiento: String?,
    @SerializedName("rol") val rol: String,
    @SerializedName("fotoUrl") val fotoUrl: String?
)

data class ActualizarPerfilRequestDto(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("apellido") val apellido: String,
    @SerializedName("telefono") val telefono: String?,
    @SerializedName("fotoUrl") val fotoUrl: String?,
    @SerializedName("contrasenaActual") val contrasenaActual: String? = null,
    @SerializedName("nuevaContrasena") val nuevaContrasena: String? = null
)

data class ProductoDto(
    @SerializedName("id") val id: Int,
    @SerializedName("codigo") val codigo: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("categoria") val categoria: String,
    @SerializedName("material") val material: String,
    @SerializedName("dimensiones") val dimensiones: String,
    @SerializedName("precio") val precio: Int,
    @SerializedName("stock") val stock: Int,
    @SerializedName("imagenKey") val imagenKey: String,
    @SerializedName("fotos") val fotos: List<String>
)

data class ProductoRequestDto(
    @SerializedName("codigo") val codigo: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("categoria") val categoria: String,
    @SerializedName("material") val material: String,
    @SerializedName("dimensiones") val dimensiones: String,
    @SerializedName("precio") val precio: Int,
    @SerializedName("stock") val stock: Int,
    @SerializedName("imagenKey") val imagenKey: String,
    @SerializedName("fotos") val fotos: List<String>
)

data class CrearSolicitudRequestDto(
    @SerializedName("productoId") val productoId: Int,
    @SerializedName("unidades") val unidades: Int,
    @SerializedName("fechaRequerida") val fechaRequerida: String,
    @SerializedName("comentario") val comentario: String?,
    @SerializedName("personalizada") val personalizada: Boolean,
    @SerializedName("color") val color: String,
    @SerializedName("material") val material: String,
    @SerializedName("medidas") val medidas: String
)

data class CambiarEstadoSolicitudRequestDto(
    @SerializedName("nuevoEstado") val nuevoEstado: String,
    @SerializedName("nota") val nota: String?
)

data class SolicitudDto(
    @SerializedName("id") val id: String,
    @SerializedName("correoCliente") val correoCliente: String,
    @SerializedName("clienteNombre") val clienteNombre: String,
    @SerializedName("productoId") val productoId: Int,
    @SerializedName("productoNombre") val productoNombre: String,
    @SerializedName("productoCodigo") val productoCodigo: String,
    @SerializedName("unidades") val unidades: Int,
    @SerializedName("fechaRequerida") val fechaRequerida: String,
    @SerializedName("comentario") val comentario: String?,
    @SerializedName("estado") val estado: String,
    @SerializedName("personalizada") val personalizada: Boolean,
    @SerializedName("color") val color: String,
    @SerializedName("material") val material: String,
    @SerializedName("medidas") val medidas: String,
    @SerializedName("precioEstimado") val precioEstimado: Int?,
    @SerializedName("creadaEnMillis") val creadaEnMillis: Long
)

data class MensajeDto(
    @SerializedName("id") val id: Long,
    @SerializedName("emisorId") val emisorId: Long,
    @SerializedName("emisorNombre") val emisorNombre: String,
    @SerializedName("esAdmin") val esAdmin: Boolean,
    @SerializedName("contenido") val contenido: String,
    @SerializedName("fecha") val fecha: String
)

data class MensajeRequestDto(
    @SerializedName("contenido") val contenido: String
)

data class PromocionDto(
    @SerializedName("id") val id: Long,
    @SerializedName("titulo") val titulo: String,
    @SerializedName("mensaje") val mensaje: String,
    @SerializedName("tipo") val tipo: String,
    @SerializedName("finMillis") val finMillis: Long,
    @SerializedName("activa") val activa: Boolean
)

data class FeriaDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("tipo") val tipo: String,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("fechaFin") val fechaFin: String,
    @SerializedName("lugar") val lugar: String,
    @SerializedName("latitud") val latitud: Double,
    @SerializedName("longitud") val longitud: Double,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("estaInscrito") val estaInscrito: Boolean,
    @SerializedName("totalInscritos") val totalInscritos: Long
)

data class NotificacionDto(
    @SerializedName("id") val id: String,
    @SerializedName("titulo") val titulo: String,
    @SerializedName("mensaje") val mensaje: String,
    @SerializedName("leida") val leida: Boolean,
    @SerializedName("tipo") val tipo: String?,
    @SerializedName("fechaMillis") val fechaMillis: Long
)

data class DashboardStatsDto(
    @SerializedName("totalProductos") val totalProductos: Int,
    @SerializedName("productosDisponibles") val productosDisponibles: Int,
    @SerializedName("stockBajo") val stockBajo: Int,
    @SerializedName("solicitudesPendientes") val solicitudesPendientes: Long,
    @SerializedName("solicitudesConfirmadas") val solicitudesConfirmadas: Long,
    @SerializedName("totalClientes") val totalClientes: Long
)

data class MensajeGenericoDto(
    @SerializedName("exito") val exito: Boolean,
    @SerializedName("mensaje") val mensaje: String
)
