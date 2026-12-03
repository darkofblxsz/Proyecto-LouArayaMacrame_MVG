package cl.louaraya.macrame.data.remote

import android.content.Context
import android.os.Build
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class AuthInterceptor(private val tokenProvider: () -> String?) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenProvider()
        val requestBuilder = chain.request().newBuilder()
        if (!token.isNullOrBlank() && !token.startsWith("local_")) {
            requestBuilder.header("Authorization", "Bearer $token")
        }
        requestBuilder.header("Accept", "application/json")
        // Retrofit establece Content-Type cuando la petición tiene cuerpo.
        return chain.proceed(requestBuilder.build())
    }
}

object RetrofitClient {
    // 10.0.2.2 es la dirección del host desde el emulador Android de Google
    // En dispositivo físico, se configura la IP local de la máquina (ej: http://192.168.1.50:8080/)
    const val DEFAULT_BASE_URL = "http://10.0.2.2:8080/"
    const val USB_BASE_URL = "http://127.0.0.1:8080/"
    const val DUOC_BASE_URL = "http://10.31.227.19:8080/"

    fun defaultForDevice(): String {
        val emulator = Build.FINGERPRINT.startsWith("generic") ||
            Build.FINGERPRINT.contains("emulator", true) ||
            Build.MODEL.contains("sdk", true) || Build.HARDWARE.contains("ranchu") ||
            Build.HARDWARE.contains("goldfish")
        return if (emulator) DEFAULT_BASE_URL else USB_BASE_URL
    }

    @Volatile
    private var instance: LouArayaApi? = null

    @Volatile
    private var currentBaseUrl: String = DEFAULT_BASE_URL

    fun getApi(context: Context, tokenProvider: () -> String?, baseUrl: String = DEFAULT_BASE_URL): LouArayaApi {
        if (instance == null || currentBaseUrl != baseUrl) {
            synchronized(this) {
                if (instance == null || currentBaseUrl != baseUrl) {
                    currentBaseUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"

                    val logging = HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BASIC
                        redactHeader("Authorization")
                    }

                    val okHttpClient = OkHttpClient.Builder()
                        .addInterceptor(AuthInterceptor(tokenProvider))
                        .addInterceptor(logging)
                        .connectTimeout(5, TimeUnit.SECONDS)
                        .readTimeout(10, TimeUnit.SECONDS)
                        .writeTimeout(15, TimeUnit.SECONDS)
                        .build()

                    val retrofit = Retrofit.Builder()
                        .baseUrl(currentBaseUrl)
                        .client(okHttpClient)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build()

                    instance = retrofit.create(LouArayaApi::class.java)
                }
            }
        }
        return instance!!
    }
}
