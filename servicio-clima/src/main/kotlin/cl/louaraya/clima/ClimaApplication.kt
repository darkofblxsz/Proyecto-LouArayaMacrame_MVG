package cl.louaraya.clima

import com.fasterxml.jackson.databind.JsonNode
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.http.HttpStatus
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Service
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.server.ResponseStatusException

@SpringBootApplication
class ClimaApplication {
    @Bean
    fun proveedorClima(@Value("\${clima.proveedor}") url: String): RestClient {
        val factory = SimpleClientHttpRequestFactory().apply { setConnectTimeout(3000); setReadTimeout(5000) }
        return RestClient.builder().baseUrl(url).requestFactory(factory).build()
    }
}
fun main(args: Array<String>) { runApplication<ClimaApplication>(*args) }

/** Servicio independiente: no almacena datos personales ni depende de la BD de la tienda. */
@Service
class ClimaService(private val proveedorClima: RestClient) {
    fun actual(latitud: Double, longitud: Double): JsonNode {
        if (!latitud.isFinite() || !longitud.isFinite() || latitud !in -90.0..90.0 || longitud !in -180.0..180.0) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Coordenadas inválidas")
        }
        try {
            val datos = proveedorClima.get().uri { uri ->
                uri.path("/v1/forecast").queryParam("latitude",latitud).queryParam("longitude",longitud)
                    .queryParam("current","temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m")
                    .queryParam("timezone","auto").build()
            }.retrieve().body(JsonNode::class.java)
            if (datos == null || !datos.path("current").isObject) throw ResponseStatusException(HttpStatus.BAD_GATEWAY,"Respuesta meteorológica inválida")
            return datos
        } catch (e: RestClientException) { throw ResponseStatusException(HttpStatus.BAD_GATEWAY,"Proveedor meteorológico no disponible",e) }
    }
}
@RestController
class ClimaController(private val clima: ClimaService) {
    @GetMapping("/api/clima/actual")
    fun actual(@RequestParam("latitude") latitud: Double, @RequestParam("longitude") longitud: Double): JsonNode = clima.actual(latitud,longitud)

    @GetMapping("/health")
    fun health(): Map<String,String> = mapOf("status" to "UP", "service" to "clima")
}
