package cl.louaraya.macrame

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import cl.louaraya.macrame.data.local.SessionManager
import cl.louaraya.macrame.data.repository.SincronizadorRepository
import cl.louaraya.macrame.data.remote.*
import cl.louaraya.macrame.model.ProductoLocal
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** API HTTP real de Retrofit contra servidor local simulado, sin Docker ni datos de producción. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RepositorioApiTest {
    private lateinit var server: MockWebServer
    private lateinit var repo: SincronizadorRepository
    private lateinit var sesion: SessionManager
    private lateinit var api: LouArayaApi
    private val producto = """{"id":11,"codigo":"MAC-012","nombre":"Mandala","categoria":"Hogar","material":"Lana","dimensiones":"60x80 cm","precio":24990,"stock":15,"imagenKey":"hogar","fotos":[]}"""
    private val auth = """{"token":"jwt-prueba","tipo":"Bearer","id":1,"correo":"admin@example.com","usuario":"admin","nombre":"Ana","apellido":"Prueba","rol":"ADMIN","fotoUrl":null}"""
    private val solicitud = """{"id":"s1","correoCliente":"admin@example.com","clienteNombre":"Ana","productoId":11,"productoNombre":"Mandala","productoCodigo":"MAC-012","unidades":1,"fechaRequerida":"2030-01-01","comentario":null,"estado":"APROBADA","personalizada":false,"color":"Original","material":"Lana","medidas":"60 cm","precioEstimado":24990,"creadaEnMillis":1234}"""
    private fun respuesta(body: String, code: Int = 200) { server.enqueue(MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body)) }
    private fun peticion(method: String, path: String): okhttp3.mockwebserver.RecordedRequest {
        val request = requireNotNull(server.takeRequest(5, TimeUnit.SECONDS)) { "No llegó $method $path" }
        assertEquals(method, request.method); assertEquals(path, request.path); return request
    }
    @Before fun preparar() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("lou_araya_cache_v2.db")
        sesion = SessionManager(context); sesion.cerrarSesion()
        server = MockWebServer(); server.start()
        val client = OkHttpClient.Builder().addInterceptor(AuthInterceptor { sesion.getToken() }).callTimeout(5, TimeUnit.SECONDS).build()
        api = Retrofit.Builder().baseUrl(server.url("/")).client(client).addConverterFactory(GsonConverterFactory.create()).build().create(LouArayaApi::class.java)
        repo = SincronizadorRepository(context, api, autoSync = false)
    }
    @After fun terminar() { sesion.cerrarSesion(); server.shutdown() }
    private fun autenticar() { sesion.guardarSesion("jwt-prueba", "admin@example.com", "admin", "Ana", "Prueba", "ADMIN") }
    private fun local(id: Int = 0) = ProductoLocal(id,"MAC-012","Mandala","Hogar","Lana","60x80 cm",24990,15,"hogar")
    @Test fun loginGuardaTokenYRol() = runBlocking {
        respuesta(auth)
        assertTrue(repo.iniciarSesion(" admin@example.com ", "clave1234").isSuccess)
        assertEquals("jwt-prueba", sesion.getToken()); assertTrue(sesion.esAdmin())
        val req = peticion("POST", "/api/auth/login")
        assertNull(req.getHeader("Authorization")); assertTrue(req.body.readUtf8().contains("admin@example.com"))
        repo.cerrarSesion(); assertFalse(sesion.haySesion())
    }
    @Test fun loginYRegistroRechazadosNoCreanSesion() = runBlocking {
        respuesta("{}",401); assertTrue(repo.iniciarSesion("mal","mal").isFailure); peticion("POST","/api/auth/login")
        respuesta("{}",400); assertTrue(repo.registrar("mal","x","A","B","ab","+56","01/01/2000").isFailure); peticion("POST","/api/auth/registro")
        assertFalse(sesion.haySesion())
        respuesta(auth); assertTrue(repo.registrar("a@example.com","clave1234","A","B","ab","+56912345678","01/01/2000").isSuccess); peticion("POST","/api/auth/registro")
        assertFalse(sesion.haySesion())
    }
    @Test fun catalogoSeActualizaYConservaCacheEnError() = runBlocking {
        respuesta("[$producto]"); repo.sincronizarAhora(); peticion("GET","/api/productos")
        assertEquals(listOf(local(11)), repo.productosFlow.value); assertFalse(repo.isOffline.value)
        respuesta("{}",503); repo.sincronizarAhora(); peticion("GET","/api/productos")
        assertTrue(repo.isOffline.value); assertFalse(repo.isSyncing.value); assertEquals(11,repo.productosFlow.value.single().id)
        respuesta("[]"); repo.sincronizarAhora(); peticion("GET","/api/productos"); assertTrue(repo.productosFlow.value.isEmpty())
    }
    @Test fun crudUsaMetodosCorrectosYActualizaCatalogo() = runBlocking {
        autenticar(); respuesta(producto); respuesta("[$producto]")
        assertTrue(repo.guardarProducto(local()).isSuccess)
        assertEquals("Bearer jwt-prueba",peticion("POST","/api/productos").getHeader("Authorization")); peticion("GET","/api/productos")
        assertEquals(11,repo.productosFlow.value.single().id)
        val editado = producto.replace("24990","19990")
        respuesta(editado); respuesta("[$editado]"); assertTrue(repo.guardarProducto(local(11).copy(precio=19990)).isSuccess)
        assertTrue(peticion("PUT","/api/productos/11").body.readUtf8().contains("19990")); peticion("GET","/api/productos"); assertEquals(19990,repo.productosFlow.value.single().precio)
        respuesta("""{"exito":true,"mensaje":"Eliminado"}"""); respuesta("[]"); assertTrue(repo.eliminarProducto(11).isSuccess)
        peticion("DELETE","/api/productos/11"); peticion("GET","/api/productos"); assertTrue(repo.productosFlow.value.isEmpty())
    }
    @Test fun crudDenegadoNoConfirmaGuardadoNiEliminacion(): Unit = runBlocking {
        respuesta("{}",403); assertTrue(repo.guardarProducto(local()).isFailure); peticion("POST","/api/productos")
        respuesta("{}",404); assertTrue(repo.eliminarProducto(11).isFailure); peticion("DELETE","/api/productos/11")
    }
    @Test fun favoritosYEncargosUtilizanBackend() = runBlocking {
        assertTrue(repo.crearSolicitud(11,1,"01/01/2030","",false,"Original","Lana").isFailure)
        assertTrue(repo.establecerFavoritos(setOf(11)).isSuccess); assertEquals(setOf(11),repo.favoritosFlow.value)
        autenticar(); respuesta("[]"); respuesta("""{"esFavorito":true}"""); respuesta("[11]")
        assertTrue(repo.establecerFavoritos(setOf(11)).isSuccess); peticion("GET","/api/favoritos"); peticion("POST","/api/favoritos/11"); peticion("GET","/api/favoritos")
        respuesta(solicitud); respuesta("[$solicitud]"); assertTrue(repo.crearSolicitud(11,1,"01/01/2030","",false,"Original","Lana").isSuccess)
        peticion("POST","/api/solicitudes"); peticion("GET","/api/solicitudes"); assertEquals("Confirmado",repo.solicitudesFlow.value.single().estado)
        respuesta(solicitud); respuesta("[$solicitud]"); respuesta("[$producto]")
        assertTrue(repo.cambiarEstadoSolicitud("s1","Confirmado",null).isSuccess)
        assertTrue(peticion("PUT","/api/solicitudes/s1/estado").body.readUtf8().contains("APROBADA")); peticion("GET","/api/solicitudes"); peticion("GET","/api/productos")
        repo.cerrarSesion(); assertTrue(repo.favoritosFlow.value.isEmpty()); assertTrue(repo.solicitudesFlow.value.isEmpty())
    }
    @Test fun tokenLocalNoSeEnviaYBusquedaCodificaParametro() = runBlocking {
        sesion.guardarSesion("local_falso","x","x","x","x","USER")
        respuesta("[]"); assertTrue(api.listarProductos("lana roja").isSuccessful)
        val req=peticion("GET","/api/productos?q=lana%20roja"); assertNull(req.getHeader("Authorization")); assertEquals("application/json",req.getHeader("Accept"))
    }
}
