
package com.example.citasmed.Red

import com.example.citasmed.Interface.apiService
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit.Builder
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object Retrofit {

    private const val BASE_URL = "https://raulavm.somos4a.org/apiCitas/"

    private val jsonConfig = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    val apiService: apiService by lazy {
        val contentType = "application/json".toMediaType()

        Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(
                jsonConfig.asConverterFactory(contentType)
            )
            .build()
            .create(apiService::class.java)
    }
}
