package cl.louaraya.macrame

import cl.louaraya.macrame.data.remote.ClimaActualDto
import cl.louaraya.macrame.data.remote.resumenClima
import org.junit.Assert.assertEquals
import org.junit.Test

class ClimaApiTest {

    @Test
    fun `formatea todas las variables meteorologicas`() {
        val resultado = resumenClima(
            ClimaActualDto(
                temperatura = 21.8,
                humedad = 56,
                precipitacion = 0.0,
                viento = 12.9
            )
        )

        assertEquals(
            "Temperatura: 21 °C · Humedad: 56% · Lluvia: 0.0 mm · Viento: 12 km/h",
            resultado
        )
    }

    @Test
    fun `muestra valores alternativos cuando la API no entrega datos`() {
        val resultado = resumenClima(
            ClimaActualDto(
                temperatura = null,
                humedad = null,
                precipitacion = null,
                viento = null
            )
        )

        assertEquals(
            "Temperatura: Sin temperatura · Humedad: s/d · Lluvia: s/d · Viento: s/d",
            resultado
        )
    }
}
