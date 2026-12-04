package com.example.citasmed.Modelo

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

object RespuestaEmpleado {
    fun campo(objeto: JsonObject, nombre: String): String {
        val valor = objeto[nombre]
        return if (valor == null || valor is JsonNull) "" else (valor as? JsonPrimitive)?.content.orEmpty()
    }

    fun revisar(respuesta: Response<JsonElement>, operacion: String) {
        if (respuesta.isSuccessful) return
        val mensaje = try {
            val texto = respuesta.errorBody()?.string().orEmpty()
            val error = Json.parseToJsonElement(texto) as? JsonObject
            error?.let { campo(it, "mensaje").ifBlank { campo(it, "error") } }.orEmpty()
        } catch (_: Exception) {
            ""
        }
        val predeterminado = when (respuesta.code()) {
            401 -> "La sesión venció. Vuelve a iniciar sesión"
            403 -> "Tu cuenta no tiene permiso para esta operación"
            404 -> "No se encontró la API necesaria para $operacion"
            409 -> "Los datos ya no están disponibles. Actualiza e intenta nuevamente"
            in 500..599 -> "El servidor no pudo completar la operación"
            else -> "No se pudo $operacion (HTTP ${respuesta.code()})"
        }
        throw IllegalStateException(mensaje.ifBlank { predeterminado })
    }

    fun lista(respuesta: Response<JsonElement>, operacion: String): List<JsonObject> {
        revisar(respuesta, operacion)
        val datos = respuesta.body() as? JsonArray
            ?: throw IllegalStateException("El servidor envió una respuesta incorrecta al $operacion")
        return datos.mapNotNull { it as? JsonObject }
    }

    fun confirmar(respuesta: Response<JsonElement>, operacion: String) {
        revisar(respuesta, operacion)
        val datos = respuesta.body() as? JsonObject
            ?: throw IllegalStateException("El servidor no confirmó la operación")
        if ((datos["exito"] as? JsonPrimitive)?.booleanOrNull != true) {
            throw IllegalStateException(campo(datos, "mensaje").ifBlank { "No se pudo $operacion" })
        }
    }

    fun mensaje(error: Throwable): String = when (error) {
        is IOException -> "No se pudo conectar al servidor. Revisa Internet y la dirección de la API"
        is HttpException -> when (error.code()) {
            401 -> "La sesión venció. Vuelve a iniciar sesión"
            403 -> "No tienes permiso para consultar esta información"
            404 -> "No se encontró el archivo PHP en el servidor"
            else -> "Error al consultar el servidor (HTTP ${error.code()})"
        }
        else -> error.message?.takeIf { it.isNotBlank() } ?: "Ocurrió un error al consultar los datos"
    }
}
