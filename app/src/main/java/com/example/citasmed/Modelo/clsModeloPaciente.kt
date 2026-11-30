
package com.example.citasmed.Modelo

import kotlinx.serialization.json.JsonElement

class clsModeloPaciente {

    suspend fun consultarMisCitas(): List<dataCitaPaciente> {
        val citas = com.example.citasmed.Red.Retrofit.apiService.obtenerCitas()

        return citas.map { cita ->
            dataCitaPaciente(
                id_cita = cita.id,
                id_medico = cita.idMedico,
                nombre_medico = cita.nombreMedico,
                especialidad = cita.especialidad,
                nombre_paciente = cita.nombrePaciente,
                fecha = cita.fecha,
                hora = cita.hora,
                motivo = cita.motivo,
                estado = cita.estado
            )
        }
    }

    suspend fun cancelarCita(idCita: Int): JsonElement? {

        val respuesta = com.example.citasmed.Red.Retrofit.apiService.cancelarCita(idCita)

        if (!respuesta.isSuccessful) {
            return null
        }

        return respuesta.body()
    }

    suspend fun reprogramarCita(idCita: Int, fecha: String, hora: String): JsonElement? {

        val respuesta = com.example.citasmed.Red.Retrofit.apiService.modificarCita(
            idCita,
            fecha,
            hora
        )

        if (!respuesta.isSuccessful) {
            val error = respuesta.errorBody()?.string()
            throw Exception("Error HTTP ${respuesta.code()}: $error")
        }

        return respuesta.body()
    }
}
