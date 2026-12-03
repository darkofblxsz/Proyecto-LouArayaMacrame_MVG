package cl.louaraya.clima

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.match.MockRestRequestMatchers.*
import org.springframework.test.web.client.response.MockRestResponseCreators.*
import org.springframework.web.client.RestClient
import org.springframework.web.server.ResponseStatusException

class ClimaServiceTest {
    private val builder=RestClient.builder().baseUrl("http://clima.test")
    private val server=MockRestServiceServer.bindTo(builder).build()
    private val service=ClimaService(builder.build())
    @Test fun `consulta proveedor y devuelve datos reales del contrato`() {
        server.expect(queryParam("latitude","-33.4489")).andExpect(queryParam("longitude","-70.6693"))
            .andRespond(withSuccess("""{"current":{"temperature_2m":21.5}}""",MediaType.APPLICATION_JSON))
        assertEquals(21.5,service.actual(-33.4489,-70.6693).path("current").path("temperature_2m").asDouble()); server.verify()
    }
    @Test fun `coordenadas invalidas no consultan proveedor`() {
        assertEquals(400,assertThrows(ResponseStatusException::class.java){service.actual(91.0,0.0)}.statusCode.value()); server.verify()
        assertEquals(400,assertThrows(ResponseStatusException::class.java){service.actual(0.0,Double.NaN)}.statusCode.value())
    }
    @Test fun `proveedor indisponible devuelve 502`() {
        server.expect(queryParam("latitude","0.0")).andRespond(withServerError())
        assertEquals(502,assertThrows(ResponseStatusException::class.java){service.actual(0.0,0.0)}.statusCode.value()); server.verify()
    }
    @Test fun `respuesta sin current devuelve 502`() {
        server.expect(queryParam("latitude","0.0")).andRespond(withSuccess("{}",MediaType.APPLICATION_JSON))
        assertEquals(502,assertThrows(ResponseStatusException::class.java){service.actual(0.0,0.0)}.statusCode.value()); server.verify()
    }
}
