package com.example.firstapp.data.remote

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

object RetrofitClient {
    // 10.0.2.2 es la dirección especial para que el emulador vea a tu PC (localhost)
    private const val BASE_URL = "http://10.0.2.2:8080/"

    // Configuramos el JSON para que ignore campos que no conoce y no explote
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    val instancia: TareaApiService by lazy {
        val contentType = "application/json".toMediaType()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            // CAMBIO CLAVE: Usamos Kotlinx Serialization en lugar de GSON
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(TareaApiService::class.java)
    }
}