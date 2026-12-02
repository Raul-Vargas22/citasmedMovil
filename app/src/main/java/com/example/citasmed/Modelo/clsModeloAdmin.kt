package com.example.citasmed.Modelo
import com.example.citasmed.Red.Retrofit
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import retrofit2.Response
import kotlinx.serialization.json.JsonElement
class clsModeloAdmin {
    private fun campo(datos: JsonObject, nombre: String): String {
        val valor = datos[nombre]
        return if (valor == null || valor is JsonNull) "" else (valor as? JsonPrimitive)?.content.orEmpty()
    }
    suspend fun buscarMedicos(texto: String): List<dataMedicoAdmin> {
        val respuesta = Retrofit.apiService.buscarMedicos(mapOf("buscar" to texto.trim()))
        if (!respuesta.isSuccessful) {
            throw IllegalStateException("No se pudieron consultar médicos (HTTP ${respuesta.code()})")
        }
        val lista = respuesta.body() as? JsonArray
            ?: throw IllegalStateException("No se pudieron leer los médicos")

        return lista.mapNotNull { elemento ->
            val medico = elemento as? JsonObject ?: return@mapNotNull null
            val id = campo(datos = medico, nombre = "id_medico").toIntOrNull() ?: return@mapNotNull null
            dataMedicoAdmin(
                id = id,
                nombre = campo(datos = medico, nombre = "nombre"),
                apellidos = campo(datos = medico, nombre = "apellidos"),
                especialidad = campo(datos = medico, nombre = "especialidad"),
                horario = campo(datos = medico, nombre = "horario")
            )
        }
    }
}