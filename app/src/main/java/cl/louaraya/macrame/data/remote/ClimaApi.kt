package cl.louaraya.macrame.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient

/**
 * API externa Open-Meteo. Se utiliza para mostrar el clima de Santiago
 * como información complementaria al calendario de ferias y showrooms.
 */
interface ClimaApi {
    @GET("v1/forecast")
    suspend fun obtenerClimaActual(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") variables: String = "temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m",
        @Query("timezone") zonaHoraria: String = "auto"
    ): ClimaResponseDto
}

interface ClimaBackendApi {
    @GET("api/clima/actual")
    suspend fun actual(@Query("latitude") latitud: Double, @Query("longitude") longitud: Double): ClimaResponseDto
}

data class ClimaResponseDto(
    @SerializedName("current") val actual: ClimaActualDto?
)

data class ClimaActualDto(
    @SerializedName("temperature_2m") val temperatura: Double?,
    @SerializedName("relative_humidity_2m") val humedad: Int?,
    @SerializedName("precipitation") val precipitacion: Double?,
    @SerializedName("wind_speed_10m") val viento: Double?
)

object ClimaApiClient {
    private val api: ClimaApi by lazy {
        val cliente = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClimaApi::class.java)
    }

    fun servicio(): ClimaApi = api

    // El servidor configurado en la app delega la consulta al microservicio.
    fun desdeBackend(baseUrl: String): ClimaBackendApi = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(OkHttpClient.Builder().connectTimeout(5, TimeUnit.SECONDS).readTimeout(12, TimeUnit.SECONDS).build())
        .addConverterFactory(GsonConverterFactory.create())
        .build().create(ClimaBackendApi::class.java)
}

/** Formato puro para facilitar las pruebas unitarias de la información recibida. */
fun resumenClima(clima: ClimaActualDto): String {
    val temperatura = clima.temperatura?.let { "${it.toInt()} °C" } ?: "Sin temperatura"
    val humedad = clima.humedad?.let { "$it%" } ?: "s/d"
    val lluvia = clima.precipitacion?.let { "$it mm" } ?: "s/d"
    val viento = clima.viento?.let { "${it.toInt()} km/h" } ?: "s/d"
    return "Temperatura: $temperatura · Humedad: $humedad · Lluvia: $lluvia · Viento: $viento"
}
