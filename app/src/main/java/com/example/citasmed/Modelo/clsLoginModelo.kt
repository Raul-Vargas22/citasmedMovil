
package com.example.citasmed.Modelo

import com.example.citasmed.Red.Retrofit
import kotlinx.serialization.json.JsonElement
import retrofit2.Response

class clsLoginModelo {

    suspend fun autenticarUsuario(
        correo: String,
        contrasena: String
    ): Response<JsonElement> {
        return Retrofit.apiService.iniciarSesion(
            correo,
            contrasena
        )
    }
}
