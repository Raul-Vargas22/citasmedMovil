package com.example.citasmed.Modelo
import com.example.citasmed.Red.Retrofit as RedRetrofit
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
    suspend fun guardarMedico(
        medico: dataDoctor?,
        datos: Map<String, String>
    ) {
        val nombre = datos["nombre"].orEmpty()
        val apellidos = datos["apellidos"].orEmpty()
        val especialidad = datos["especialidad"].orEmpty()
        val consultorio = datos["consultorio"].orEmpty()

        val respuesta: dataRespuesta = if (medico == null) {
            RedRetrofit.apiService.registrarMedico(
                nombre = nombre,
                apellidos = apellidos,
                especialidad = especialidad,
                consultorio = consultorio
            )
        } else {
            RedRetrofit.apiService.actualizarMedicos(
                idMedico = medico.id,
                nombre = nombre,
                apellidos = apellidos,
                especialidad = especialidad,
                consultorio = consultorio
            )
        }

        if (!respuesta.exito) {
            error(respuesta.mensaje.ifBlank { "No se pudo guardar el médico" })
        }
    }
    private suspend fun actualizarMedicos(
        medico: dataDoctor,
        datos: Map<String, String>
    ) {
        val respuesta: dataRespuesta = RedRetrofit.apiService.actualizarMedicos(
            idMedico = medico.id,
            nombre = datos["nombre"].orEmpty(),
            apellidos = datos["apellidos"].orEmpty(),
            especialidad = datos["especialidad"].orEmpty(),
            consultorio = datos["consultorio"].orEmpty()
        )

        if (!respuesta.exito) {
            error(respuesta.mensaje.ifBlank { "No se pudo actualizar el médico" })
        }
    }
    suspend fun buscarMedicos(texto: String): List<dataDoctor> {
        val resp = RedRetrofit.apiService.buscarMedicos(buscar = texto.trim())
        if (!resp.exito || resp.id_medico == null) {
            return emptyList()
        }
        return listOf(
            dataDoctor(
                id = resp.id_medico,
                nombre = resp.nombre.orEmpty(),
                especialidad = resp.especilidad.orEmpty(),
                consultorio = ""
            )
        )
    }
}