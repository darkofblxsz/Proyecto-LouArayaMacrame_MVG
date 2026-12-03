package cl.louaraya.backend

import cl.louaraya.backend.config.JwtUtils
import io.jsonwebtoken.JwtException
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.security.core.userdetails.User

class JwtSeguridadTest {
    private val secreto = "a".repeat(64)
    @Test fun `token no pertenece a otra cuenta`() {
        val jwt=JwtUtils(secreto,60000L)
        assertFalse(jwt.validarToken(jwt.generarToken("ana@example.com","CLIENTE"),User("otro@example.com","hash",emptyList())))
    }
    @Test fun `token firmado por otro servidor se rechaza`() {
        val token=JwtUtils("b".repeat(64),60000L).generarToken("ana@example.com","CLIENTE")
        assertThrows(JwtException::class.java) { JwtUtils(secreto,60000L).obtenerUsernameDelToken(token) }
    }
    @Test fun `token vencido se rechaza`() {
        val jwt=JwtUtils(secreto,-60000L)
        assertThrows(JwtException::class.java) { jwt.obtenerUsernameDelToken(jwt.generarToken("ana@example.com","CLIENTE")) }
    }
}
