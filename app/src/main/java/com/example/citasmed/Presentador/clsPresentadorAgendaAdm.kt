package com.example.citasmed.Presentador

import com.example.citasmed.Modelo.clsModeloAdmin
import com.example.citasmed.Modelo.clsModeloAgendaAdmin
import com.example.citasmed.Modelo.clsModeloAgendaEmpleado
import com.example.citasmed.Modelo.dataCitaActivasAdm
import com.example.citasmed.Modelo.dataEspecialidadHorariosAdmin
import com.example.citasmed.Modelo.dataMedicoAdmin
import com.example.citasmed.Modelo.dataPacienteEmpleado

class clsPresentadorAgendaAdm {
    private val agenda = clsModeloAgendaAdmin()
    private val modeloAdmin: clsModeloAdmin = clsModeloAdmin()

    suspend fun citas(filtro: String = ""): List<dataCitaActivasAdm> {
        return agenda.consultarCitas(filtro)
    }

    suspend fun medicos(): List<dataMedicoAdmin>{
        return agenda.consultarMedicos()
    }

    suspend fun especialidadesHorarios(): List<dataEspecialidadHorariosAdmin> {
        return agenda.consultarEspecialidadesHorarios()
    }

    suspend fun guardarEspecialidadHorario(
        especialidad: dataEspecialidadHorariosAdmin?,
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