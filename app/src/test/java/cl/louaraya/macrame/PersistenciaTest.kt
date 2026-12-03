package cl.louaraya.macrame

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import cl.louaraya.macrame.data.local.*
import cl.louaraya.macrame.model.*
import cl.louaraya.macrame.repository.*
import cl.louaraya.macrame.viewmodel.PromocionesViewModel
import android.app.Application
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PersistenciaTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()
    @Before fun preparar() { context.deleteDatabase("lou_araya_cache_v2.db"); SessionManager(context).cerrarSesion() }
    @Test fun sesionPersisteYLogoutConservaServidor() {
        val s = SessionManager(context)
        s.setBaseUrl("http://127.0.0.1:8080/"); s.setModoOffline(true)
        s.guardarSesion("jwt-test","a@b.cl","ana","Ana","Perez","admin","foto")
        val otra = SessionManager(context)
        assertTrue(otra.haySesion()); assertTrue(otra.esAdmin()); assertEquals("jwt-test",otra.getToken()); assertEquals("a@b.cl",otra.getCorreo())
        assertEquals("ana",otra.getUsuario()); assertEquals("Ana",otra.getNombre()); assertEquals("Perez",otra.getApellido()); assertEquals("admin",otra.getRol()); assertEquals("foto",otra.getFoto())
        otra.cerrarSesion(); assertFalse(s.haySesion()); assertFalse(s.esAdmin()); assertNull(s.getToken()); assertNull(s.getFoto())
        assertEquals("http://127.0.0.1:8080/",s.getBaseUrl()); assertTrue(s.esModoOffline()); s.setModoOffline(false); assertFalse(s.esModoOffline())
        s.guardarSesion("local_123","x","x","x","x","USER"); assertFalse(s.haySesion()); assertFalse(s.esAdmin())
    }
    @Test fun sqliteConservaDatosYReemplazaInstantaneas() {
        val p=ProductoLocal(2,"MAC-002","Tapiz","Hogar","Lana","10x20",1000,4,"hogar",listOf("foto.jpg"))
        val s=SolicitudLocal("s1","a@b.cl",2,"Tapiz","MAC-002",1,"01/01/2030","nota",creada=123L,personalizada=true)
        LocalCacheDb(context).use { db ->
            assertTrue(db.obtenerProductos().isEmpty()); db.guardarProductos(listOf(p,p.copy(id=1))); db.guardarSolicitudes(listOf(s,s.copy(id="s2",personalizada=false,creada=124L))); db.guardarFavoritos(setOf(1,2))
        }
        LocalCacheDb(context).use { db ->
            assertEquals(listOf(p.copy(id=1),p),db.obtenerProductos()); assertEquals(listOf(s.copy(id="s2",personalizada=false,creada=124L),s),db.obtenerSolicitudes()); assertEquals(setOf(1,2),db.obtenerFavoritos())
            db.guardarProductos(listOf(p.copy(stock=0))); assertEquals(0,db.obtenerProductos().single().stock)
            db.guardarSolicitudes(emptyList()); db.guardarFavoritos(emptySet()); assertTrue(db.obtenerSolicitudes().isEmpty()); assertTrue(db.obtenerFavoritos().isEmpty())
        }
    }
    @Test fun notificacionesSonPrivadasPorCorreo() {
        val repo=NotificacionesLocal(context); repo.agregar("a@b.cl","Oferta","Texto"); repo.agregar("otro@b.cl","Otro","Texto")
        val aviso=repo.todas("A@B.CL").single(); assertFalse(aviso.leida)
        repo.marcarLeida("otro@b.cl",aviso.id); assertFalse(repo.todas("a@b.cl").single().leida)
        repo.marcarLeida("a@b.cl",aviso.id); assertTrue(repo.todas("a@b.cl").single().leida)
        repo.marcarLeidas("otro@b.cl"); assertTrue(repo.todas("otro@b.cl").single().leida)
    }
    @Test fun promocionesViewModelFiltraVencidasYElimina() {
        val vm=PromocionesViewModel(ApplicationProvider.getApplicationContext<Application>())
        val vigente=OfertaLocal(1,"Oferta","Mensaje","Descuento",2000L)
        val vencida=vigente.copy(id=2,finMillis=1000L)
        assertTrue(vm.guardar(vigente)); assertTrue(vm.guardar(vencida)); assertEquals(setOf(vigente,vencida),vm.listar().toSet()); assertEquals(listOf(vigente),vm.activas(1000L)); assertTrue(vm.eliminar(1)); assertEquals(listOf(vencida),vm.listar())
    }
}
