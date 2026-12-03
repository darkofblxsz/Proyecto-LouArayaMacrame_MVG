package cl.louaraya.backend

import cl.louaraya.backend.dto.ProductoRequest
import cl.louaraya.backend.exception.BadRequestException
import cl.louaraya.backend.exception.ResourceNotFoundException
import cl.louaraya.backend.model.Producto
import cl.louaraya.backend.repository.ProductoRepository
import cl.louaraya.backend.service.ProductoService
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.validation.Validation
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import java.util.Optional

/** Prueba el servicio real, sustituyendo únicamente el acceso a la base de datos. */
class ProductoServiceTest {
    private val repo = mock(ProductoRepository::class.java) { invocation ->
        if (invocation.method.name == "save") invocation.getArgument<Producto>(0).apply { if (id == null) id = 11 }
        else RETURNS_DEFAULTS.answer(invocation)
    }
    private val service = ProductoService(repo,ObjectMapper())
    private val req = ProductoRequest(codigo=" mac-012 ",nombre=" Mandala ",precio=24990,stock=15,fotos=listOf("foto.jpg"))
    private fun entidad() = Producto(id=11,codigo="MAC-012",nombre="Mandala",precio=24990,stock=15,fotos="[\"foto.jpg\"]")
    @Test fun `crea producto normalizado y conserva fotos`() {
        `when`(repo.existsByCodigoIgnoreCase("mac-012")).thenReturn(false)
        val creado = service.crear(req)
        assertEquals(11,creado.id); assertEquals("MAC-012",creado.codigo); assertEquals("Mandala",creado.nombre); assertEquals(listOf("foto.jpg"),creado.fotos)
    }
    @Test fun `rechaza codigo duplicado`() {
        `when`(repo.existsByCodigoIgnoreCase("mac-012")).thenReturn(true)
        assertThrows(BadRequestException::class.java) { service.crear(req) }
    }
    @Test fun `lista y busca productos`() {
        val p=entidad(); `when`(repo.findByActivoTrueOrderByIdAsc()).thenReturn(listOf(p)); `when`(repo.buscar("lana")).thenReturn(listOf(p)); `when`(repo.findById(11)).thenReturn(Optional.of(p))
        assertEquals(11,service.listar(null).single().id); assertEquals(11,service.listar(" lana ").single().id); assertEquals(11,service.obtenerPorId(11).id)
        p.fotos="mal"; assertTrue(service.obtenerPorId(11).fotos.isEmpty())
    }
    @Test fun `actualiza y desactiva producto sin borrarlo fisicamente`() {
        val p=entidad(); `when`(repo.findById(11)).thenReturn(Optional.of(p))
        assertEquals(3,service.actualizar(11,req.copy(stock=3)).stock); service.eliminar(11); assertFalse(p.activo); verify(repo,times(2)).save(p)
    }
    @Test fun `no permite cambiar al codigo de otro producto`() {
        val p=entidad(); `when`(repo.findById(11)).thenReturn(Optional.of(p)); `when`(repo.existsByCodigoIgnoreCase("MAC-013")).thenReturn(true)
        assertThrows(BadRequestException::class.java) { service.actualizar(11,req.copy(codigo="MAC-013")) }
    }
    @Test fun `id inexistente produce error en todas las operaciones`() {
        `when`(repo.findById(99)).thenReturn(Optional.empty())
        assertThrows(ResourceNotFoundException::class.java) { service.obtenerPorId(99) }
        assertThrows(ResourceNotFoundException::class.java) { service.actualizar(99,req) }
        assertThrows(ResourceNotFoundException::class.java) { service.eliminar(99) }
    }
    @Test fun `validacion rechaza stock negativo precio cero y campos vacios`() {
        Validation.buildDefaultValidatorFactory().use { factory ->
            val errores = factory.validator.validate(req.copy(codigo="",nombre="",precio=0,stock=-1)).map { it.propertyPath.toString() }.toSet()
            assertEquals(setOf("codigo","nombre","precio","stock"),errores)
            assertTrue(factory.validator.validate(req).isEmpty())
        }
    }
}
