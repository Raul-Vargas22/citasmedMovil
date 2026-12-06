package com.example.citasmed.Presentador

import com.example.citasmed.Modelo.clsModeloAgendaEmpleado
import com.example.citasmed.Modelo.clsModeloEmpleado
import com.example.citasmed.Modelo.dataCita
import com.example.citasmed.Modelo.dataHorarioEmpleado
import com.example.citasmed.Modelo.dataMedicoEmpleado
import com.example.citasmed.Modelo.dataPacienteEmpleado

class clsPresentadorAgendaEmpleado {

    private val agenda = clsModeloAgendaEmpleado()
    private val pacientes = clsModeloEmpleado()

    suspend fun citas(): List<dataCita> {
        return agenda.obtenerCitas()
    }

    suspend fun medicos(idEspecialidad: Int): List<dataMedicoEmpleado> {
        return agenda.obtenerMedicos(idEspecialidad)
    }

    suspend fun horarios(idMedico: Int): List<dataHorarioEmpleado> {
        return agenda.obtenerHorarios(idMedico)
    }

    suspend fun pacientes(): List<dataPacienteEmpleado> {
        return pacientes.buscarPacientes("")
    }

    suspend fun registrar(
        idPaciente: Int,
        idMedico: Int,
        horario: dataHorarioEmpleado,
        motivo: String
    ) {
        require(idPaciente > 0 && idMedico > 0) {
            "Selecciona un paciente y un médico"
        }

        require(motivo.trim().length >= 3) {
            "Escribe el motivo de la cita"
        }

        agenda.registrarCita(
            idMedico,
            horario.fecha,
            horario.hora,
            motivo.trim()
        )
    }

    suspend fun reprogramar(
        cita: dataCita,
        horario: dataHorarioEmpleado
    ) {
        require(
            cita.estado == "pendiente" || cita.estado == "confirmada"
        ) {
            "La cita no puede reprogramarse"
        }

        agenda.modificarCita(
            cita.id,
            horario.fecha,
            horario.hora
        )
    }

    suspend fun cancelar(cita: dataCita) {
        require(
            cita.estado == "pendiente" || cita.estado == "confirmada"
        ) {
            "La cita no puede cancelarse"
        }

        agenda.cancelarCita(cita.id)
    }
}
