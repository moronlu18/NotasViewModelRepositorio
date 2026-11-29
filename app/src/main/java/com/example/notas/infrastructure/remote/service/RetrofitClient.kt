package com.example.notas.infrastructure.remote.service

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * CLIENTE RETROFIT
 *
 * Sabe CÓMO construir el servicio de la API:
 * - a qué servidor llamar (BASE_URL),
 * - y cómo convertir JSON <-> objetos Kotlin (GsonConverterFactory).
 *
 * No guarda ninguna instancia: quien decide cuándo crearla y la guarda (una sola vez)
 * es AppContainer. Así nadie puede usar Retrofit "por su cuenta" desde cualquier parte.
 */
object RetrofitClient {

    // URL del servicio publicado en Render. ¡Debe terminar en "/"!
    private const val BASE_URL = "https://notas-api-deint.onrender.com/"

    // El plan gratuito de Render "duerme" el servidor si no se usa:
    // la primera petición puede tardar ~50 s, por eso ampliamos los tiempos de espera.
    private const val TIMEOUT_SECONDS = 60L

    fun createApi(): NoteApiService {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NoteApiService::class.java)
    }
}
