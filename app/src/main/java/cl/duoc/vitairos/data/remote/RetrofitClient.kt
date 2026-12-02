package cl.duoc.vitairos.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // 10.0.2.2 apunta al localhost del PC desde el emulador Android.
    // Si usas un celular físico en la misma red Wi-Fi, reemplaza por http://<IP_DE_TU_PC>:8081/
    const val BACKEND_BASE_URL = "http://10.0.2.2:8081/"
    const val EXTERNAL_QUOTE_BASE_URL = "https://zenquotes.io/"

    private val okHttpClient: OkHttpClient by lazy {
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.NONE
        }
        OkHttpClient.Builder()
            .addInterceptor(logger)
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
            .build()
    }

    // Cada recurso se dirige a un proceso Spring Boot independiente.
    private val backendClient by lazy {
        okHttpClient.newBuilder().addInterceptor { chain ->
            val request = chain.request()
            val port = when (request.url.pathSegments.getOrNull(1)) {
                "checkins" -> 8081
                "appointments" -> 8082
                "professionals" -> 8083
                else -> error("Recurso backend desconocido")
            }
            chain.proceed(request.newBuilder().url(request.url.newBuilder().port(port).build()).build())
        }.build()
    }

    val vitairosApi: VitairosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BACKEND_BASE_URL)
            .client(backendClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(VitairosApiService::class.java)
    }

    val externalQuoteApi: ExternalQuoteApi by lazy {
        Retrofit.Builder()
            .baseUrl(EXTERNAL_QUOTE_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExternalQuoteApi::class.java)
    }
}
