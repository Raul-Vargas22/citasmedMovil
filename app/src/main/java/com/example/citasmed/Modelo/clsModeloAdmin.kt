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
    private val agenda = clsModeloAgendaAdmin()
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

        val respuesta: dataRespuesta =
            RedRetrofit.apiService.registrarMedico(
                nombre = nombre,
                apellidos = apellidos,
                correo = datos["correo"].orEmpty(),
                contrasena = datos["contrasena"].orEmpty(),
                idEspecialidad = datos["idEspecialidad"]?.toIntOrNull() ?: 0,
                cedulaProfesional = datos["cedulaProfesional"].orEmpty(),
                telefono = datos["telefono"].orEmpty(),
                consultorio = datos["consultorio"].orEmpty()
            )

        if (!respuesta.exito) {
            error(respuesta.mensaje.ifBlank { "No se pudo guardar el médico" })
        }
    }
    suspend fun buscarMedicos(nombre: String): List<dataDoctor> {
        val lista = agenda.consultarMedicos()

        return lista.filter {
            it.nombre.contains(nombre, ignoreCase = true)
        }
    }
}