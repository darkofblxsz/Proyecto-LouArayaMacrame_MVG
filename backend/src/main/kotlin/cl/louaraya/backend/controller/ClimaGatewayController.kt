package cl.louaraya.backend.controller

import com.fasterxml.jackson.databind.JsonNode
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestClientResponseException

/** API de entrada única para Android. Delega clima al microservicio por HTTP. */
@RestController
class ClimaGatewayController(@Value("\${clima.service-url}") url: String) {
    private val client = RestClient.builder().baseUrl(url).requestFactory(SimpleClientHttpRequestFactory().apply {
        setConnectTimeout(3000); setReadTimeout(7000)
    }).build()

    @GetMapping("/api/clima/actual")
    fun actual(@RequestParam("latitude") latitud: Double, @RequestParam("longitude") longitud: Double): ResponseEntity<JsonNode> {
        if (!latitud.isFinite() || !longitud.isFinite() || latitud !in -90.0..90.0 || longitud !in -180.0..180.0) return ResponseEntity.badRequest().build()
        return try {
            val response = client.get().uri { u -> u.path("/api/clima/actual").queryParam("latitude",latitud).queryParam("longitude",longitud).build() }
                .retrieve().toEntity(JsonNode::class.java)
            response
        } catch (e: RestClientResponseException) {
            ResponseEntity.status(e.statusCode).build()
        } catch (_: RestClientException) {
            ResponseEntity.status(503).build()
        }
    }
}
