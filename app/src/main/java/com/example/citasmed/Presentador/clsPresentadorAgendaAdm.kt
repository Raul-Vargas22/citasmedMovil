package com.example.citasmed.Presentador

import com.example.citasmed.Modelo.clsModeloAgendaAdmin
import com.example.citasmed.Modelo.dataCita
import com.example.citasmed.Modelo.dataDoctor
import com.example.citasmed.Modelo.dataEspecialidad

class clsPresentadorAgendaAdm {
    private val agenda = clsModeloAgendaAdmin()

    suspend fun citas(): List<dataCita> {
        return agenda.obtenerCitas()
    }

    suspend fun medicos(): List<dataDoctor>{
        return agenda.consultarMedicos()
    }

    suspend fun especialidadesHorarios(): List<dataEspecialidad> {
        return agenda.consultarEspecialidadesHorarios()
    }

    suspend fun guardarEspecialidadHorario(
        especialidad: dataEspecialidad?,
        nombre: String,
        descripcion: String,
    ): String? {
        val nombreLimpio = nombre.trim()
        val descripcionLimpia = descripcion.trim()

        if (nombreLimpio.length < 3) return "Escribe un nombre de especialidad válido"
        if (descripcionLimpia.length < 3) return "Escribe una descripción válida"

        return try {
            agenda.guardarEspecialidadHorario(
                especialidad = especialidad,
                datos = mapOf(
                    "nombre" to nombreLimpio,
                    "descripcion" to descripcionLimpia,
                )
            )
            null
        } catch (e: Exception) {
            e.message ?: "No se pudo guardar la especialidad y horario"
        }
    }


}